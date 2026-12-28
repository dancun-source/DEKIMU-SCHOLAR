package org.dekimu.scholar.media;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.provider.OpenableColumns;

import org.dekimu.scholar.data.PhotoAssetEntity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Locale;
import java.util.UUID;

/**
 * App-private photo storage. Originals are preserved; a bounded display
 * derivative is generated for list and detail rendering.
 */
public final class PhotoStorage {

    public static final long MAX_ORIGINAL_BYTES = 25L * 1024 * 1024;
    private static final int MAX_DISPLAY_EDGE = 1600;

    private PhotoStorage() {
    }

    public static final class ImportedPhoto {
        public final String id;
        public final String originalPath;
        public final String displayPath;
        public final String displayName;
        public final String mimeType;

        ImportedPhoto(String id, String originalPath, String displayPath,
                      String displayName, String mimeType) {
            this.id = id;
            this.originalPath = originalPath;
            this.displayPath = displayPath;
            this.displayName = displayName;
            this.mimeType = mimeType;
        }
    }

    public static ImportedPhoto importImage(Context context, Uri uri) throws IOException {
        if (uri == null) {
            throw new IOException("No image selected.");
        }
        ContentResolver resolver = context.getContentResolver();
        String mime = resolver.getType(uri);
        if (!isSupportedMime(mime)) {
            throw new IOException("Only JPEG, PNG and WebP images can be uploaded.");
        }

        String id = UUID.randomUUID().toString();
        File directory = new File(context.getFilesDir(), "photo_library");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Unable to create the private photo library.");
        }

        String extension = extensionFor(mime);
        File original = new File(directory, "original_" + id + "." + extension);
        copyBounded(resolver, uri, original);

        File derivative = new File(directory, "display_" + id + ".jpg");
        boolean derivativeReady = createDisplayDerivative(original, derivative);
        String displayPath = derivativeReady ? derivative.getAbsolutePath() : original.getAbsolutePath();
        if (!derivativeReady) {
            deleteQuietly(derivative);
        }

        String displayName = queryDisplayName(resolver, uri);
        if (displayName == null || displayName.trim().isEmpty()) {
            displayName = "Photo " + id.substring(0, 8);
        }

        return new ImportedPhoto(id, original.getAbsolutePath(), displayPath, displayName, mime);
    }

    public static void deleteAssetFiles(PhotoAssetEntity asset) {
        if (asset == null || asset.bundled) {
            return;
        }
        deleteQuietly(new File(asset.originalPath == null ? "" : asset.originalPath));
        deleteQuietly(new File(asset.displayPath == null ? "" : asset.displayPath));
    }

    public static int resolveDrawable(Context context, String resourceName) {
        if (resourceName == null || resourceName.isEmpty()) {
            return 0;
        }
        return context.getResources().getIdentifier(resourceName, "drawable", context.getPackageName());
    }

    private static boolean isSupportedMime(String mime) {
        if (mime == null) {
            return false;
        }
        String normalized = mime.toLowerCase(Locale.US);
        return normalized.equals("image/jpeg")
                || normalized.equals("image/jpg")
                || normalized.equals("image/png")
                || normalized.equals("image/webp");
    }

    private static String extensionFor(String mime) {
        String normalized = mime.toLowerCase(Locale.US);
        if (normalized.equals("image/png")) {
            return "png";
        }
        if (normalized.equals("image/webp")) {
            return "webp";
        }
        return "jpg";
    }

    private static void copyBounded(ContentResolver resolver, Uri uri, File target) throws IOException {
        try (InputStream input = resolver.openInputStream(uri);
             OutputStream output = new FileOutputStream(target)) {
            if (input == null) {
                throw new IOException("The selected file could not be opened.");
            }
            byte[] buffer = new byte[16 * 1024];
            long total = 0;
            int read;
            while ((read = input.read(buffer)) != -1) {
                total += read;
                if (total > MAX_ORIGINAL_BYTES) {
                    throw new IOException("The selected image is larger than 25 MB.");
                }
                output.write(buffer, 0, read);
            }
        } catch (IOException error) {
            deleteQuietly(target);
            throw error;
        }
    }

    private static boolean createDisplayDerivative(File source, File target) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(source.getAbsolutePath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return false;
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, MAX_DISPLAY_EDGE);
        Bitmap decoded = BitmapFactory.decodeFile(source.getAbsolutePath(), options);
        if (decoded == null) {
            return false;
        }

        Bitmap oriented = applyExifOrientation(source, decoded);
        if (oriented != decoded) {
            decoded.recycle();
        }

        try (OutputStream output = new FileOutputStream(target)) {
            return oriented.compress(Bitmap.CompressFormat.JPEG, 86, output);
        } catch (IOException error) {
            return false;
        } finally {
            oriented.recycle();
        }
    }

    private static int sampleSize(int width, int height, int maxEdge) {
        int largest = Math.max(width, height);
        int sample = 1;
        while (largest / sample > maxEdge) {
            sample *= 2;
        }
        return sample;
    }

    private static Bitmap applyExifOrientation(File source, Bitmap bitmap) {
        try {
            ExifInterface exif = new ExifInterface(source.getAbsolutePath());
            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            Matrix matrix = new Matrix();
            switch (orientation) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    matrix.postRotate(90f);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    matrix.postRotate(180f);
                    break;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    matrix.postRotate(270f);
                    break;
                case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                    matrix.postScale(-1f, 1f);
                    break;
                case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                    matrix.postScale(1f, -1f);
                    break;
                default:
                    return bitmap;
            }
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        } catch (IOException | RuntimeException ignored) {
            return bitmap;
        }
    }

    private static String queryDisplayName(ContentResolver resolver, Uri uri) {
        try (Cursor cursor = resolver.query(uri, new String[]{OpenableColumns.DISPLAY_NAME},
                null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (index >= 0) {
                    return cursor.getString(index);
                }
            }
        } catch (RuntimeException ignored) {
            // Fall through to the generated title.
        }
        return null;
    }

    private static void deleteQuietly(File file) {
        if (file == null || file.getPath() == null || file.getPath().isEmpty()) {
            return;
        }
        if (file.exists()) {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }
}
