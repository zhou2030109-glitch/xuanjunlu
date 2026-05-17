package com.codex.growthjournal;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import java.util.ArrayList;

public class JournalWidgetProvider extends AppWidgetProvider {
  @Override
  public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
    for (int appWidgetId : appWidgetIds) {
      appWidgetManager.updateAppWidget(appWidgetId, buildRemoteViews(context));
    }
  }

  public static void updateAll(Context context) {
    AppWidgetManager manager = AppWidgetManager.getInstance(context);
    ComponentName provider = new ComponentName(context, JournalWidgetProvider.class);
    int[] ids = manager.getAppWidgetIds(provider);
    if (ids == null || ids.length == 0) {
      return;
    }

    RemoteViews views = buildRemoteViews(context);
    manager.updateAppWidget(ids, views);
  }

  private static RemoteViews buildRemoteViews(Context context) {
    RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_journal);
    ArrayList<JournalEntry> entries = EntryStorage.load(context);
    JournalEntry latestEntry = entries.isEmpty() ? null : entries.get(0);

    views.setTextViewText(R.id.widget_app_name, context.getString(R.string.app_name));
    views.setTextViewText(R.id.widget_phase, resolveMoonPhase(entries.size()));
    views.setTextViewText(R.id.widget_count, entries.size() + " 页");

    if (latestEntry == null) {
      views.setTextViewText(R.id.widget_latest_title, "还没有手账");
      views.setTextViewText(R.id.widget_latest_summary, "写下第一条记录后，这里会开始发光。");
    } else {
      views.setTextViewText(R.id.widget_latest_title, latestEntry.getDisplayTitle());
      views.setTextViewText(R.id.widget_latest_summary, latestEntry.getSummary(28));
    }

    Intent openJournal = new Intent(context, MainActivity.class);
    openJournal.putExtra(MainActivity.EXTRA_TAB, MainActivity.TAB_JOURNAL);
    openJournal.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    PendingIntent journalPendingIntent = PendingIntent.getActivity(
      context,
      1001,
      openJournal,
      PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
    );
    views.setOnClickPendingIntent(R.id.widget_root, journalPendingIntent);

    Intent openEditor = new Intent(context, EditorActivity.class);
    PendingIntent editorPendingIntent = PendingIntent.getActivity(
      context,
      1002,
      openEditor,
      PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
    );
    views.setOnClickPendingIntent(R.id.widget_write, editorPendingIntent);
    views.setOnClickPendingIntent(R.id.widget_open, journalPendingIntent);

    return views;
  }

  private static String resolveMoonPhase(int entryCount) {
    String[] phases = new String[] { "新月", "蛾眉", "上弦", "盈凸", "满月", "亏凸", "下弦", "残月" };
    if (entryCount <= 0) {
      return phases[0];
    }
    return phases[entryCount % phases.length];
  }
}
