package com.codex.growthjournal;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.UUID;

public class TodoItem {
  public static final String LEVEL_ALERT = "alert";
  public static final String LEVEL_SOON = "soon";
  public static final String LEVEL_STEADY = "steady";

  public String id;
  public String title;
  public String level;
  public boolean completed;
  public long createdAt;
  public long updatedAt;

  public JSONObject toJson() throws JSONException {
    JSONObject object = new JSONObject();
    object.put("id", id);
    object.put("title", title);
    object.put("level", level);
    object.put("completed", completed);
    object.put("createdAt", createdAt);
    object.put("updatedAt", updatedAt);
    return object;
  }

  public static TodoItem fromJson(JSONObject object) {
    TodoItem item = new TodoItem();
    item.id = object.optString("id", UUID.randomUUID().toString());
    item.title = object.optString("title", "");
    item.level = normalizeLevel(object.optString("level", LEVEL_SOON));
    item.completed = object.optBoolean("completed", false);
    item.createdAt = object.optLong("createdAt", System.currentTimeMillis());
    item.updatedAt = object.optLong("updatedAt", item.createdAt);
    return item;
  }

  public String getLevelLabel() {
    return switch (normalizeLevel(level)) {
      case LEVEL_ALERT -> "立即处理";
      case LEVEL_STEADY -> "稍后安排";
      default -> "近日完成";
    };
  }

  public int getPriorityRank() {
    return switch (normalizeLevel(level)) {
      case LEVEL_ALERT -> 0;
      case LEVEL_SOON -> 1;
      default -> 2;
    };
  }

  public static String normalizeLevel(String rawLevel) {
    return switch (rawLevel) {
      case LEVEL_ALERT, LEVEL_SOON, LEVEL_STEADY -> rawLevel;
      default -> LEVEL_SOON;
    };
  }
}
