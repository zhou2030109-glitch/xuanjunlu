package com.codex.growthjournal;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class EntryStorage {
  private static final String PREFS_NAME = "growth_journal_native";
  private static final String KEY_ENTRIES = "entries";

  private EntryStorage() {
  }

  public static ArrayList<JournalEntry> load(Context context) {
    SharedPreferences preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    String raw = preferences.getString(KEY_ENTRIES, "[]");
    ArrayList<JournalEntry> entries = new ArrayList<>();

    try {
      JSONArray array = new JSONArray(raw);
      for (int index = 0; index < array.length(); index++) {
        JSONObject object = array.optJSONObject(index);
        if (object != null) {
          entries.add(JournalEntry.fromJson(object));
        }
      }
    } catch (Exception ignored) {
      entries.clear();
    }

    sort(entries);
    return entries;
  }

  public static void save(Context context, List<JournalEntry> entries) {
    JSONArray array = new JSONArray();
    for (JournalEntry entry : entries) {
      try {
        array.put(entry.toJson());
      } catch (Exception ignored) {
      }
    }

    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_ENTRIES, array.toString())
      .apply();

    JournalWidgetProvider.updateAll(context);
  }

  public static void upsert(Context context, JournalEntry targetEntry) {
    ArrayList<JournalEntry> entries = load(context);
    boolean replaced = false;

    for (int index = 0; index < entries.size(); index++) {
      if (entries.get(index).id.equals(targetEntry.id)) {
        entries.set(index, targetEntry);
        replaced = true;
        break;
      }
    }

    if (!replaced) {
      entries.add(targetEntry);
    }

    sort(entries);
    save(context, entries);
  }

  public static void delete(Context context, String entryId) {
    ArrayList<JournalEntry> entries = load(context);
    entries.removeIf(entry -> entry.id.equals(entryId));
    save(context, entries);
  }

  public static void replaceAll(Context context, ArrayList<JournalEntry> entries) {
    sort(entries);
    save(context, entries);
  }

  public static JournalEntry find(Context context, String entryId) {
    for (JournalEntry entry : load(context)) {
      if (entry.id.equals(entryId)) {
        return entry;
      }
    }

    return null;
  }

  public static void sort(List<JournalEntry> entries) {
    entries.sort((first, second) -> {
      String firstDate = first.date == null ? "" : first.date;
      String secondDate = second.date == null ? "" : second.date;
      int dateComparison = secondDate.compareTo(firstDate);
      if (dateComparison != 0) {
        return dateComparison;
      }

      return Long.compare(second.updatedAt, first.updatedAt);
    });
  }
}
