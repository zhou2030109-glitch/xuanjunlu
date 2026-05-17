package com.codex.growthjournal;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public final class AnniversaryStorage {
  private static final String PREFS_NAME = "growth_journal_anniversary";
  private static final String KEY_ITEMS = "items";

  private AnniversaryStorage() {
  }

  public static ArrayList<AnniversaryItem> load(Context context) {
    SharedPreferences preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    String raw = preferences.getString(KEY_ITEMS, "[]");
    ArrayList<AnniversaryItem> items = new ArrayList<>();

    try {
      JSONArray array = new JSONArray(raw);
      for (int index = 0; index < array.length(); index++) {
        JSONObject object = array.optJSONObject(index);
        if (object != null) {
          items.add(AnniversaryItem.fromJson(object));
        }
      }
    } catch (Exception ignored) {
      items.clear();
    }

    sort(items);
    return items;
  }

  public static void save(Context context, ArrayList<AnniversaryItem> items) {
    JSONArray array = new JSONArray();
    for (AnniversaryItem item : items) {
      try {
        array.put(item.toJson());
      } catch (Exception ignored) {
      }
    }

    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_ITEMS, array.toString())
      .apply();
  }

  public static void upsert(Context context, AnniversaryItem target) {
    ArrayList<AnniversaryItem> items = load(context);
    boolean updated = false;

    for (int index = 0; index < items.size(); index++) {
      if (items.get(index).id.equals(target.id)) {
        items.set(index, target);
        updated = true;
        break;
      }
    }

    if (!updated) {
      items.add(target);
    }

    sort(items);
    save(context, items);
  }

  public static void delete(Context context, String itemId) {
    ArrayList<AnniversaryItem> items = load(context);
    items.removeIf(item -> item.id.equals(itemId));
    save(context, items);
  }

  private static void sort(ArrayList<AnniversaryItem> items) {
    items.sort((first, second) -> {
      int firstDistance = Math.abs(first.getSignedDaysOffset());
      int secondDistance = Math.abs(second.getSignedDaysOffset());
      int distanceCompare = Integer.compare(firstDistance, secondDistance);
      if (distanceCompare != 0) {
        return distanceCompare;
      }

      return Integer.compare(first.getSignedDaysOffset(), second.getSignedDaysOffset());
    });
  }
}
