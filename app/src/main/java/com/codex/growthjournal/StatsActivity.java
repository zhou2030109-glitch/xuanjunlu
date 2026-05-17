package com.codex.growthjournal;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Map;

public class StatsActivity extends AppCompatActivity {
  @Override
  protected void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_stats);

    findViewById(R.id.close_stats_button).setOnClickListener(view -> finish());
  }

  @Override
  protected void onResume() {
    super.onResume();
    renderStats();
  }

  private void renderStats() {
    ArrayList<JournalEntry> entries = EntryStorage.load(this);
    EntryInsights.Snapshot snapshot = EntryInsights.build(entries);

    ((TextView) findViewById(R.id.streak_value)).setText(snapshot.streakDays + " 天");
    ((TextView) findViewById(R.id.month_value)).setText(snapshot.thisMonthCount + " 页");
    ((TextView) findViewById(R.id.favorite_value)).setText(snapshot.favoriteCount + " 页");
    ((TextView) findViewById(R.id.latest_category_value)).setText(snapshot.latestCategoryLabel);

    LinearLayout categoryContainer = findViewById(R.id.category_distribution_container);
    categoryContainer.removeAllViews();
    for (Map.Entry<String, Integer> entry : snapshot.categoryCounts.entrySet()) {
      categoryContainer.addView(buildRow(entry.getKey(), entry.getValue() + " 页"));
    }

    LinearLayout monthContainer = findViewById(R.id.month_distribution_container);
    monthContainer.removeAllViews();
    for (Map.Entry<String, Integer> entry : snapshot.monthCounts.entrySet()) {
      String label = entry.getKey().replace("-", " 年 ") + " 月";
      monthContainer.addView(buildRow(label, entry.getValue() + " 页"));
    }
  }

  private LinearLayout buildRow(String title, String value) {
    LinearLayout row = new LinearLayout(this);
    row.setOrientation(LinearLayout.HORIZONTAL);
    row.setPadding(0, 10, 0, 10);

    TextView left = new TextView(this);
    left.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
    left.setText(title);
    left.setTextSize(14f);
    left.setTextColor(0xFF3A3A3A);

    TextView right = new TextView(this);
    right.setText(value);
    right.setTextSize(14f);
    right.setTextColor(0xFF767676);

    row.addView(left);
    row.addView(right);
    return row;
  }
}
