package com.findora.app.util;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Helper utilities for safely decoding, scaling, compressing, and encoding images.
 */
public final class ImageUtils {

    private static final int DEFAULT_MAX_DIMENSION = 1080;
    private static final int DEFAULT_JPEG_QUALITY = 80;

    private ImageUtils() {
    }

    @Nullable
    public static Bitmap decodeSampledBitmapFromUri(@NonNull Context context, @NonNull Uri uri) {
        return decodeSampledBitmapFromUri(context, uri, DEFAULT_MAX_DIMENSION, DEFAULT_MAX_DIMENSION);
    }

    @Nullable
    public static Bitmap decodeSampledBitmapFromUri(
            @NonNull Context context,
            @NonNull Uri uri,
            int reqWidth,
            int reqHeight
    ) {
        ContentResolver resolver = context.getContentResolver();
        BitmapFactory.Options boundsOptions = new BitmapFactory.Options();
        boundsOptions.inJustDecodeBounds = true;

        try (InputStream boundsStream = resolver.openInputStream(uri)) {
            if (boundsStream == null) {
                return null;
            }
            BitmapFactory.decodeStream(boundsStream, null, boundsOptions);
        } catch (IOException | SecurityException e) {
            return null;
        }

        BitmapFactory.Options decodeOptions = new BitmapFactory.Options();
        decodeOptions.inSampleSize = calculateInSampleSize(boundsOptions, reqWidth, reqHeight);

        try (InputStream decodeStream = resolver.openInputStream(uri)) {
            if (decodeStream == null) {
                return null;
            }
            return BitmapFactory.decodeStream(decodeStream, null, decodeOptions);
        } catch (IOException | SecurityException | OutOfMemoryError e) {
            return null;
        }
    }

    public static int calculateInSampleSize(
            @NonNull BitmapFactory.Options options,
            int reqWidth,
            int reqHeight
    ) {
        int height = options.outHeight;
        int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            int halfHeight = height / 2;
            int halfWidth = width / 2;
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return Math.max(1, inSampleSize);
    }

    @NonNull
    public static byte[] compressBitmapToJpeg(@NonNull Bitmap bitmap, int quality) {
        int safeQuality = Math.max(10, Math.min(100, quality));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, safeQuality, output);
        return output.toByteArray();
    }

    @NonNull
    public static String bitmapToBase64(@NonNull Bitmap bitmap) {
        byte[] bytes = compressBitmapToJpeg(bitmap, DEFAULT_JPEG_QUALITY);
        return Base64.encodeToString(bytes, Base64.NO_WRAP);
    }

    @Nullable
    public static Bitmap base64ToBitmap(@Nullable String encoded) {
        if (ValidationUtils.isNotEmpty(encoded)) {
            try {
                byte[] decoded = Base64.decode(encoded, Base64.DEFAULT);
                return BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
            } catch (IllegalArgumentException | OutOfMemoryError e) {
                return null;
            }
        }
        return null;
    }

    @Nullable
    public static String getMimeType(@NonNull Context context, @NonNull Uri uri) {
        return context.getContentResolver().getType(uri);
    }
}
