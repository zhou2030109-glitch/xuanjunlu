package com.codex.growthjournal;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class LibraryActivity extends AppCompatActivity {
  private static final int REQUEST_EDIT = 4101;
  private static final int REQUEST_EXPORT = 4102;
  private static final int REQUEST_IMPORT = 4103;
  private static final int REQUEST_DETAIL = 4104;

  private final Map<Button, String> filterMap = new LinkedHashMap<>();
  private final ArrayList<JournalEntry> allEntries = new ArrayList<>();
  private final ArrayList<JournalEntry> visibleEntries = new ArrayList<>();

  private EntryAdapter adapter;
  private EditText searchInput;
  private TextView countText;
  private String currentFilter = "all";

  @Override
  protected void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_library);

    searchInput = findViewById(R.id.search_input);
    countText = findViewById(R.id.library_count_text);
    RecyclerView recyclerView = findViewById(R.id.entry_list);

    adapter = new EntryAdapter(entry -> openDetail(entry.id));

    recyclerView.setLayoutManager(new LinearLayoutManager(this));
    recyclerView.setAdapter(adapter);

    findViewById(R.id.close_library_button).setOnClickListener(view -> finish());
    findViewById(R.id.add_entry_button).setOnClickListener(view -> {
      Intent intent = new Intent(this, EditorActivity.class);
      startActivityForResult(intent, REQUEST_EDIT);
    });
    findViewById(R.id.todo_button).setOnClickListener(view -> {
      Intent intent = new Intent(this, MainActivity.class);
      intent.putExtra(MainActivity.EXTRA_TAB, MainActivity.TAB_TODO);
      startActivity(intent);
    });
    findViewById(R.id.export_button).setOnClickListener(view -> exportBackup());
    findViewById(R.id.import_button).setOnClickListener(view -> importBackup());
    findViewById(R.id.stats_button).setOnClickListener(view -> startActivity(new Intent(this, StatsActivity.class)));
    findViewById(R.id.anniversary_button).setOnClickListener(view -> {
      Intent intent = new Intent(this, MainActivity.class);
      intent.putExtra(MainActivity.EXTRA_TAB, MainActivity.TAB_ANNIVERSARY);
      startActivity(intent);
    });

    bindFilters();
    searchInput.addTextChangedListener(new TextWatcher() {
      @Override
      public void beforeTextChanged(CharSequence s, int start, int count, int after) {
      }

      @Override
      public void onTextChanged(CharSequence s, int start, int before, int count) {
        applyFilters();
      }

      @Override
      public void afterTextChanged(Editable s) {
      }
    });
  }

  @Override
  protected void onResume() {
    super.onResume();
    reloadEntries();
  }

  private void bindFilters() {
    filterMap.put(findViewById(R.id.filter_all), "all");
    filterMap.put(findViewById(R.id.filter_growth), "growth");
    filterMap.put(findViewById(R.id.filter_conflict), "conflict");
    filterMap.put(findViewById(R.id.filter_outing), "outing");
    filterMap.put(findViewById(R.id.filter_daily), "daily");
    filterMap.put(findViewById(R.id.filter_favorite), "favorite");

    for (Map.Entry<Button, String> filterEntry : filterMap.entrySet()) {
      filterEntry.getKey().setOnClickListener(view -> {
        currentFilter = filterEntry.getValue();
        renderFilterState();
        applyFilters();
      });
    }

    renderFilterState();
  }

  private void renderFilterState() {
    for (Map.Entry<Button, String> filterEntry : filterMap.entrySet()) {
      boolean selected = filterEntry.getValue().equals(currentFilter);
      filterEntry.getKey().setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
      filterEntry.getKey().setTextColor(getColor(selected ? android.R.color.black : android.R.color.darker_gray));
    }
  }

  private void reloadEntries() {
    allEntries.clear();
    allEntries.addAll(EntryStorage.load(this));
    applyFilters();
  }

  private void applyFilters() {
    visibleEntries.clear();
    String query = searchInput.getText().toString().trim().toLowerCase(Locale.ROOT);

    for (JournalEntry entry : allEntries) {
      if (!matchesFilter(entry) || !matchesQuery(entry, query)) {
        continue;
      }
      visibleEntries.add(entry);
    }

    countText.setText("共 " + visibleEntries.size() + " 条记录");
    adapter.submitList(visibleEntries);
  }

  private boolean matchesFilter(JournalEntry entry) {
    if ("all".equals(currentFilter)) {
      return true;
    }

    if ("favorite".equals(currentFilter)) {
      return entry.favorite;
    }

    return currentFilter.equals(entry.category);
  }

  private boolean matchesQuery(JournalEntry entry, String query) {
    if (query.isEmpty()) {
      return true;
    }

    String merged = (entry.title + " " + entry.content + " " + entry.getCategoryLabel()).toLowerCase(Locale.ROOT);
    return merged.contains(query);
  }

  private void openDetail(String entryId) {
    Intent intent = new Intent(this, EntryDetailActivity.class);
    intent.putExtra(EditorActivity.EXTRA_ENTRY_ID, entryId);
    startActivityForResult(intent, REQUEST_DETAIL);
  }

  private void exportBackup() {
    Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
    intent.addCategory(Intent.CATEGORY_OPENABLE);
    intent.setType("application/json");
    intent.putExtra(Intent.EXTRA_TITLE, "xuanjunlu-backup-" + DateUtils.today() + ".json");
    startActivityForResult(intent, REQUEST_EXPORT);
  }

  private void importBackup() {
    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
    intent.addCategory(Intent.CATEGORY_OPENABLE);
    intent.setType("application/json");
    startActivityForResult(intent, REQUEST_IMPORT);
  }

  private void writeBackupToUri(Uri uri) {
    try (OutputStream outputStream = getContentResolver().openOutputStream(uri)) {
      if (outputStream == null) {
        throw new IllegalStateException("无法写入备份文件");
      }

      String backupJson = BackupUtils.buildBackupJson(this, EntryStorage.load(this));
      outputStream.write(backupJson.getBytes(StandardCharsets.UTF_8));
      Toast.makeText(this, "备份导出成功", Toast.LENGTH_SHORT).show();
    } catch (Exception exception) {
      Toast.makeText(this, "备份导出失败", Toast.LENGTH_SHORT).show();
    }
  }

  private void readBackupFromUri(Uri uri) {
    try (InputStream inputStream = getContentResolver().openInputStream(uri)) {
      if (inputStream == null) {
        throw new IllegalStateException("无法读取备份文件");
      }

      ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
      byte[] buffer = new byte[8192];
      int read;
      while ((read = inputStream.read(buffer)) != -1) {
        outputStream.write(buffer, 0, read);
      }
      String rawJson = new String(outputStream.toByteArray(), StandardCharsets.UTF_8);

      new AlertDialog.Builder(this)
        .setTitle("导入备份")
        .setMessage("导入会覆盖当前记录，确定继续吗？")
        .setNegativeButton("取消", null)
        .setPositiveButton("导入", (dialog, which) -> importBackupJson(rawJson))
        .show();
    } catch (Exception exception) {
      Toast.makeText(this, "备份读取失败", Toast.LENGTH_SHORT).show();
    }
  }

  private void importBackupJson(String rawJson) {
    try {
      ArrayList<JournalEntry> previousEntries = EntryStorage.load(this);
      ArrayList<JournalEntry> importedEntries = BackupUtils.parseBackupJson(this, rawJson);
      EntryStorage.replaceAll(this, importedEntries);
      deleteImagesNoLongerReferenced(previousEntries, importedEntries);
      reloadEntries();
      Toast.makeText(this, "备份导入成功", Toast.LENGTH_SHORT).show();
    } catch (Exception exception) {
      Toast.makeText(this, "备份导入失败", Toast.LENGTH_SHORT).show();
    }
  }

  private void deleteImagesNoLongerReferenced(ArrayList<JournalEntry> previousEntries, ArrayList<JournalEntry> currentEntries) {
    Set<String> retainedPaths = collectImagePaths(currentEntries);
    for (String path : collectImagePaths(previousEntries)) {
      if (!retainedPaths.contains(path)) {
        ImageUtils.deleteManagedImage(this, path);
      }
    }
  }

  private Set<String> collectImagePaths(ArrayList<JournalEntry> entries) {
    Set<String> paths = new HashSet<>();
    for (JournalEntry entry : entries) {
      paths.addAll(entry.imagePaths);
      if (entry.imagePath != null && !entry.imagePath.isEmpty()) {
        paths.add(entry.imagePath);
      }
    }
    return paths;
  }

  @Override
  protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
    super.onActivityResult(requestCode, resultCode, data);

    if (resultCode != RESULT_OK || data == null) {
      return;
    }

    if (requestCode == REQUEST_EDIT) {
      String entryId = data.getStringExtra(EditorActivity.EXTRA_ENTRY_ID);
      String deletedEntryId = data.getStringExtra(EditorActivity.EXTRA_DELETED_ENTRY_ID);
      Intent result = new Intent();
      if (entryId != null) {
        result.putExtra(EditorActivity.EXTRA_ENTRY_ID, entryId);
      }
      if (deletedEntryId != null) {
        result.putExtra(EditorActivity.EXTRA_DELETED_ENTRY_ID, deletedEntryId);
      }
      setResult(RESULT_OK, result);
      finish();
      return;
    }

    if (requestCode == REQUEST_DETAIL) {
      String entryId = data.getStringExtra(EditorActivity.EXTRA_ENTRY_ID);
      String deletedEntryId = data.getStringExtra(EditorActivity.EXTRA_DELETED_ENTRY_ID);
      Intent result = new Intent();
      if (entryId != null) {
        result.putExtra(EditorActivity.EXTRA_ENTRY_ID, entryId);
      }
      if (deletedEntryId != null) {
        result.putExtra(EditorActivity.EXTRA_DELETED_ENTRY_ID, deletedEntryId);
      }
      setResult(RESULT_OK, result);
      reloadEntries();
      return;
    }

    Uri uri = data.getData();
    if (uri == null) {
      return;
    }

    if (requestCode == REQUEST_EXPORT) {
      writeBackupToUri(uri);
      return;
    }

    if (requestCode == REQUEST_IMPORT) {
      readBackupFromUri(uri);
    }
  }
}
