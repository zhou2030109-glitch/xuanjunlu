package com.codex.growthjournal;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;

public final class EntryInsights {
  public static final class Snapshot {
    public int totalCount;
    public int favoriteCount;
    public int thisMonthCount;
    public int streakDays;
    public String latestCategoryLabel;
    public final LinkedHashMap<String, Integer> categoryCounts = new LinkedHashMap<>();
    public final LinkedHashMap<String, Integer> monthCounts = new LinkedHashMap<>();
  }

  private EntryInsights() {
  }

  public static Snapshot build(ArrayList<JournalEntry> entries) {
    Snapshot snapshot = new Snapshot();
    snapshot.totalCount = entries.size();

    Calendar now = Calendar.getInstance();
    int currentYear = now.get(Calendar.YEAR);
    int currentMonth = now.get(Calendar.MONTH) + 1;
    snapshot.latestCategoryLabel = entries.isEmpty() ? "还没有记录" : entries.get(0).getCategoryLabel();

    snapshot.categoryCounts.put("成长", 0);
    snapshot.categoryCounts.put("吵架", 0);
    snapshot.categoryCounts.put("一起出去玩", 0);
    snapshot.categoryCounts.put("日常", 0);

    for (JournalEntry entry : entries) {
      if (entry.favorite) {
        snapshot.favoriteCount++;
      }

      String[] pieces = entry.date == null ? new String[0] : entry.date.split("-");
      if (pieces.length == 3) {
        int year = Integer.parseInt(pieces[0]);
        int month = Integer.parseInt(pieces[1]);
        if (year == currentYear && month == currentMonth) {
          snapshot.thisMonthCount++;
        }

        String monthKey = String.format(Locale.CHINA, "%04d-%02d", year, month);
        snapshot.monthCounts.put(monthKey, snapshot.monthCounts.getOrDefault(monthKey, 0) + 1);
      }

      String categoryLabel = entry.getCategoryLabel();
      snapshot.categoryCounts.put(categoryLabel, snapshot.categoryCounts.getOrDefault(categoryLabel, 0) + 1);
    }

    snapshot.streakDays = calculateStreak(entries);
    trimMonthCounts(snapshot.monthCounts, 6);
    return snapshot;
  }

  private static int calculateStreak(ArrayList<JournalEntry> entries) {
    if (entries.isEmpty()) {
      return 0;
    }

    LinkedHashSet<String> uniqueDates = new LinkedHashSet<>();
    for (JournalEntry entry : entries) {
      if (entry.date != null && !entry.date.isEmpty()) {
        uniqueDates.add(entry.date);
      }
    }

    if (uniqueDates.isEmpty()) {
      return 0;
    }

    ArrayList<String> orderedDates = new ArrayList<>(uniqueDates);
    int streak = 0;
    Calendar cursor = Calendar.getInstance();

    for (String date : orderedDates) {
      String expected = DateUtils.buildStorageDate(
        cursor.get(Calendar.YEAR),
        cursor.get(Calendar.MONTH),
        cursor.get(Calendar.DAY_OF_MONTH)
      );

      if (date.equals(expected)) {
        streak++;
        cursor.add(Calendar.DAY_OF_MONTH, -1);
        continue;
      }

      if (streak == 0) {
        cursor.add(Calendar.DAY_OF_MONTH, -1);
        expected = DateUtils.buildStorageDate(
          cursor.get(Calendar.YEAR),
          cursor.get(Calendar.MONTH),
          cursor.get(Calendar.DAY_OF_MONTH)
        );
        if (date.equals(expected)) {
          streak++;
        }
      }
      break;
    }

    return streak;
  }

  private static void trimMonthCounts(LinkedHashMap<String, Integer> monthCounts, int maxItems) {
    if (monthCounts.size() <= maxItems) {
      return;
    }

    ArrayList<Map.Entry<String, Integer>> entries = new ArrayList<>(monthCounts.entrySet());
    monthCounts.clear();

    int start = Math.max(0, entries.size() - maxItems);
    for (int index = start; index < entries.size(); index++) {
      Map.Entry<String, Integer> entry = entries.get(index);
      monthCounts.put(entry.getKey(), entry.getValue());
    }
  }
}
