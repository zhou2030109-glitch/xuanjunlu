package com.codex.growthjournal;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class TodoStorage {
  private static final String PREFS_NAME = "growth_journal_todo";
  private static final String KEY_ITEMS = "items";

  private TodoStorage() {
  }

  public static ArrayList<TodoItem> load(Context context) {
    SharedPreferences preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    String raw = preferences.getString(KEY_ITEMS, "[]");
    ArrayList<TodoItem> items = new ArrayList<>();

    try {
      JSONArray array = new JSONArray(raw);
      for (int index = 0; index < array.length(); index++) {
        JSONObject object = array.optJSONObject(index);
        if (object != null) {
          items.add(TodoItem.fromJson(object));
        }
      }
    } catch (Exception ignored) {
      items.clear();
    }

    sort(items);
    return items;
  }

  public static void save(Context context, List<TodoItem> items) {
    JSONArray array = new JSONArray();
    for (TodoItem item : items) {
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

  public static void upsert(Context context, TodoItem targetItem) {
    ArrayList<TodoItem> items = load(context);
    boolean replaced = false;

    for (int index = 0; index < items.size(); index++) {
      if (items.get(index).id.equals(targetItem.id)) {
        items.set(index, targetItem);
        replaced = true;
        break;
      }
    }

    if (!replaced) {
      items.add(targetItem);
    }

    sort(items);
    save(context, items);
  }

  public static void delete(Context context, String itemId) {
    ArrayList<TodoItem> items = load(context);
    items.removeIf(item -> item.id.equals(itemId));
    save(context, items);
  }

  public static void clearCompleted(Context context) {
    ArrayList<TodoItem> items = load(context);
    items.removeIf(item -> item.completed);
    save(context, items);
  }

  public static Snapshot snapshot(Context context) {
    return snapshot(load(context));
  }

  public static Snapshot snapshot(List<TodoItem> items) {
    Snapshot snapshot = new Snapshot();
    for (TodoItem item : items) {
      if (item.completed) {
        snapshot.completedCount++;
        continue;
      }

      snapshot.pendingCount++;
      if (TodoItem.LEVEL_ALERT.equals(item.level)) {
        snapshot.alertCount++;
      }
      if (snapshot.topPending == null) {
        snapshot.topPending = item;
      }
    }
    return snapshot;
  }

  private static void sort(List<TodoItem> items) {
    items.sort((first, second) -> {
      if (first.completed != second.completed) {
        return first.completed ? 1 : -1;
      }

      int priorityCompare = Integer.compare(first.getPriorityRank(), second.getPriorityRank());
      if (priorityCompare != 0) {
        return priorityCompare;
      }

      return Long.compare(second.updatedAt, first.updatedAt);
    });
  }

  public static final class Snapshot {
    public int pendingCount;
    public int completedCount;
    public int alertCount;
    public TodoItem topPending;
  }
}
