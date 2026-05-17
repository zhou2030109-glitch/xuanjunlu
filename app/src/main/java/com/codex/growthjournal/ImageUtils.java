package com.codex.growthjournal;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.UUID;

public final class ImageUtils {
  private ImageUtils() {
  }

  public static String copyToInternalStorage(Context context, Uri uri) throws Exception {
    File directory = new File(context.getFilesDir(), "entry_images");
    if (!directory.exists()) {
      directory.mkdirs();
    }

    File targetFile = new File(directory, "entry_" + UUID.randomUUID() + ".jpg");

    try (
      InputStream inputStream = context.getContentResolver().openInputStream(uri);
      FileOutputStream outputStream = new FileOutputStream(targetFile)
    ) {
      if (inputStream == null) {
        throw new IllegalStateException("无法读取图片");
      }

      byte[] buffer = new byte[8192];
      int read;

      while ((read = inputStream.read(buffer)) != -1) {
        outputStream.write(buffer, 0, read);
      }
    }

    return targetFile.getAbsolutePath();
  }

  public static Bitmap decodeSampledBitmap(String path, int reqWidth, int reqHeight) {
    if (path == null || path.isEmpty()) {
      return null;
    }

    if (path.startsWith("data:image/")) {
      int separatorIndex = path.indexOf(',');
      if (separatorIndex <= 0) {
        return null;
      }

      byte[] data = Base64.decode(path.substring(separatorIndex + 1), Base64.DEFAULT);
      return BitmapFactory.decodeByteArray(data, 0, data.length);
    }

    BitmapFactory.Options boundsOptions = new BitmapFactory.Options();
    boundsOptions.inJustDecodeBounds = true;
    BitmapFactory.decodeFile(path, boundsOptions);

    BitmapFactory.Options decodeOptions = new BitmapFactory.Options();
    decodeOptions.inSampleSize = calculateInSampleSize(boundsOptions, reqWidth, reqHeight);
    decodeOptions.inPreferredConfig = Bitmap.Config.RGB_565;
    return BitmapFactory.decodeFile(path, decodeOptions);
  }

  public static void deleteManagedImage(Context context, String path) {
    if (path == null || path.isEmpty() || path.startsWith("data:image/")) {
      return;
    }

    File managedDir = new File(context.getFilesDir(), "entry_images");
    File file = new File(path);

    if (file.exists() && file.getAbsolutePath().startsWith(managedDir.getAbsolutePath())) {
      file.delete();
    }
  }

  public static void clearManagedImages(Context context) {
    File managedDir = new File(context.getFilesDir(), "entry_images");
    if (!managedDir.exists()) {
      return;
    }

    File[] files = managedDir.listFiles();
    if (files == null) {
      return;
    }

    for (File file : files) {
      if (file != null && file.isFile()) {
        file.delete();
      }
    }
  }

  public static String readImageBase64(String path) throws Exception {
    if (path == null || path.isEmpty()) {
      return "";
    }

    if (path.startsWith("data:image/")) {
      int separatorIndex = path.indexOf(',');
      return separatorIndex > 0 ? path.substring(separatorIndex + 1) : "";
    }

    File file = new File(path);
    if (!file.exists()) {
      return "";
    }

    byte[] bytes = new byte[(int) file.length()];
    try (FileInputStream inputStream = new FileInputStream(file)) {
      int offset = 0;
      int read;
      while (offset < bytes.length && (read = inputStream.read(bytes, offset, bytes.length - offset)) != -1) {
        offset += read;
      }
    }

    return Base64.encodeToString(bytes, Base64.NO_WRAP);
  }

  public static String writeImageFromBase64(Context context, String base64) throws Exception {
    if (base64 == null || base64.isEmpty()) {
      return "";
    }

    File directory = new File(context.getFilesDir(), "entry_images");
    if (!directory.exists()) {
      directory.mkdirs();
    }

    File targetFile = new File(directory, "imported_" + UUID.randomUUID() + ".jpg");
    byte[] data = Base64.decode(base64, Base64.DEFAULT);

    try (FileOutputStream outputStream = new FileOutputStream(targetFile)) {
      outputStream.write(data);
    }

    return targetFile.getAbsolutePath();
  }

  private static int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
    int height = Math.max(1, options.outHeight);
    int width = Math.max(1, options.outWidth);
    int sampleSize = 1;

    while ((height / sampleSize) > reqHeight * 2 || (width / sampleSize) > reqWidth * 2) {
      sampleSize *= 2;
    }

    return Math.max(1, sampleSize);
  }
}
