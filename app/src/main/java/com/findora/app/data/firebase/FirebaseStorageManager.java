package com.findora.app.data.firebase;

import android.content.Context;
import android.graphics.Bitmap;

import androidx.annotation.NonNull;

import com.findora.app.data.repository.OperationResult;
import com.findora.app.util.ImageUtils;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

/**
 * Firebase Storage integration helper for report and profile images.
 * Returns a graceful fallback notice when Firebase is not configured.
 */
public final class FirebaseStorageManager {

    public interface UploadCallback {
        void onComplete(@NonNull OperationResult<String> result);
    }

    private final boolean useFirebase;

    public FirebaseStorageManager(@NonNull Context context) {
        this.useFirebase = FirebaseConfig.isFirebaseAvailable(context.getApplicationContext());
    }

    public boolean isUsingFirebase() {
        return useFirebase;
    }

    public void uploadReportImage(
            @NonNull String reportId,
            @NonNull Bitmap bitmap,
            @NonNull UploadCallback callback
    ) {
        uploadJpeg(FirebaseConfig.STORAGE_REPORTS_PATH + reportId + ".jpg", bitmap, callback);
    }

    public void uploadProfileImage(
            @NonNull String userId,
            @NonNull Bitmap bitmap,
            @NonNull UploadCallback callback
    ) {
        uploadJpeg(FirebaseConfig.STORAGE_PROFILES_PATH + userId + ".jpg", bitmap, callback);
    }

    private void uploadJpeg(
            @NonNull String remotePath,
            @NonNull Bitmap bitmap,
            @NonNull UploadCallback callback
    ) {
        if (!useFirebase) {
            callback.onComplete(OperationResult.ok("", "Firebase Storage not configured; keeping local SQLite image reference."));
            return;
        }
        byte[] jpegBytes = ImageUtils.compressBitmapToJpeg(bitmap, 80);
        StorageReference ref = FirebaseStorage.getInstance().getReference().child(remotePath);
        ref.putBytes(jpegBytes)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null) {
                        throw task.getException();
                    }
                    return ref.getDownloadUrl();
                })
                .addOnSuccessListener(uri ->
                        callback.onComplete(OperationResult.ok(uri.toString(), "Image uploaded.")))
                .addOnFailureListener(e ->
                        callback.onComplete(OperationResult.error(
                                e.getMessage() != null ? e.getMessage() : "Image upload failed.")));
    }
}
