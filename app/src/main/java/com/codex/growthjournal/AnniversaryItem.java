package com.codex.growthjournal;

import org.json.JSONException;
import org.json.JSONObject;

public class AnniversaryItem {
  public String id;
  public String title;
  public String date;
  public String note;

  public JSONObject toJson() throws JSONException {
    JSONObject object = new JSONObject();
    object.put("id", id);
    object.put("title", title);
    object.put("date", date);
    object.put("note", note);
    return object;
  }

  public static AnniversaryItem fromJson(JSONObject object) {
    AnniversaryItem item = new AnniversaryItem();
    item.id = object.optString("id", String.valueOf(System.currentTimeMillis()));
    item.title = object.optString("title", "纪念日");
    item.date = object.optString("date", DateUtils.today());
    item.note = object.optString("note", "");
    return item;
  }

  public int getSignedDaysOffset() {
    return DateUtils.daysFromTodayExact(date);
  }

  public String getCountdownText() {
    return DateUtils.countdownTextExact(date);
  }
}
