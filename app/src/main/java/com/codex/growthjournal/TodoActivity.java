package com.codex.growthjournal;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.UUID;

public class TodoActivity extends AppCompatActivity {
  private final ArrayList<TodoItem> items = new ArrayList<>();

  private TodoAdapter adapter;
  private View headerRow;
  private View warningCard;
  private View quickAddCard;
  private RecyclerView todoList;
  private EditText quickInput;
  private Button levelAlertButton;
  private Button levelSoonButton;
  private Button levelSteadyButton;
  private TextView warningTitle;
  private TextView warningSummary;
  private TextView pendingCount;
  private TextView alertCount;
  private String selectedLevel = TodoItem.LEVEL_ALERT;
  private boolean hasPlayedEntrance;

  @Override
  protected void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_todo);

    bindViews();
    bindActions();
    setupList();
    renderLevelButtons();
  }

  @Override
  protected void onResume() {
    super.onResume();
    reload();
  }

  private void bindViews() {
    headerRow = findViewById(R.id.todo_header_row);
    warningCard = findViewById(R.id.todo_warning_card);
    quickAddCard = findViewById(R.id.todo_quick_card);
    todoList = findViewById(R.id.todo_list);
    quickInput = findViewById(R.id.todo_quick_input);
    levelAlertButton = findViewById(R.id.level_alert_button);
    levelSoonButton = findViewById(R.id.level_soon_button);
    levelSteadyButton = findViewById(R.id.level_steady_button);
    warningTitle = findViewById(R.id.todo_warning_title);
    warningSummary = findViewById(R.id.todo_warning_summary);
    pendingCount = findViewById(R.id.todo_pending_count);
    alertCount = findViewById(R.id.todo_alert_count);
  }

  private void bindActions() {
    findViewById(R.id.close_todo_button).setOnClickListener(view -> finish());
    findViewById(R.id.add_todo_button).setOnClickListener(view -> addTodo());
    findViewById(R.id.clear_completed_button).setOnClickListener(view -> clearCompleted());
    levelAlertButton.setOnClickListener(view -> selectLevel(TodoItem.LEVEL_ALERT));
    levelSoonButton.setOnClickListener(view -> selectLevel(TodoItem.LEVEL_SOON));
    levelSteadyButton.setOnClickListener(view -> selectLevel(TodoItem.LEVEL_STEADY));
  }

  private void setupList() {
    adapter = new TodoAdapter(new TodoAdapter.TodoActionListener() {
      @Override
      public void onToggle(TodoItem item) {
        item.completed = !item.completed;
        item.updatedAt = System.currentTimeMillis();
        TodoStorage.upsert(TodoActivity.this, item);
        reload();
      }

      @Override
      public void onDelete(TodoItem item) {
        TodoStorage.delete(TodoActivity.this, item.id);
        reload();
      }
    });

    todoList.setLayoutManager(new LinearLayoutManager(this));
    todoList.setAdapter(adapter);
  }

  private void reload() {
    items.clear();
    items.addAll(TodoStorage.load(this));
    adapter.submitList(items);
    renderSnapshot(TodoStorage.snapshot(items));
    playEntranceIfNeeded();
  }

  private void renderSnapshot(TodoStorage.Snapshot snapshot) {
    pendingCount.setText(snapshot.pendingCount + " 件未办");
    alertCount.setText(snapshot.alertCount + " 件立即处理");

    if (snapshot.pendingCount == 0) {
      warningTitle.setText("今天的待办已经清空");
      warningSummary.setText("你可以临时记下一件事，办完后再一键清掉。");
      warningCard.setBackgroundResource(R.drawable.bg_widget_card);
      return;
    }

    if (snapshot.alertCount > 0 && snapshot.topPending != null) {
      warningTitle.setText("先把最急的事情办掉");
      warningSummary.setText("现在最该盯住的是: " + snapshot.topPending.title);
      warningCard.setBackgroundResource(R.drawable.bg_todo_alert);
      UiMotion.nudge(warningCard);
      return;
    }

    warningTitle.setText("待办还在排队");
    warningSummary.setText(snapshot.topPending == null ? "打开列表看看今天要做什么" : "先从这一件开始: " + snapshot.topPending.title);
    warningCard.setBackgroundResource(R.drawable.bg_widget_card);
  }

  private void playEntranceIfNeeded() {
    if (hasPlayedEntrance) {
      return;
    }

    hasPlayedEntrance = true;
    UiMotion.staggerEntrance(headerRow, warningCard, quickAddCard, todoList);
  }

  private void selectLevel(String level) {
    selectedLevel = level;
    renderLevelButtons();
  }

  private void renderLevelButtons() {
    renderLevelButton(levelAlertButton, TodoItem.LEVEL_ALERT.equals(selectedLevel), true);
    renderLevelButton(levelSoonButton, TodoItem.LEVEL_SOON.equals(selectedLevel), false);
    renderLevelButton(levelSteadyButton, TodoItem.LEVEL_STEADY.equals(selectedLevel), false);
  }

  private void renderLevelButton(Button button, boolean selected, boolean warning) {
    if (selected) {
      button.setBackgroundResource(warning ? R.drawable.bg_chip_warning : R.drawable.bg_chip_selected);
      button.setTextColor(getColor(android.R.color.black));
    } else {
      button.setBackgroundResource(R.drawable.bg_chip_unselected);
      button.setTextColor(getColor(android.R.color.darker_gray));
    }
  }

  private void addTodo() {
    String title = quickInput.getText().toString().trim();
    if (title.isEmpty()) {
      quickInput.setError("写下要办的事");
      return;
    }

    TodoItem item = new TodoItem();
    item.id = UUID.randomUUID().toString();
    item.title = title;
    item.level = selectedLevel;
    item.completed = false;
    item.createdAt = System.currentTimeMillis();
    item.updatedAt = item.createdAt;

    TodoStorage.upsert(this, item);
    quickInput.setText("");
    Toast.makeText(this, TodoItem.LEVEL_ALERT.equals(selectedLevel) ? "已加入立即处理" : "待办已记录", Toast.LENGTH_SHORT).show();
    reload();
  }

  private void clearCompleted() {
    TodoStorage.Snapshot snapshot = TodoStorage.snapshot(this);
    if (snapshot.completedCount == 0) {
      Toast.makeText(this, "还没有已完成项目", Toast.LENGTH_SHORT).show();
      return;
    }

    new AlertDialog.Builder(this)
      .setTitle("清空已完成")
      .setMessage("会删除所有已经办完的事项，保留未完成项目。")
      .setNegativeButton("取消", null)
      .setPositiveButton("清空", (dialog, which) -> {
        TodoStorage.clearCompleted(this);
        reload();
      })
      .show();
  }
}
