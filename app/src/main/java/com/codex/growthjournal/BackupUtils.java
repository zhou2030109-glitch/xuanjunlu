package com.codex.growthjournal;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public final class BackupUtils {
  private BackupUtils() {
  }

  public static String buildBackupJson(Context context, ArrayList<JournalEntry> entries) throws Exception {
    JSONObject root = new JSONObject();
    root.put("app", "玄君录");
    root.put("exportedAt", System.currentTimeMillis());

    JSONArray array = new JSONArray();
    for (JournalEntry entry : entries) {
      JSONObject object = entry.toJson();
      JSONArray imageBackups = new JSONArray();

      ArrayList<String> exportImages = new ArrayList<>(entry.imagePaths);
      if (exportImages.isEmpty() && entry.imagePath != null && !entry.imagePath.isEmpty()) {
        exportImages.add(entry.imagePath);
      }

      for (String imagePath : exportImages) {
        if (imagePath == null || imagePath.isEmpty()) {
          continue;
        }

        String imageBackup = ImageUtils.readImageBase64(imagePath);
        if (!imageBackup.isEmpty()) {
          imageBackups.put(imageBackup);
        }
      }

      if (imageBackups.length() > 0) {
        object.put("imageBackups", imageBackups);
        object.put("imageBackup", imageBackups.optString(0, ""));
      }
      array.put(object);
    }

    root.put("entries", array);
    return root.toString(2);
  }

  public static ArrayList<JournalEntry> parseBackupJson(Context context, String rawJson) throws Exception {
    Object parsed = new org.json.JSONTokener(rawJson).nextValue();
    JSONArray array;

    if (parsed instanceof JSONObject) {
      array = ((JSONObject) parsed).optJSONArray("entries");
    } else if (parsed instanceof JSONArray) {
      array = (JSONArray) parsed;
    } else {
      array = new JSONArray();
    }

    ArrayList<JournalEntry> importedEntries = new ArrayList<>();
    if (array == null) {
      return importedEntries;
    }

    for (int index = 0; index < array.length(); index++) {
      JSONObject object = array.optJSONObject(index);
      if (object == null) {
        continue;
      }

      JournalEntry entry = JournalEntry.fromJson(object);
      entry.imagePaths.clear();

      JSONArray imageBackups = object.optJSONArray("imageBackups");
      if (imageBackups != null && imageBackups.length() > 0) {
        for (int imageIndex = 0; imageIndex < imageBackups.length(); imageIndex++) {
          String rawImage = imageBackups.optString(imageIndex, "");
          if (!rawImage.isEmpty()) {
            entry.imagePaths.add(ImageUtils.writeImageFromBase64(context, rawImage));
          }
        }
      } else {
        String imageBackup = object.optString("imageBackup", "");
        if (!imageBackup.isEmpty()) {
          entry.imagePaths.add(ImageUtils.writeImageFromBase64(context, imageBackup));
        }
      }

      entry.imagePath = entry.getPrimaryImagePath();
      importedEntries.add(entry);
    }

    EntryStorage.sort(importedEntries);
    return importedEntries;
  }
}
