package com.codex.growthjournal;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {
  private static final Locale LOCALE = Locale.CHINA;
  private static final SimpleDateFormat STORAGE_FORMAT = new SimpleDateFormat("yyyy-MM-dd", LOCALE);

  private DateUtils() {
  }

  public static String today() {
    return STORAGE_FORMAT.format(new Date());
  }

  public static String display(String value) {
    if (value == null || value.isEmpty()) {
      return "未设日期";
    }

    String[] pieces = value.split("-");
    if (pieces.length != 3) {
      return value;
    }

    return pieces[0] + " 年 " + Integer.parseInt(pieces[1]) + " 月 " + Integer.parseInt(pieces[2]) + " 日";
  }

  public static String relative(long updatedAt) {
    long diffMillis = Math.max(0L, System.currentTimeMillis() - updatedAt);
    long minutes = diffMillis / 60_000L;

    if (minutes < 1) {
      return "刚刚";
    }

    if (minutes < 60) {
      return minutes + " 分钟前";
    }

    long hours = minutes / 60;
    if (hours < 24) {
      return hours + " 小时前";
    }

    long days = hours / 24;
    return days + " 天前";
  }

  public static Calendar parseToCalendar(String value) {
    Calendar calendar = Calendar.getInstance();
    if (value == null || value.isEmpty()) {
      return calendar;
    }

    String[] pieces = value.split("-");
    if (pieces.length != 3) {
      return calendar;
    }

    calendar.set(Calendar.YEAR, Integer.parseInt(pieces[0]));
    calendar.set(Calendar.MONTH, Integer.parseInt(pieces[1]) - 1);
    calendar.set(Calendar.DAY_OF_MONTH, Integer.parseInt(pieces[2]));
    return calendar;
  }

  public static String buildStorageDate(int year, int monthZeroBased, int dayOfMonth) {
    return String.format(LOCALE, "%04d-%02d-%02d", year, monthZeroBased + 1, dayOfMonth);
  }

  public static int daysUntilAnnual(String value) {
    if (value == null || value.isEmpty()) {
      return 0;
    }

    String[] pieces = value.split("-");
    if (pieces.length != 3) {
      return 0;
    }

    Calendar target = Calendar.getInstance();
    target.set(Calendar.MONTH, Integer.parseInt(pieces[1]) - 1);
    target.set(Calendar.DAY_OF_MONTH, Integer.parseInt(pieces[2]));
    zeroTime(target);

    Calendar today = Calendar.getInstance();
    zeroTime(today);

    if (target.before(today)) {
      target.add(Calendar.YEAR, 1);
    }

    long diffMillis = target.getTimeInMillis() - today.getTimeInMillis();
    return (int) (diffMillis / 86_400_000L);
  }

  public static int daysFromTodayExact(String value) {
    if (value == null || value.isEmpty()) {
      return 0;
    }

    String[] pieces = value.split("-");
    if (pieces.length != 3) {
      return 0;
    }

    Calendar target = Calendar.getInstance();
    target.set(Calendar.YEAR, Integer.parseInt(pieces[0]));
    target.set(Calendar.MONTH, Integer.parseInt(pieces[1]) - 1);
    target.set(Calendar.DAY_OF_MONTH, Integer.parseInt(pieces[2]));
    zeroTime(target);

    Calendar today = Calendar.getInstance();
    zeroTime(today);

    long diffMillis = target.getTimeInMillis() - today.getTimeInMillis();
    return (int) (diffMillis / 86_400_000L);
  }

  public static String countdownTextExact(String value) {
    int diffDays = daysFromTodayExact(value);
    if (diffDays == 0) {
      return "今天";
    }

    if (diffDays > 0) {
      return "还有 " + diffDays + " 天";
    }

    return "已过去 " + Math.abs(diffDays) + " 天";
  }

  public static String displayMonthDay(String value) {
    if (value == null || value.isEmpty()) {
      return "未设日期";
    }

    String[] pieces = value.split("-");
    if (pieces.length != 3) {
      return value;
    }

    return Integer.parseInt(pieces[1]) + " 月 " + Integer.parseInt(pieces[2]) + " 日";
  }

  private static void zeroTime(Calendar calendar) {
    calendar.set(Calendar.HOUR_OF_DAY, 0);
    calendar.set(Calendar.MINUTE, 0);
    calendar.set(Calendar.SECOND, 0);
    calendar.set(Calendar.MILLISECOND, 0);
  }
}
