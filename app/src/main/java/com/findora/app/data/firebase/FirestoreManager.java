package com.findora.app.data.firebase;

import android.content.Context;

import androidx.annotation.NonNull;

import com.findora.app.data.repository.OperationResult;
import com.findora.app.data.repository.ReportRepository;
import com.findora.app.model.ItemReport;
import com.findora.app.model.Notification;
import com.findora.app.model.User;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Cloud Firestore integration helper with graceful fallback to SQLite demo mode.
 */
public final class FirestoreManager {

    public interface CompletionCallback {
        void onComplete(@NonNull OperationResult<Void> result);
    }

    private final boolean useFirebase;
    private final ReportRepository localReports;

    public FirestoreManager(@NonNull Context context) {
        Context appContext = context.getApplicationContext();
        this.useFirebase = FirebaseConfig.isFirebaseAvailable(appContext);
        this.localReports = new ReportRepository(appContext);
    }

    public boolean isUsingFirebase() {
        return useFirebase;
    }

    public void syncUserProfile(@NonNull User user, @NonNull CompletionCallback callback) {
        if (!useFirebase) {
            callback.onComplete(OperationResult.ok(null, "Using SQLite demo mode; cloud sync skipped."));
            return;
        }
        Map<String, Object> doc = new HashMap<>();
        doc.put("userId", user.getUserId());
        doc.put("fullName", user.getFullName());
        doc.put("email", user.getEmail());
        doc.put("phoneNumber", user.getPhoneNumber());
        doc.put("profileImageUrl", user.getProfileImageUrl());
        doc.put("locationArea", user.getLocationArea());
        doc.put("role", user.getRole());
        doc.put("createdAt", user.getCreatedAt());
        doc.put("verified", user.isVerified());

        FirebaseFirestore.getInstance()
                .collection(FirebaseConfig.COLLECTION_USERS)
                .document(user.getUserId())
                .set(doc)
                .addOnSuccessListener(unused -> callback.onComplete(OperationResult.ok(null, "Profile synced.")))
                .addOnFailureListener(e -> callback.onComplete(OperationResult.error(
                        e.getMessage() != null ? e.getMessage() : "Firestore profile sync failed.")));
    }

    public void syncReport(@NonNull ItemReport report, @NonNull CompletionCallback callback) {
        if (!useFirebase) {
            callback.onComplete(OperationResult.ok(null, "Saved locally (SQLite demo mode)."));
            return;
        }
        String collection = ItemReport.TYPE_FOUND.equalsIgnoreCase(report.getType())
                ? FirebaseConfig.COLLECTION_FOUND_ITEMS
                : FirebaseConfig.COLLECTION_LOST_ITEMS;

        Map<String, Object> doc = new HashMap<>();
        doc.put("reportId", report.getReportId());
        doc.put("userId", report.getUserId());
        doc.put("reporterName", report.getReporterName());
        doc.put("reporterContact", report.getReporterContact());
        doc.put("title", report.getTitle());
        doc.put("description", report.getDescription());
        doc.put("type", report.getType());
        doc.put("status", report.getStatus());
        doc.put("categoryId", report.getCategoryId());
        doc.put("categoryName", report.getCategoryName());
        doc.put("location", report.getLocation());
        doc.put("latitude", report.getLatitude());
        doc.put("longitude", report.getLongitude());
        doc.put("imageUrl", report.getImageUrl());
        doc.put("eventDateMillis", report.getEventDateMillis());
        doc.put("createdAt", report.getCreatedAt());
        doc.put("updatedAt", report.getUpdatedAt());
        doc.put("rewardNote", report.getRewardNote());
        doc.put("contactVisible", report.isContactVisible());

        FirebaseFirestore.getInstance()
                .collection(collection)
                .document(report.getReportId())
                .set(doc)
                .addOnSuccessListener(unused -> callback.onComplete(OperationResult.ok(null, "Report synced to Firestore.")))
                .addOnFailureListener(e -> callback.onComplete(OperationResult.error(
                        e.getMessage() != null ? e.getMessage() : "Firestore report sync failed.")));
    }

    public void deleteReport(
            @NonNull String type,
            @NonNull String reportId,
            @NonNull String requestingUserId,
            @NonNull CompletionCallback callback
    ) {
        OperationResult<Void> localResult = localReports.deleteReport(type, reportId, requestingUserId);
        if (!localResult.isSuccess()) {
            callback.onComplete(localResult);
            return;
        }
        if (!useFirebase) {
            callback.onComplete(localResult);
            return;
        }
        String collection = ItemReport.TYPE_FOUND.equalsIgnoreCase(type)
                ? FirebaseConfig.COLLECTION_FOUND_ITEMS
                : FirebaseConfig.COLLECTION_LOST_ITEMS;

        FirebaseFirestore.getInstance()
                .collection(collection)
                .document(reportId)
                .delete()
                .addOnSuccessListener(unused -> callback.onComplete(OperationResult.ok(null, "Report deleted from Firestore.")))
                .addOnFailureListener(e -> callback.onComplete(OperationResult.error(
                        e.getMessage() != null ? e.getMessage() : "Firestore delete failed.")));
    }

    public void pushNotification(@NonNull Notification notification, @NonNull CompletionCallback callback) {
        if (!useFirebase) {
            callback.onComplete(OperationResult.ok(null, "Notification kept locally (SQLite demo mode)."));
            return;
        }
        FirebaseFirestore.getInstance()
                .collection(FirebaseConfig.COLLECTION_NOTIFICATIONS)
                .document(notification.getNotificationId())
                .set(notification)
                .addOnSuccessListener(unused -> callback.onComplete(OperationResult.ok(null, "Notification synced.")))
                .addOnFailureListener(e -> callback.onComplete(OperationResult.error(
                        e.getMessage() != null ? e.getMessage() : "Notification sync failed.")));
    }
}
