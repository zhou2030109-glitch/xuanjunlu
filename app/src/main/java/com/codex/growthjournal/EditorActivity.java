package com.codex.growthjournal;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ClipData;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;

public class EditorActivity extends AppCompatActivity {
  public static final String EXTRA_ENTRY_ID = "extra_entry_id";
  public static final String EXTRA_DELETED_ENTRY_ID = "extra_deleted_entry_id";

  private static final int REQUEST_PICK_IMAGE = 3001;
  private static final int MAX_IMAGES = 6;

  private final List<Button> categoryButtons = new ArrayList<>();
  private final ArrayList<String> currentImagePaths = new ArrayList<>();
  private final ArrayList<String> originalImagePaths = new ArrayList<>();

  private TextView editorHeading;
  private Button dateButton;
  private Button deleteButton;
  private EditText titleInput;
  private EditText contentInput;
  private ImageView imagePreview;
  private LinearLayout imagePlaceholder;
  private LinearLayout imageStrip;
  private TextView imageCountText;

  private String entryId;
  private String selectedCategory = "growth";
  private String selectedDate = DateUtils.today();

  @Override
  protected void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_editor);

    bindViews();
    bindActions();
    bindBackNavigation();
    loadEntryIfNeeded();
    renderCategoryButtons();
    renderDate();
    renderImages();
  }

  private void bindViews() {
    editorHeading = findViewById(R.id.editor_heading);
    dateButton = findViewById(R.id.date_button);
    deleteButton = findViewById(R.id.delete_button);
    titleInput = findViewById(R.id.title_input);
    contentInput = findViewById(R.id.content_input);
    imagePreview = findViewById(R.id.image_preview);
    imagePlaceholder = findViewById(R.id.image_placeholder);
    imageStrip = findViewById(R.id.image_strip);
    imageCountText = findViewById(R.id.image_count_text);

    categoryButtons.add(findViewById(R.id.category_growth));
    categoryButtons.add(findViewById(R.id.category_conflict));
    categoryButtons.add(findViewById(R.id.category_outing));
    categoryButtons.add(findViewById(R.id.category_daily));
  }

  private void bindActions() {
    findViewById(R.id.cancel_button).setOnClickListener(view -> cancelEditing());
    findViewById(R.id.save_button).setOnClickListener(view -> saveEntry());
    deleteButton.setOnClickListener(view -> confirmDelete());
    findViewById(R.id.pick_image_button).setOnClickListener(view -> pickImages());
    findViewById(R.id.remove_image_button).setOnClickListener(view -> clearImages());

    findViewById(R.id.category_growth).setOnClickListener(view -> selectCategory("growth"));
    findViewById(R.id.category_conflict).setOnClickListener(view -> selectCategory("conflict"));
    findViewById(R.id.category_outing).setOnClickListener(view -> selectCategory("outing"));
    findViewById(R.id.category_daily).setOnClickListener(view -> selectCategory("daily"));
    dateButton.setOnClickListener(view -> showDatePicker());
  }

  private void bindBackNavigation() {
    getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
      @Override
      public void handleOnBackPressed() {
        cancelEditing();
      }
    });
  }

  private void cancelEditing() {
    discardUnsavedImages();
    finish();
  }

  private void discardUnsavedImages() {
    for (String path : currentImagePaths) {
      if (!originalImagePaths.contains(path)) {
        ImageUtils.deleteManagedImage(this, path);
      }
    }
  }

  private void loadEntryIfNeeded() {
    entryId = getIntent().getStringExtra(EXTRA_ENTRY_ID);
    if (entryId == null || entryId.isEmpty()) {
      editorHeading.setText(R.string.editor_title_new);
      deleteButton.setVisibility(View.GONE);
      return;
    }

    JournalEntry entry = EntryStorage.find(this, entryId);
    if (entry == null) {
      deleteButton.setVisibility(View.GONE);
      return;
    }

    editorHeading.setText(R.string.editor_title_edit);
    deleteButton.setVisibility(View.VISIBLE);
    selectedCategory = entry.category;
    selectedDate = entry.date;
    titleInput.setText(entry.title);
    contentInput.setText(entry.content);
    currentImagePaths.clear();
    currentImagePaths.addAll(entry.imagePaths);
    if (currentImagePaths.isEmpty() && entry.imagePath != null && !entry.imagePath.isEmpty()) {
      currentImagePaths.add(entry.imagePath);
    }
    originalImagePaths.clear();
    originalImagePaths.addAll(currentImagePaths);
  }

  private void selectCategory(String category) {
    selectedCategory = category;
    renderCategoryButtons();
  }

  private void renderCategoryButtons() {
    updateCategoryButton(findViewById(R.id.category_growth), "growth".equals(selectedCategory));
    updateCategoryButton(findViewById(R.id.category_conflict), "conflict".equals(selectedCategory));
    updateCategoryButton(findViewById(R.id.category_outing), "outing".equals(selectedCategory));
    updateCategoryButton(findViewById(R.id.category_daily), "daily".equals(selectedCategory));
  }

  private void updateCategoryButton(Button button, boolean selected) {
    button.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
    button.setTextColor(getColor(selected ? android.R.color.black : android.R.color.darker_gray));
  }

  private void showDatePicker() {
    Calendar calendar = DateUtils.parseToCalendar(selectedDate);

    new DatePickerDialog(
      this,
      (view, year, month, dayOfMonth) -> {
        selectedDate = DateUtils.buildStorageDate(year, month, dayOfMonth);
        renderDate();
      },
      calendar.get(Calendar.YEAR),
      calendar.get(Calendar.MONTH),
      calendar.get(Calendar.DAY_OF_MONTH)
    ).show();
  }

  private void renderDate() {
    dateButton.setText(DateUtils.display(selectedDate));
  }

  private void pickImages() {
    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
    intent.addCategory(Intent.CATEGORY_OPENABLE);
    intent.setType("image/*");
    intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
    startActivityForResult(intent, REQUEST_PICK_IMAGE);
  }

  @Override
  protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
    super.onActivityResult(requestCode, resultCode, data);

    if (requestCode != REQUEST_PICK_IMAGE || resultCode != RESULT_OK || data == null) {
      return;
    }

    ArrayList<Uri> uris = extractUris(data);
    if (uris.isEmpty()) {
      return;
    }

    try {
      for (Uri uri : uris) {
        if (currentImagePaths.size() >= MAX_IMAGES) {
          Toast.makeText(this, "最多放 " + MAX_IMAGES + " 张图片", Toast.LENGTH_SHORT).show();
          break;
        }
        currentImagePaths.add(ImageUtils.copyToInternalStorage(this, uri));
      }
      renderImages();
    } catch (Exception exception) {
      Toast.makeText(this, "图片读取失败", Toast.LENGTH_SHORT).show();
    }
  }

  private ArrayList<Uri> extractUris(Intent data) {
    ArrayList<Uri> uris = new ArrayList<>();
    ClipData clipData = data.getClipData();
    if (clipData != null) {
      for (int index = 0; index < clipData.getItemCount(); index++) {
        Uri uri = clipData.getItemAt(index).getUri();
        if (uri != null) {
          uris.add(uri);
        }
      }
    } else if (data.getData() != null) {
      uris.add(data.getData());
    }
    return uris;
  }

  private void clearImages() {
    for (String path : currentImagePaths) {
      if (!originalImagePaths.contains(path)) {
        ImageUtils.deleteManagedImage(this, path);
      }
    }
    currentImagePaths.clear();
    renderImages();
  }

  private void renderImages() {
    imageCountText.setText(currentImagePaths.size() + " 张");
    imageStrip.removeAllViews();

    String primaryImagePath = currentImagePaths.isEmpty() ? "" : currentImagePaths.get(0);
    if (primaryImagePath.isEmpty()) {
      imagePreview.setImageBitmap(null);
      imagePreview.setVisibility(View.GONE);
      imagePlaceholder.setVisibility(View.VISIBLE);
    } else {
      Bitmap bitmap = ImageUtils.decodeSampledBitmap(primaryImagePath, 1080, 1080);
      if (bitmap == null) {
        imagePreview.setImageBitmap(null);
        imagePreview.setVisibility(View.GONE);
        imagePlaceholder.setVisibility(View.VISIBLE);
      } else {
        imagePreview.setImageBitmap(bitmap);
        imagePreview.setVisibility(View.VISIBLE);
        imagePlaceholder.setVisibility(View.GONE);
      }
    }

    for (int index = 0; index < currentImagePaths.size(); index++) {
      String path = currentImagePaths.get(index);
      imageStrip.addView(buildThumbnail(path, index));
    }
  }

  private View buildThumbnail(String path, int index) {
    int size = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 88f, getResources().getDisplayMetrics());
    int marginEnd = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 10f, getResources().getDisplayMetrics());

    FrameLayout frame = new FrameLayout(this);
    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
    params.setMarginEnd(marginEnd);
    frame.setLayoutParams(params);
    frame.setBackgroundResource(R.drawable.bg_placeholder);

    ImageView thumb = new ImageView(this);
    thumb.setLayoutParams(new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
    thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
    Bitmap thumbBitmap = ImageUtils.decodeSampledBitmap(path, 240, 240);
    if (thumbBitmap != null) {
      thumb.setImageBitmap(thumbBitmap);
    }
    thumb.setOnClickListener(view -> moveImageToFront(index));
    frame.addView(thumb);

    ImageButton removeButton = new ImageButton(this);
    FrameLayout.LayoutParams removeParams = new FrameLayout.LayoutParams(
      FrameLayout.LayoutParams.WRAP_CONTENT,
      FrameLayout.LayoutParams.WRAP_CONTENT
    );
    removeParams.gravity = Gravity.END | Gravity.TOP;
    removeButton.setLayoutParams(removeParams);
    removeButton.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
    removeButton.setBackgroundColor(0x66000000);
    removeButton.setOnClickListener(view -> removeImage(path));
    frame.addView(removeButton);

    return frame;
  }

  private void moveImageToFront(int index) {
    if (index <= 0 || index >= currentImagePaths.size()) {
      return;
    }

    String selectedPath = currentImagePaths.remove(index);
    currentImagePaths.add(0, selectedPath);
    renderImages();
  }

  private void removeImage(String path) {
    currentImagePaths.remove(path);
    if (!originalImagePaths.contains(path)) {
      ImageUtils.deleteManagedImage(this, path);
    }
    renderImages();
  }

  private void saveEntry() {
    String title = titleInput.getText().toString().trim();
    String content = contentInput.getText().toString().trim();

    if (title.isEmpty() && content.isEmpty()) {
      Toast.makeText(this, "至少写一点标题或内容", Toast.LENGTH_SHORT).show();
      return;
    }

    JournalEntry entry = new JournalEntry();
    entry.id = (entryId == null || entryId.isEmpty()) ? UUID.randomUUID().toString() : entryId;
    entry.category = selectedCategory;
    entry.date = selectedDate;
    entry.title = title;
    entry.content = content;
    entry.imagePaths.clear();
    entry.imagePaths.addAll(currentImagePaths);
    entry.imagePath = entry.getPrimaryImagePath();
    entry.favorite = loadExistingFavorite(entry.id);
    entry.updatedAt = System.currentTimeMillis();

    EntryStorage.upsert(this, entry);

    for (String originalPath : originalImagePaths) {
      if (!currentImagePaths.contains(originalPath)) {
        ImageUtils.deleteManagedImage(this, originalPath);
      }
    }

    Intent result = new Intent();
    result.putExtra(EXTRA_ENTRY_ID, entry.id);
    setResult(RESULT_OK, result);
    finish();
  }

  private void confirmDelete() {
    if (entryId == null || entryId.isEmpty()) {
      return;
    }

    new AlertDialog.Builder(this)
      .setTitle("删除这一页")
      .setMessage("删掉后不会自动恢复，确定要删除吗？")
      .setNegativeButton("取消", null)
      .setPositiveButton("删除", (dialog, which) -> deleteEntry())
      .show();
  }

  private void deleteEntry() {
    JournalEntry existingEntry = EntryStorage.find(this, entryId);
    if (existingEntry == null) {
      finish();
      return;
    }

    EntryStorage.delete(this, entryId);
    for (String path : existingEntry.imagePaths) {
      ImageUtils.deleteManagedImage(this, path);
    }
    if (existingEntry.imagePaths.isEmpty() && existingEntry.imagePath != null && !existingEntry.imagePath.isEmpty()) {
      ImageUtils.deleteManagedImage(this, existingEntry.imagePath);
    }

    Intent result = new Intent();
    result.putExtra(EXTRA_DELETED_ENTRY_ID, entryId);
    setResult(RESULT_OK, result);
    finish();
  }

  private boolean loadExistingFavorite(String targetEntryId) {
    JournalEntry existingEntry = EntryStorage.find(this, targetEntryId);
    return existingEntry != null && existingEntry.favorite;
  }
}
