package com.codex.growthjournal;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class EntryDetailActivity extends AppCompatActivity {
  private static final int REQUEST_EDIT = 5201;

  private final ArrayList<String> imagePaths = new ArrayList<>();

  private TextView detailCategory;
  private TextView detailFavorite;
  private TextView detailDate;
  private TextView detailTitle;
  private TextView detailMeta;
  private TextView detailContent;
  private TextView detailImageCount;
  private ImageView detailImage;
  private View detailImagePlaceholder;
  private LinearLayout detailImageStrip;
  private Button deleteButton;
  private View detailHeaderRow;
  private View detailSheet;

  private String entryId;
  private int selectedImageIndex = 0;
  private boolean hasPlayedEntrance;

  @Override
  protected void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_entry_detail);

    bindViews();
    bindActions();
    loadEntry();
  }

  private void bindViews() {
    detailHeaderRow = findViewById(R.id.detail_header_row);
    detailSheet = findViewById(R.id.detail_sheet);
    detailCategory = findViewById(R.id.detail_category);
    detailFavorite = findViewById(R.id.detail_favorite);
    detailDate = findViewById(R.id.detail_date);
    detailTitle = findViewById(R.id.detail_title);
    detailMeta = findViewById(R.id.detail_meta);
    detailContent = findViewById(R.id.detail_content);
    detailImageCount = findViewById(R.id.detail_image_count);
    detailImage = findViewById(R.id.detail_image);
    detailImagePlaceholder = findViewById(R.id.detail_image_placeholder);
    detailImageStrip = findViewById(R.id.detail_image_strip);
    deleteButton = findViewById(R.id.delete_detail_button);
  }

  private void bindActions() {
    findViewById(R.id.close_detail_button).setOnClickListener(view -> finish());
    findViewById(R.id.edit_detail_button).setOnClickListener(view -> openEditor());
    deleteButton.setOnClickListener(view -> confirmDelete());
  }

  private void loadEntry() {
    entryId = getIntent().getStringExtra(EditorActivity.EXTRA_ENTRY_ID);
    if (entryId == null || entryId.isEmpty()) {
      finish();
      return;
    }

    JournalEntry entry = EntryStorage.find(this, entryId);
    if (entry == null) {
      finish();
      return;
    }

    render(entry);
  }

  private void render(JournalEntry entry) {
    detailCategory.setText(entry.getCategoryLabel());
    detailFavorite.setVisibility(entry.favorite ? View.VISIBLE : View.GONE);
    detailDate.setText(DateUtils.display(entry.date));
    detailTitle.setText(entry.getDisplayTitle());
    detailMeta.setText(DateUtils.relative(entry.updatedAt));
    detailContent.setText(
      entry.content == null || entry.content.trim().isEmpty()
        ? "这一页还没有写下正文，但这一刻已经被认真留下。"
        : entry.content.trim()
    );

    imagePaths.clear();
    imagePaths.addAll(entry.imagePaths);
    if (imagePaths.isEmpty() && entry.imagePath != null && !entry.imagePath.isEmpty()) {
      imagePaths.add(entry.imagePath);
    }

    if (selectedImageIndex >= imagePaths.size()) {
      selectedImageIndex = 0;
    }

    detailImageCount.setText(imagePaths.isEmpty() ? "无图片" : "共 " + imagePaths.size() + " 张图片");
    renderImage();
    renderImageStrip();
    playEntranceIfNeeded();
  }

  private void playEntranceIfNeeded() {
    if (hasPlayedEntrance) {
      return;
    }

    hasPlayedEntrance = true;
    UiMotion.staggerEntrance(detailHeaderRow, detailSheet);
  }

  private void renderImage() {
    if (imagePaths.isEmpty()) {
      detailImage.setImageBitmap(null);
      detailImage.setVisibility(View.GONE);
      detailImagePlaceholder.setVisibility(View.VISIBLE);
      return;
    }

    Bitmap bitmap = ImageUtils.decodeSampledBitmap(imagePaths.get(selectedImageIndex), 1800, 1800);
    if (bitmap == null) {
      detailImage.setImageBitmap(null);
      detailImage.setVisibility(View.GONE);
      detailImagePlaceholder.setVisibility(View.VISIBLE);
      return;
    }

    detailImage.setImageBitmap(bitmap);
    detailImage.setVisibility(View.VISIBLE);
    detailImagePlaceholder.setVisibility(View.GONE);
  }

  private void renderImageStrip() {
    detailImageStrip.removeAllViews();
    detailImageStrip.setVisibility(imagePaths.size() > 1 ? View.VISIBLE : View.GONE);

    for (int index = 0; index < imagePaths.size(); index++) {
      detailImageStrip.addView(buildThumbnail(index));
    }
  }

  private View buildThumbnail(int index) {
    int size = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 74f, getResources().getDisplayMetrics());
    int marginEnd = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 10f, getResources().getDisplayMetrics());
    int padding = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 3f, getResources().getDisplayMetrics());

    FrameLayout frame = new FrameLayout(this);
    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
    params.setMarginEnd(marginEnd);
    frame.setLayoutParams(params);
    frame.setPadding(padding, padding, padding, padding);
    frame.setBackgroundResource(index == selectedImageIndex ? R.drawable.bg_chip_selected : R.drawable.bg_placeholder);

    ImageView thumb = new ImageView(this);
    thumb.setLayoutParams(new FrameLayout.LayoutParams(
      FrameLayout.LayoutParams.MATCH_PARENT,
      FrameLayout.LayoutParams.MATCH_PARENT
    ));
    thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
    Bitmap bitmap = ImageUtils.decodeSampledBitmap(imagePaths.get(index), 240, 240);
    if (bitmap != null) {
      thumb.setImageBitmap(bitmap);
    }
    thumb.setOnClickListener(view -> {
      selectedImageIndex = index;
      renderImage();
      renderImageStrip();
    });
    frame.addView(thumb);

    return frame;
  }

  private void openEditor() {
    Intent intent = new Intent(this, EditorActivity.class);
    intent.putExtra(EditorActivity.EXTRA_ENTRY_ID, entryId);
    startActivityForResult(intent, REQUEST_EDIT);
  }

  private void confirmDelete() {
    new AlertDialog.Builder(this)
      .setTitle("删除这一页")
      .setMessage("删除后，这一页的文字和图片都会一起移除，不能恢复。")
      .setNegativeButton("取消", null)
      .setPositiveButton("删除", (dialog, which) -> deleteEntry())
      .show();
  }

  private void deleteEntry() {
    JournalEntry existingEntry = EntryStorage.find(this, entryId);
    if (existingEntry != null) {
      EntryStorage.delete(this, entryId);
      for (String path : existingEntry.imagePaths) {
        ImageUtils.deleteManagedImage(this, path);
      }
      if (existingEntry.imagePaths.isEmpty() && existingEntry.imagePath != null && !existingEntry.imagePath.isEmpty()) {
        ImageUtils.deleteManagedImage(this, existingEntry.imagePath);
      }
    }

    Intent result = new Intent();
    result.putExtra(EditorActivity.EXTRA_DELETED_ENTRY_ID, entryId);
    setResult(RESULT_OK, result);
    finish();
  }

  @Override
  protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
    super.onActivityResult(requestCode, resultCode, data);

    if (requestCode != REQUEST_EDIT || resultCode != RESULT_OK || data == null) {
      return;
    }

    String returnedEntryId = data.getStringExtra(EditorActivity.EXTRA_ENTRY_ID);
    String deletedEntryId = data.getStringExtra(EditorActivity.EXTRA_DELETED_ENTRY_ID);

    Intent result = new Intent();
    if (deletedEntryId != null && !deletedEntryId.isEmpty()) {
      result.putExtra(EditorActivity.EXTRA_DELETED_ENTRY_ID, deletedEntryId);
      setResult(RESULT_OK, result);
      finish();
      return;
    }

    if (returnedEntryId != null && !returnedEntryId.isEmpty()) {
      entryId = returnedEntryId;
      result.putExtra(EditorActivity.EXTRA_ENTRY_ID, returnedEntryId);
      setResult(RESULT_OK, result);
      loadEntry();
    }
  }
}
