package com.codex.growthjournal;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public class JournalEntry {
  public String id;
  public String category;
  public String date;
  public String title;
  public String content;
  public String imagePath;
  public final ArrayList<String> imagePaths = new ArrayList<>();
  public boolean favorite;
  public long updatedAt;

  public JSONObject toJson() throws JSONException {
    JSONObject object = new JSONObject();
    object.put("id", id);
    object.put("category", category);
    object.put("date", date);
    object.put("title", title);
    object.put("content", content);
    object.put("imagePath", getPrimaryImagePath());
    object.put("favorite", favorite);
    object.put("updatedAt", updatedAt);

    JSONArray images = new JSONArray();
    for (String path : imagePaths) {
      if (path != null && !path.isEmpty()) {
        images.put(path);
      }
    }
    object.put("images", images);
    return object;
  }

  public static JournalEntry fromJson(JSONObject object) {
    JournalEntry entry = new JournalEntry();
    entry.id = object.optString("id", String.valueOf(System.currentTimeMillis()));
    entry.category = normalizeCategory(object.optString("category", object.optString("type", "daily")));
    entry.date = object.optString("date", DateUtils.today());
    entry.title = object.optString("title", "");
    entry.content = object.optString("content", object.optString("notes", ""));
    entry.favorite = object.optBoolean("favorite", false);
    entry.updatedAt = object.optLong("updatedAt", System.currentTimeMillis());

    JSONArray images = object.optJSONArray("images");
    if (images != null) {
      for (int index = 0; index < images.length(); index++) {
        Object rawItem = images.opt(index);
        if (rawItem instanceof String) {
          String path = (String) rawItem;
          if (!path.isEmpty()) {
            entry.imagePaths.add(path);
          }
        } else if (rawItem instanceof JSONObject) {
          JSONObject imageObject = (JSONObject) rawItem;
          String path = imageObject.optString("path", imageObject.optString("dataUrl", ""));
          if (!path.isEmpty()) {
            entry.imagePaths.add(path);
          }
        }
      }
    }

    String singleImagePath = object.optString("imagePath", "");
    if (!singleImagePath.isEmpty() && !entry.imagePaths.contains(singleImagePath)) {
      entry.imagePaths.add(0, singleImagePath);
    }

    entry.imagePath = entry.getPrimaryImagePath();
    return entry;
  }

  public String getDisplayTitle() {
    if (title != null && !title.trim().isEmpty()) {
      return title.trim();
    }

    String normalizedContent = content == null ? "" : content.replaceAll("\\s+", " ").trim();
    if (normalizedContent.isEmpty()) {
      return "未命名的一页";
    }

    return normalizedContent.length() > 16 ? normalizedContent.substring(0, 16) + "..." : normalizedContent;
  }

  public String getSummary(int maxLength) {
    String normalizedContent = content == null ? "" : content.replaceAll("\\s+", " ").trim();
    if (normalizedContent.isEmpty()) {
      return "这一页还没有正文。";
    }

    return normalizedContent.length() > maxLength
      ? normalizedContent.substring(0, maxLength) + "..."
      : normalizedContent;
  }

  public String getCategoryLabel() {
    return switch (normalizeCategory(category)) {
      case "growth" -> "成长";
      case "conflict" -> "吵架";
      case "outing" -> "一起出去玩";
      default -> "日常";
    };
  }

  public String getPrimaryImagePath() {
    if (!imagePaths.isEmpty()) {
      return imagePaths.get(0);
    }
    return imagePath == null ? "" : imagePath;
  }

  public int getImageCount() {
    return imagePaths.isEmpty() && (imagePath == null || imagePath.isEmpty())
      ? 0
      : Math.max(imagePaths.size(), imagePath == null || imagePath.isEmpty() ? 0 : 1);
  }

  private static String normalizeCategory(String rawCategory) {
    return switch (rawCategory) {
      case "growth", "conflict", "outing", "daily" -> rawCategory;
      case "moment" -> "outing";
      default -> "daily";
    };
  }
}
