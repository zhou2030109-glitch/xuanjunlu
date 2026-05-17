package com.codex.growthjournal;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.splashscreen.SplashScreen;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {
  public static final String EXTRA_TAB = "extra_tab";
  public static final String TAB_TODO = "todo";
  public static final String TAB_JOURNAL = "journal";
  public static final String TAB_ANNIVERSARY = "anniversary";

  private static final int REQUEST_EDIT = 2201;
  private static final int REQUEST_LIBRARY = 2202;
  private static final int REQUEST_DETAIL = 2203;

  private final ArrayList<TodoItem> todoItems = new ArrayList<>();
  private final ArrayList<JournalEntry> journalEntries = new ArrayList<>();
  private final ArrayList<AnniversaryItem> anniversaryItems = new ArrayList<>();

  private TodoAdapter todoAdapter;
  private AnniversaryAdapter anniversaryAdapter;

  private View todoPage;
  private View journalPage;
  private View anniversaryPage;
  private View todoHeaderBlock;
  private View todoSheet;
  private View journalTitleBlock;
  private View journalSheet;
  private View journalActionRow;
  private View anniversaryTitleBlock;
  private View anniversarySheet;
  private View bottomNavShell;

  private RecyclerView todoList;
  private EditText quickInput;
  private Button levelAlertButton;
  private Button levelSoonButton;
  private Button levelSteadyButton;
  private TextView pendingCount;
  private TextView alertCount;

  private TextView journalCountText;
  private TextView currentCategory;
  private TextView pageIndicator;
  private ImageView currentImage;
  private View currentPlaceholder;
  private TextView emptyBigTitle;
  private TextView emptyCopy;
  private TextView currentTitle;
  private TextView currentDate;
  private TextView currentSummary;
  private TextView moonPhaseText;
  private TextView insightText;
  private TextView entryImageCount;
  private TextView entryStamp;
  private Button favoriteButton;
  private Button previousButton;
  private Button nextButton;
  private Button editEntryButton;
  private Button writeEntryButton;
  private Button deleteEntryButton;

  private RecyclerView anniversaryList;
  private TextView anniversaryCountText;

  private View todoTabIndicator;
  private View journalTabIndicator;
  private View anniversaryTabIndicator;
  private ImageView todoTabIcon;
  private ImageView journalTabIcon;
  private ImageView anniversaryTabIcon;
  private TextView todoTabLabel;
  private TextView journalTabLabel;
  private TextView anniversaryTabLabel;

  private String selectedLevel = TodoItem.LEVEL_ALERT;
  private String activeTab = TAB_TODO;
  private String activeEntryId;
  private boolean hasPlayedEntrance;

  @Override
  protected void onCreate(@Nullable Bundle savedInstanceState) {
    SplashScreen.installSplashScreen(this);
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_main);

    bindViews();
    bindActions();
    setupTodoList();
    setupAnniversaryList();
    applyLaunchIntent(getIntent(), true);
    renderLevelButtons();
    renderNavigation();
  }

  @Override
  protected void onNewIntent(Intent intent) {
    super.onNewIntent(intent);
    setIntent(intent);
    applyLaunchIntent(intent, false);
  }

  @Override
  protected void onResume() {
    super.onResume();
    reloadTodoItems();
    reloadJournalEntries();
    reloadAnniversaryItems();
    playEntranceIfNeeded();
  }

  private void bindViews() {
    todoPage = findViewById(R.id.todo_page);
    journalPage = findViewById(R.id.journal_page);
    anniversaryPage = findViewById(R.id.anniversary_page);

    todoHeaderBlock = findViewById(R.id.todo_header_block);
    todoSheet = findViewById(R.id.todo_sheet);
    journalTitleBlock = findViewById(R.id.journal_title_block);
    journalSheet = findViewById(R.id.journal_sheet);
    journalActionRow = findViewById(R.id.journal_action_row);
    anniversaryTitleBlock = findViewById(R.id.anniversary_title_block);
    anniversarySheet = findViewById(R.id.anniversary_sheet);
    bottomNavShell = findViewById(R.id.bottom_nav_shell);

    todoList = findViewById(R.id.todo_list);
    quickInput = findViewById(R.id.todo_quick_input);
    levelAlertButton = findViewById(R.id.level_alert_button);
    levelSoonButton = findViewById(R.id.level_soon_button);
    levelSteadyButton = findViewById(R.id.level_steady_button);
    pendingCount = findViewById(R.id.todo_pending_count);
    alertCount = findViewById(R.id.todo_alert_count);

    journalCountText = findViewById(R.id.journal_count_text);
    currentCategory = findViewById(R.id.current_category);
    pageIndicator = findViewById(R.id.page_indicator);
    currentImage = findViewById(R.id.current_image);
    currentPlaceholder = findViewById(R.id.current_placeholder);
    emptyBigTitle = findViewById(R.id.empty_big_title);
    emptyCopy = findViewById(R.id.empty_copy);
    currentTitle = findViewById(R.id.current_title);
    currentDate = findViewById(R.id.current_date);
    currentSummary = findViewById(R.id.current_summary);
    moonPhaseText = findViewById(R.id.moon_phase_text);
    insightText = findViewById(R.id.insight_text);
    entryImageCount = findViewById(R.id.entry_image_count);
    entryStamp = findViewById(R.id.entry_stamp);
    favoriteButton = findViewById(R.id.favorite_button);
    previousButton = findViewById(R.id.previous_button);
    nextButton = findViewById(R.id.next_button);
    editEntryButton = findViewById(R.id.edit_entry_button);
    writeEntryButton = findViewById(R.id.write_entry_button);
    deleteEntryButton = findViewById(R.id.delete_entry_button);

    anniversaryList = findViewById(R.id.anniversary_list);
    anniversaryCountText = findViewById(R.id.anniversary_count_text);

    todoTabIndicator = findViewById(R.id.todo_tab_indicator);
    journalTabIndicator = findViewById(R.id.journal_tab_indicator);
    anniversaryTabIndicator = findViewById(R.id.anniversary_tab_indicator);
    todoTabIcon = findViewById(R.id.todo_tab_icon);
    journalTabIcon = findViewById(R.id.journal_tab_icon);
    anniversaryTabIcon = findViewById(R.id.anniversary_tab_icon);
    todoTabLabel = findViewById(R.id.todo_tab_label);
    journalTabLabel = findViewById(R.id.journal_tab_label);
    anniversaryTabLabel = findViewById(R.id.anniversary_tab_label);
  }

  private void bindActions() {
    findViewById(R.id.open_todo_tab).setOnClickListener(view -> switchTab(TAB_TODO));
    findViewById(R.id.open_journal_tab).setOnClickListener(view -> switchTab(TAB_JOURNAL));
    findViewById(R.id.open_anniversary_tab).setOnClickListener(view -> switchTab(TAB_ANNIVERSARY));

    findViewById(R.id.add_todo_button).setOnClickListener(view -> addTodo());
    findViewById(R.id.clear_completed_button).setOnClickListener(view -> clearCompleted());
    levelAlertButton.setOnClickListener(view -> selectLevel(TodoItem.LEVEL_ALERT));
    levelSoonButton.setOnClickListener(view -> selectLevel(TodoItem.LEVEL_SOON));
    levelSteadyButton.setOnClickListener(view -> selectLevel(TodoItem.LEVEL_STEADY));

    journalSheet.setOnClickListener(view -> {
      if (getActiveEntry() == null) {
        openEditor(null);
      } else {
        openDetail(activeEntryId);
      }
    });
    favoriteButton.setOnClickListener(view -> toggleFavorite());
    previousButton.setOnClickListener(view -> stepEntry(-1));
    nextButton.setOnClickListener(view -> stepEntry(1));
    editEntryButton.setOnClickListener(view -> openEditor(activeEntryId));
    writeEntryButton.setOnClickListener(view -> openEditor(null));
    deleteEntryButton.setOnClickListener(view -> confirmDeleteActiveEntry());
    findViewById(R.id.library_button).setOnClickListener(view -> {
      Intent intent = new Intent(this, LibraryActivity.class);
      startActivityForResult(intent, REQUEST_LIBRARY);
    });

    findViewById(R.id.add_anniversary_button).setOnClickListener(view -> showAnniversaryDialog(null));
  }

  private void setupTodoList() {
    todoAdapter = new TodoAdapter(new TodoAdapter.TodoActionListener() {
      @Override
      public void onToggle(TodoItem item) {
        item.completed = !item.completed;
        item.updatedAt = System.currentTimeMillis();
        TodoStorage.upsert(MainActivity.this, item);
        reloadTodoItems();
      }

      @Override
      public void onDelete(TodoItem item) {
        TodoStorage.delete(MainActivity.this, item.id);
        reloadTodoItems();
      }
    });
    todoAdapter.setHasStableIds(true);

    todoList.setLayoutManager(new LinearLayoutManager(this));
    todoList.setAdapter(todoAdapter);
    todoList.setItemAnimator(null);
    todoList.setHasFixedSize(false);
  }

  private void setupAnniversaryList() {
    anniversaryAdapter = new AnniversaryAdapter(this::showAnniversaryDialog);
    anniversaryList.setLayoutManager(new LinearLayoutManager(this));
    anniversaryList.setAdapter(anniversaryAdapter);
    anniversaryList.setItemAnimator(null);
  }

  private void applyLaunchIntent(@Nullable Intent intent, boolean fallbackToTodo) {
    String requestedTab = intent == null ? null : intent.getStringExtra(EXTRA_TAB);
    if (TAB_JOURNAL.equals(requestedTab)) {
      activeTab = TAB_JOURNAL;
    } else if (TAB_ANNIVERSARY.equals(requestedTab)) {
      activeTab = TAB_ANNIVERSARY;
    } else if (TAB_TODO.equals(requestedTab) || fallbackToTodo) {
      activeTab = TAB_TODO;
    }
    switchTab(activeTab);
  }

  private void switchTab(String tab) {
    if (TAB_JOURNAL.equals(tab)) {
      activeTab = TAB_JOURNAL;
    } else if (TAB_ANNIVERSARY.equals(tab)) {
      activeTab = TAB_ANNIVERSARY;
    } else {
      activeTab = TAB_TODO;
    }

    todoPage.setVisibility(TAB_TODO.equals(activeTab) ? View.VISIBLE : View.GONE);
    journalPage.setVisibility(TAB_JOURNAL.equals(activeTab) ? View.VISIBLE : View.GONE);
    anniversaryPage.setVisibility(TAB_ANNIVERSARY.equals(activeTab) ? View.VISIBLE : View.GONE);
    renderNavigation();
  }

  private void renderNavigation() {
    renderNavItem(TAB_TODO.equals(activeTab), todoTabIndicator, todoTabIcon, todoTabLabel);
    renderNavItem(TAB_JOURNAL.equals(activeTab), journalTabIndicator, journalTabIcon, journalTabLabel);
    renderNavItem(TAB_ANNIVERSARY.equals(activeTab), anniversaryTabIndicator, anniversaryTabIcon, anniversaryTabLabel);
  }

  private void renderNavItem(boolean selected, View indicator, ImageView icon, TextView label) {
    int activeColor = getColor(android.R.color.black);
    int inactiveColor = 0xFF8B8A84;
    indicator.setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
    icon.setColorFilter(selected ? activeColor : inactiveColor);
    label.setTextColor(selected ? activeColor : inactiveColor);
  }

  private void reloadTodoItems() {
    todoItems.clear();
    todoItems.addAll(TodoStorage.load(this));
    todoAdapter.submitList(todoItems);
    renderTodoSnapshot(TodoStorage.snapshot(todoItems));
  }

  private void renderTodoSnapshot(TodoStorage.Snapshot snapshot) {
    pendingCount.setText(snapshot.pendingCount + " 项待办");
    alertCount.setText(snapshot.alertCount + " 项优先");
    if (snapshot.alertCount > 0) {
      UiMotion.nudge(alertCount);
    }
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
      button.setTextColor(0xFF6F6E68);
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
    Toast.makeText(this, TodoItem.LEVEL_ALERT.equals(selectedLevel) ? "已加入优先清单" : "已加入清单", Toast.LENGTH_SHORT).show();
    reloadTodoItems();
  }

  private void clearCompleted() {
    TodoStorage.Snapshot snapshot = TodoStorage.snapshot(this);
    if (snapshot.completedCount == 0) {
      Toast.makeText(this, "还没有已完成的事项", Toast.LENGTH_SHORT).show();
      return;
    }

    new AlertDialog.Builder(this)
      .setTitle("清空已完成")
      .setMessage("会删除所有已完成事项，未完成的内容会保留。")
      .setNegativeButton("取消", null)
      .setPositiveButton("清空", (dialog, which) -> {
        TodoStorage.clearCompleted(this);
        reloadTodoItems();
      })
      .show();
  }

  private void reloadJournalEntries() {
    journalEntries.clear();
    journalEntries.addAll(EntryStorage.load(this));

    if (journalEntries.isEmpty()) {
      activeEntryId = null;
    } else if (activeEntryId == null || findActiveEntryIndex() == -1) {
      activeEntryId = journalEntries.get(0).id;
    }

    renderJournal();
  }

  private void renderJournal() {
    moonPhaseText.setText(resolveMoonPhase(journalEntries.size()));
    journalCountText.setText(journalEntries.size() + " 页记录");
    writeEntryButton.setText("添加");

    JournalEntry activeEntry = getActiveEntry();
    if (activeEntry == null) {
      currentCategory.setText("空白页");
      pageIndicator.setText("0 / 0");
      favoriteButton.setEnabled(false);
      favoriteButton.setText("收藏");
      favoriteButton.setBackgroundResource(R.drawable.bg_button_secondary);
      currentTitle.setText("还没有写下一页");
      currentDate.setText("把成长、争吵后的反思和一起出去玩的时刻，慢慢留住。");
      currentSummary.setText("从今天开始，把重要的情绪、和解、快乐和普通日常，安静地整理成自己的手账。");
      emptyBigTitle.setText("从今天开始写");
      emptyCopy.setText("这里会慢慢变成只属于你的玄君录。");
      insightText.setText("先写下一句话也可以，最重要的是把此刻留下来。");
      entryImageCount.setText("0 张图片");
      entryStamp.setText("未开页");
      previousButton.setEnabled(false);
      nextButton.setEnabled(false);
      editEntryButton.setEnabled(false);
      deleteEntryButton.setEnabled(false);
      writeEntryButton.setText("添加");
      currentImage.setImageBitmap(null);
      currentImage.setVisibility(View.GONE);
      currentPlaceholder.setVisibility(View.VISIBLE);
      return;
    }

    int activeIndex = findActiveEntryIndex();
    currentCategory.setText(activeEntry.getCategoryLabel());
    pageIndicator.setText((activeIndex + 1) + " / " + journalEntries.size());
    favoriteButton.setEnabled(true);
    favoriteButton.setText(activeEntry.favorite ? "已收藏" : "收藏");
    favoriteButton.setBackgroundResource(activeEntry.favorite ? R.drawable.bg_chip_selected : R.drawable.bg_button_secondary);
    currentTitle.setText(activeEntry.getDisplayTitle());
    currentDate.setText(DateUtils.display(activeEntry.date) + " · " + DateUtils.relative(activeEntry.updatedAt));
    currentSummary.setText(activeEntry.getSummary(120));
    emptyBigTitle.setText(activeEntry.getDisplayTitle());
    emptyCopy.setText(resolvePlaceholderCopy(activeEntry));
    insightText.setText(resolveInsightText(activeEntry));
    entryImageCount.setText(activeEntry.getImageCount() + " 张图片");
    entryStamp.setText("第 " + (activeIndex + 1) + " 页");
    previousButton.setEnabled(activeIndex > 0);
    nextButton.setEnabled(activeIndex < journalEntries.size() - 1);
    editEntryButton.setEnabled(true);
    deleteEntryButton.setEnabled(true);

    String primaryImagePath = activeEntry.getPrimaryImagePath();
    if (primaryImagePath == null || primaryImagePath.isEmpty()) {
      currentImage.setImageBitmap(null);
      currentImage.setVisibility(View.GONE);
      currentPlaceholder.setVisibility(View.VISIBLE);
    } else {
      Bitmap bitmap = ImageUtils.decodeSampledBitmap(primaryImagePath, 1600, 1200);
      if (bitmap == null) {
        currentImage.setImageBitmap(null);
        currentImage.setVisibility(View.GONE);
        currentPlaceholder.setVisibility(View.VISIBLE);
      } else {
        currentImage.setImageBitmap(bitmap);
        currentImage.setVisibility(View.VISIBLE);
        currentPlaceholder.setVisibility(View.GONE);
      }
    }
  }

  private void toggleFavorite() {
    JournalEntry activeEntry = getActiveEntry();
    if (activeEntry == null) {
      return;
    }

    activeEntry.favorite = !activeEntry.favorite;
    activeEntry.updatedAt = System.currentTimeMillis();
    EntryStorage.upsert(this, activeEntry);
    reloadJournalEntries();
    Toast.makeText(this, activeEntry.favorite ? "已加入收藏" : "已取消收藏", Toast.LENGTH_SHORT).show();
  }

  private void stepEntry(int direction) {
    int currentIndex = findActiveEntryIndex();
    if (currentIndex == -1) {
      return;
    }

    int nextIndex = currentIndex + direction;
    if (nextIndex < 0 || nextIndex >= journalEntries.size()) {
      return;
    }

    activeEntryId = journalEntries.get(nextIndex).id;
    renderJournal();
  }

  private void confirmDeleteActiveEntry() {
    JournalEntry activeEntry = getActiveEntry();
    if (activeEntry == null) {
      return;
    }

    new AlertDialog.Builder(this)
      .setTitle("删除这一页")
      .setMessage("删除后，这一页的文字和图片都会一起移除，不能恢复。")
      .setNegativeButton("取消", null)
      .setPositiveButton("删除", (dialog, which) -> deleteActiveEntry())
      .show();
  }

  private void deleteActiveEntry() {
    JournalEntry activeEntry = getActiveEntry();
    if (activeEntry == null) {
      return;
    }

    EntryStorage.delete(this, activeEntry.id);
    for (String path : activeEntry.imagePaths) {
      ImageUtils.deleteManagedImage(this, path);
    }
    if (activeEntry.imagePaths.isEmpty() && activeEntry.imagePath != null && !activeEntry.imagePath.isEmpty()) {
      ImageUtils.deleteManagedImage(this, activeEntry.imagePath);
    }

    activeEntryId = null;
    reloadJournalEntries();
    Toast.makeText(this, "这一页已删除", Toast.LENGTH_SHORT).show();
  }

  private void reloadAnniversaryItems() {
    anniversaryItems.clear();
    anniversaryItems.addAll(AnniversaryStorage.load(this));
    anniversaryAdapter.submitList(anniversaryItems);
    anniversaryCountText.setText(anniversaryItems.size() + " 个日期");
  }

  private void showAnniversaryDialog(@Nullable AnniversaryItem source) {
    View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_anniversary, null, false);
    EditText titleInput = dialogView.findViewById(R.id.dialog_anniversary_title);
    EditText noteInput = dialogView.findViewById(R.id.dialog_anniversary_note);
    Button dateButton = dialogView.findViewById(R.id.dialog_anniversary_date_button);

    final String[] selectedDate = new String[] { source == null ? DateUtils.today() : source.date };
    titleInput.setText(source == null ? "" : source.title);
    noteInput.setText(source == null ? "" : source.note);
    dateButton.setText(DateUtils.display(selectedDate[0]));

    dateButton.setOnClickListener(view -> {
      Calendar calendar = DateUtils.parseToCalendar(selectedDate[0]);
      new DatePickerDialog(
        this,
        (picker, year, month, dayOfMonth) -> {
          selectedDate[0] = DateUtils.buildStorageDate(year, month, dayOfMonth);
          dateButton.setText(DateUtils.display(selectedDate[0]));
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
      ).show();
    });

    AlertDialog dialog = new AlertDialog.Builder(this)
      .setTitle(source == null ? "新增纪念日" : "修改纪念日")
      .setView(dialogView)
      .setNegativeButton("取消", null)
      .setPositiveButton("保存", null)
      .create();

    dialog.setOnShowListener(dialogInterface -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
      String title = titleInput.getText().toString().trim();
      if (title.isEmpty()) {
        titleInput.setError("请写标题");
        return;
      }

      AnniversaryItem item = source == null ? new AnniversaryItem() : source;
      if (item.id == null || item.id.isEmpty()) {
        item.id = UUID.randomUUID().toString();
      }
      item.title = title;
      item.date = selectedDate[0];
      item.note = noteInput.getText().toString().trim();
      AnniversaryStorage.upsert(this, item);
      reloadAnniversaryItems();
      dialog.dismiss();
    }));

    if (source != null) {
      dialog.setButton(AlertDialog.BUTTON_NEUTRAL, "删除", (dialogInterface, which) -> {
        AnniversaryStorage.delete(this, source.id);
        reloadAnniversaryItems();
      });
    }

    dialog.show();
  }

  private void openEditor(@Nullable String entryId) {
    Intent intent = new Intent(this, EditorActivity.class);
    if (entryId != null && !entryId.isEmpty()) {
      intent.putExtra(EditorActivity.EXTRA_ENTRY_ID, entryId);
    }
    startActivityForResult(intent, REQUEST_EDIT);
  }

  private void openDetail(@Nullable String entryId) {
    if (entryId == null || entryId.isEmpty()) {
      return;
    }

    Intent intent = new Intent(this, EntryDetailActivity.class);
    intent.putExtra(EditorActivity.EXTRA_ENTRY_ID, entryId);
    startActivityForResult(intent, REQUEST_DETAIL);
  }

  @Nullable
  private JournalEntry getActiveEntry() {
    if (activeEntryId == null) {
      return null;
    }

    for (JournalEntry entry : journalEntries) {
      if (activeEntryId.equals(entry.id)) {
        return entry;
      }
    }
    return null;
  }

  private int findActiveEntryIndex() {
    if (activeEntryId == null) {
      return -1;
    }

    for (int index = 0; index < journalEntries.size(); index++) {
      if (activeEntryId.equals(journalEntries.get(index).id)) {
        return index;
      }
    }
    return -1;
  }

  private void playEntranceIfNeeded() {
    if (hasPlayedEntrance) {
      return;
    }

    hasPlayedEntrance = true;
    if (TAB_JOURNAL.equals(activeTab)) {
      UiMotion.staggerEntrance(journalTitleBlock, journalSheet, journalActionRow, bottomNavShell);
    } else if (TAB_ANNIVERSARY.equals(activeTab)) {
      UiMotion.staggerEntrance(anniversaryTitleBlock, anniversarySheet, bottomNavShell);
    } else {
      UiMotion.staggerEntrance(todoHeaderBlock, todoSheet, todoList, bottomNavShell);
    }
  }

  private String resolveMoonPhase(int entryCount) {
    String[] phases = new String[] { "新月", "蛾眉", "上弦", "盈凸", "满月", "亏凸", "下弦", "残月" };
    if (entryCount <= 0) {
      return phases[0];
    }
    return phases[entryCount % phases.length];
  }

  private String resolvePlaceholderCopy(JournalEntry entry) {
    return switch (entry.category) {
      case "growth" -> "把今天长出来的一点清醒，安静放进这一页。";
      case "conflict" -> "争吵之后的边界、理解和反思，也值得被认真留下。";
      case "outing" -> "一起出去玩的快乐，往往会在很多天之后继续发光。";
      default -> "那些轻轻发生的小片刻，也值得被认真保存。";
    };
  }

  private String resolveInsightText(JournalEntry entry) {
    return switch (entry.category) {
      case "growth" -> "你不是突然改变的，而是一页一页写着写着，开始更懂自己。";
      case "conflict" -> "愿你在复盘争执的时候，也能照顾到自己的感受。";
      case "outing" -> "有些并肩同行的时刻，会在以后很久都继续温柔。";
      default -> "普通日子被认真留住，也会慢慢长出属于自己的重量。";
    };
  }

  @Override
  protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
    super.onActivityResult(requestCode, resultCode, data);

    if (resultCode != RESULT_OK || data == null) {
      return;
    }

    if (requestCode == REQUEST_EDIT || requestCode == REQUEST_LIBRARY || requestCode == REQUEST_DETAIL) {
      String returnedEntryId = data.getStringExtra(EditorActivity.EXTRA_ENTRY_ID);
      String deletedEntryId = data.getStringExtra(EditorActivity.EXTRA_DELETED_ENTRY_ID);
      if (deletedEntryId != null && deletedEntryId.equals(activeEntryId)) {
        activeEntryId = null;
      }
      if (returnedEntryId != null && !returnedEntryId.isEmpty()) {
        activeEntryId = returnedEntryId;
      }
      reloadJournalEntries();
      switchTab(TAB_JOURNAL);
    }
  }
}
