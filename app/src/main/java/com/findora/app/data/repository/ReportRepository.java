package com.findora.app.data.repository;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.findora.app.data.db.FindoraDao;
import com.findora.app.model.ItemReport;
import com.findora.app.util.ValidationUtils;

import java.util.List;
import java.util.UUID;

/**
 * Repository coordinating add, view, update, and delete operations for item reports.
 * Strictly enforces that users may only edit or delete reports they own.
 */
public final class ReportRepository {

    public static final String ERR_LOGIN_REQUIRED = "Please sign in to perform this action.";
    public static final String ERR_EDIT_UNAUTHORIZED = "You can only edit your own reports.";
    public static final String ERR_DELETE_UNAUTHORIZED = "You can only delete your own reports.";
    public static final String ERR_NOT_FOUND = "Report not found.";

    private final FindoraDao dao;

    public ReportRepository(@NonNull Context context) {
        this.dao = new FindoraDao(context);
    }

    public OperationResult<ItemReport> addReport(@NonNull ItemReport report, @Nullable String currentUserId) {
        if (!ValidationUtils.isNotEmpty(currentUserId)) {
            return OperationResult.unauthorized(ERR_LOGIN_REQUIRED);
        }
        String validationError = validateReport(report);
        if (validationError != null) {
            return OperationResult.error(validationError);
        }

        long now = System.currentTimeMillis();
        if (!ValidationUtils.isNotEmpty(report.getReportId())) {
            String prefix = ItemReport.TYPE_FOUND.equalsIgnoreCase(report.getType()) ? "found_" : "lost_";
            report.setReportId(prefix + UUID.randomUUID().toString().substring(0, 8));
        }
        report.setUserId(currentUserId);
        if (!ValidationUtils.isNotEmpty(report.getStatus())) {
            report.setStatus(ItemReport.STATUS_OPEN);
        }
        if (report.getCreatedAt() <= 0L) {
            report.setCreatedAt(now);
        }
        report.setUpdatedAt(now);

        long rowId = dao.insertItemReport(report);
        if (rowId == -1L) {
            return OperationResult.error("Failed to save report.");
        }
        return OperationResult.ok(report, "Report submitted successfully.");
    }

    public OperationResult<ItemReport> getReportById(@NonNull String type, @NonNull String reportId) {
        ItemReport report = dao.getItemReportById(type, reportId);
        if (report == null) {
            return OperationResult.error(ERR_NOT_FOUND);
        }
        return OperationResult.ok(report);
    }

    @NonNull
    public List<ItemReport> getAllReports() {
        return dao.getAllItems();
    }

    @NonNull
    public List<ItemReport> getLostReports() {
        return dao.getLostItems();
    }

    @NonNull
    public List<ItemReport> getFoundReports() {
        return dao.getFoundItems();
    }

    @NonNull
    public List<ItemReport> getReportsByUser(@NonNull String userId) {
        return dao.getItemsByUser(userId);
    }

    @NonNull
    public List<ItemReport> getReportsByCategory(@NonNull String type, @NonNull String categoryId) {
        return dao.getItemsByCategory(type, categoryId);
    }

    @NonNull
    public List<ItemReport> searchReports(@NonNull String type, @NonNull String query) {
        return dao.searchItems(type, query);
    }

    public OperationResult<ItemReport> updateReport(@NonNull ItemReport updatedReport, @Nullable String currentUserId) {
        if (!ValidationUtils.isNotEmpty(currentUserId)) {
            return OperationResult.unauthorized(ERR_LOGIN_REQUIRED);
        }
        ItemReport existing = dao.getItemReportById(updatedReport.getType(), updatedReport.getReportId());
        if (existing == null) {
            return OperationResult.error(ERR_NOT_FOUND);
        }
        if (!canModifyReport(existing, currentUserId)) {
            return OperationResult.unauthorized(ERR_EDIT_UNAUTHORIZED);
        }
        String validationError = validateReport(updatedReport);
        if (validationError != null) {
            return OperationResult.error(validationError);
        }

        updatedReport.setUserId(existing.getUserId());
        updatedReport.setCreatedAt(existing.getCreatedAt());
        updatedReport.setUpdatedAt(System.currentTimeMillis());

        int rows = dao.updateItemReport(updatedReport, currentUserId);
        if (rows <= 0) {
            return OperationResult.unauthorized(ERR_EDIT_UNAUTHORIZED);
        }
        return OperationResult.ok(updatedReport, "Report updated successfully.");
    }

    public OperationResult<Void> updateReportStatus(
            @NonNull String type,
            @NonNull String reportId,
            @NonNull String newStatus,
            @Nullable String currentUserId
    ) {
        if (!ValidationUtils.isNotEmpty(currentUserId)) {
            return OperationResult.unauthorized(ERR_LOGIN_REQUIRED);
        }
        ItemReport existing = dao.getItemReportById(type, reportId);
        if (existing == null) {
            return OperationResult.error(ERR_NOT_FOUND);
        }
        if (!canModifyReport(existing, currentUserId)) {
            return OperationResult.unauthorized(ERR_EDIT_UNAUTHORIZED);
        }
        int rows = dao.updateItemStatus(type, reportId, newStatus, currentUserId);
        if (rows <= 0) {
            return OperationResult.unauthorized(ERR_EDIT_UNAUTHORIZED);
        }
        return OperationResult.ok(null, "Status updated to " + newStatus + ".");
    }

    public OperationResult<Void> deleteReport(
            @NonNull String type,
            @NonNull String reportId,
            @Nullable String currentUserId
    ) {
        if (!ValidationUtils.isNotEmpty(currentUserId)) {
            return OperationResult.unauthorized(ERR_LOGIN_REQUIRED);
        }
        ItemReport existing = dao.getItemReportById(type, reportId);
        if (existing == null) {
            return OperationResult.error(ERR_NOT_FOUND);
        }
        if (!canModifyReport(existing, currentUserId)) {
            return OperationResult.unauthorized(ERR_DELETE_UNAUTHORIZED);
        }
        int rows = dao.deleteItemReport(type, reportId, currentUserId);
        if (rows <= 0) {
            return OperationResult.unauthorized(ERR_DELETE_UNAUTHORIZED);
        }
        return OperationResult.ok(null, "Report deleted.");
    }

    /**
     * Checks whether the requesting user owns the specified report.
     */
    public static boolean canModifyReport(@Nullable ItemReport report, @Nullable String currentUserId) {
        if (report == null || !ValidationUtils.isNotEmpty(currentUserId)) {
            return false;
        }
        return currentUserId.trim().equals(ValidationUtils.safeTrim(report.getUserId()));
    }

    /**
     * Validates mandatory report fields before saving to SQLite.
     * Returns null when valid, or a user-facing error message otherwise.
     */
    @Nullable
    public static String validateReport(@Nullable ItemReport report) {
        if (report == null) {
            return "Report data is missing.";
        }
        if (!ValidationUtils.isNotEmpty(report.getTitle())) {
            return "Please enter an item title.";
        }
        if (!ValidationUtils.isNotEmpty(report.getLocation())) {
            return "Please enter the location.";
        }
        String type = ValidationUtils.safeTrim(report.getType());
        if (!ItemReport.TYPE_LOST.equalsIgnoreCase(type) && !ItemReport.TYPE_FOUND.equalsIgnoreCase(type)) {
            return "Report type must be LOST or FOUND.";
        }
        return null;
    }
}
