package com.findora.app.data.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.findora.app.data.db.DatabaseContract.FoundItemsTable;
import com.findora.app.data.db.DatabaseContract.ItemColumns;
import com.findora.app.data.db.DatabaseContract.ListingFlagsTable;
import com.findora.app.data.db.DatabaseContract.LostItemsTable;
import com.findora.app.data.db.DatabaseContract.NotificationsTable;
import com.findora.app.data.db.DatabaseContract.UsersTable;
import com.findora.app.model.ItemReport;
import com.findora.app.model.Notification;
import com.findora.app.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object providing parameterized CRUD queries for users, lost_items, found_items, and notifications.
 */
public final class FindoraDao {

    private final FindoraDatabaseHelper dbHelper;

    public FindoraDao(@NonNull Context context) {
        this.dbHelper = FindoraDatabaseHelper.getInstance(context);
    }

    // ---- Users ----

    public long insertUser(@NonNull User user, @NonNull String plainPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(UsersTable.COL_USER_ID, user.getUserId());
        values.put(UsersTable.COL_FULL_NAME, user.getFullName());
        values.put(UsersTable.COL_EMAIL, user.getEmail().trim().toLowerCase());
        values.put(UsersTable.COL_PASSWORD_HASH, PasswordHasher.hashPassword(plainPassword));
        values.put(UsersTable.COL_PHONE_NUMBER, user.getPhoneNumber());
        values.put(UsersTable.COL_PROFILE_IMAGE_URL, user.getProfileImageUrl());
        values.put(UsersTable.COL_LOCATION_AREA, user.getLocationArea());
        values.put(UsersTable.COL_ROLE, user.getRole());
        values.put(UsersTable.COL_CREATED_AT, user.getCreatedAt());
        values.put(UsersTable.COL_VERIFIED, user.isVerified() ? 1 : 0);
        return db.insertWithOnConflict(UsersTable.TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_ABORT);
    }

    @Nullable
    public User getUserByEmail(@NonNull String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String normalizedEmail = email.trim().toLowerCase();
        try (Cursor cursor = db.query(
                UsersTable.TABLE_NAME,
                null,
                UsersTable.COL_EMAIL + " = ?",
                new String[]{normalizedEmail},
                null, null, null, "1"
        )) {
            if (cursor.moveToFirst()) {
                return readUser(cursor);
            }
            return null;
        }
    }

    @Nullable
    public User authenticateUser(@NonNull String email, @NonNull String plainPassword) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String normalizedEmail = email.trim().toLowerCase();
        try (Cursor cursor = db.query(
                UsersTable.TABLE_NAME,
                null,
                UsersTable.COL_EMAIL + " = ?",
                new String[]{normalizedEmail},
                null, null, null, "1"
        )) {
            if (cursor.moveToFirst()) {
                String storedHash = cursor.getString(cursor.getColumnIndexOrThrow(UsersTable.COL_PASSWORD_HASH));
                if (PasswordHasher.verifyPassword(plainPassword, storedHash)) {
                    return readUser(cursor);
                }
            }
            return null;
        }
    }

    public int updateUser(@NonNull User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(UsersTable.COL_FULL_NAME, user.getFullName());
        values.put(UsersTable.COL_PHONE_NUMBER, user.getPhoneNumber());
        values.put(UsersTable.COL_PROFILE_IMAGE_URL, user.getProfileImageUrl());
        values.put(UsersTable.COL_LOCATION_AREA, user.getLocationArea());
        values.put(UsersTable.COL_VERIFIED, user.isVerified() ? 1 : 0);
        return db.update(
                UsersTable.TABLE_NAME,
                values,
                UsersTable.COL_USER_ID + " = ?",
                new String[]{user.getUserId()}
        );
    }

    // ---- Lost & Found Items ----

    public long insertItemReport(@NonNull ItemReport report) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String table = tableForType(report.getType());
        return db.insertWithOnConflict(table, null, toItemValues(report), SQLiteDatabase.CONFLICT_REPLACE);
    }

    @Nullable
    public ItemReport getItemReportById(@NonNull String type, @NonNull String reportId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String table = tableForType(type);
        try (Cursor cursor = db.query(
                table,
                null,
                ItemColumns.COL_REPORT_ID + " = ?",
                new String[]{reportId},
                null, null, null, "1"
        )) {
            if (cursor.moveToFirst()) {
                return readItem(cursor, type);
            }
            return null;
        }
    }

    @NonNull
    public List<ItemReport> getLostItems() {
        return getItemsFromTable(LostItemsTable.TABLE_NAME, ItemReport.TYPE_LOST);
    }

    @NonNull
    public List<ItemReport> getFoundItems() {
        return getItemsFromTable(FoundItemsTable.TABLE_NAME, ItemReport.TYPE_FOUND);
    }

    @NonNull
    public List<ItemReport> getAllItems() {
        List<ItemReport> all = new ArrayList<>();
        all.addAll(getLostItems());
        all.addAll(getFoundItems());
        all.sort((a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
        return all;
    }

    @NonNull
    public List<ItemReport> getItemsByUser(@NonNull String userId) {
        List<ItemReport> all = new ArrayList<>();
        all.addAll(getItemsByUserFromTable(LostItemsTable.TABLE_NAME, ItemReport.TYPE_LOST, userId));
        all.addAll(getItemsByUserFromTable(FoundItemsTable.TABLE_NAME, ItemReport.TYPE_FOUND, userId));
        all.sort((a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
        return all;
    }

    @NonNull
    public List<ItemReport> getItemsByCategory(@NonNull String type, @NonNull String categoryId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String table = tableForType(type);
        List<ItemReport> list = new ArrayList<>();
        try (Cursor cursor = db.query(
                table,
                null,
                ItemColumns.COL_CATEGORY_ID + " = ?",
                new String[]{categoryId},
                null, null,
                ItemColumns.COL_CREATED_AT + " DESC"
        )) {
            while (cursor.moveToNext()) {
                list.add(readItem(cursor, type));
            }
        }
        return list;
    }

    @NonNull
    public List<ItemReport> searchItems(@NonNull String type, @NonNull String query) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String table = tableForType(type);
        String like = "%" + query.trim() + "%";
        List<ItemReport> results = new ArrayList<>();
        try (Cursor cursor = db.query(
                table,
                null,
                ItemColumns.COL_TITLE + " LIKE ? OR " +
                        ItemColumns.COL_DESCRIPTION + " LIKE ? OR " +
                        ItemColumns.COL_LOCATION + " LIKE ? OR " +
                        ItemColumns.COL_CATEGORY_NAME + " LIKE ?",
                new String[]{like, like, like, like},
                null, null,
                ItemColumns.COL_CREATED_AT + " DESC"
        )) {
            while (cursor.moveToNext()) {
                results.add(readItem(cursor, type));
            }
        }
        return results;
    }

    /**
     * Updates a report only when owned by requestingUserId.
     * Returns 1 if updated, 0 if missing or not owned by requestingUserId.
     */
    public int updateItemReport(@NonNull ItemReport report, @NonNull String requestingUserId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(ItemColumns.COL_TITLE, report.getTitle());
        values.put(ItemColumns.COL_DESCRIPTION, report.getDescription());
        values.put(ItemColumns.COL_STATUS, report.getStatus());
        values.put(ItemColumns.COL_CATEGORY_ID, report.getCategoryId());
        values.put(ItemColumns.COL_CATEGORY_NAME, report.getCategoryName());
        values.put(ItemColumns.COL_LOCATION, report.getLocation());
        values.put(ItemColumns.COL_LATITUDE, report.getLatitude());
        values.put(ItemColumns.COL_LONGITUDE, report.getLongitude());
        values.put(ItemColumns.COL_IMAGE_URL, report.getImageUrl());
        values.put(ItemColumns.COL_EVENT_DATE_MILLIS, report.getEventDateMillis());
        values.put(ItemColumns.COL_UPDATED_AT, System.currentTimeMillis());
        values.put(ItemColumns.COL_REWARD_NOTE, report.getRewardNote());
        values.put(ItemColumns.COL_CONTACT_VISIBLE, report.isContactVisible() ? 1 : 0);

        return db.update(
                tableForType(report.getType()),
                values,
                ItemColumns.COL_REPORT_ID + " = ? AND " + ItemColumns.COL_USER_ID + " = ?",
                new String[]{report.getReportId(), requestingUserId}
        );
    }

    /**
     * Updates report status only when owned by requestingUserId.
     */
    public int updateItemStatus(
            @NonNull String type,
            @NonNull String reportId,
            @NonNull String status,
            @NonNull String requestingUserId
    ) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(ItemColumns.COL_STATUS, status);
        values.put(ItemColumns.COL_UPDATED_AT, System.currentTimeMillis());
        return db.update(
                tableForType(type),
                values,
                ItemColumns.COL_REPORT_ID + " = ? AND " + ItemColumns.COL_USER_ID + " = ?",
                new String[]{reportId, requestingUserId}
        );
    }

    /**
     * Deletes a report only when owned by requestingUserId.
     * Returns 1 if deleted, 0 if missing or not owned by requestingUserId.
     */
    public int deleteItemReport(
            @NonNull String type,
            @NonNull String reportId,
            @NonNull String requestingUserId
    ) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete(
                tableForType(type),
                ItemColumns.COL_REPORT_ID + " = ? AND " + ItemColumns.COL_USER_ID + " = ?",
                new String[]{reportId, requestingUserId}
        );
    }

    // ---- Notifications ----

    public long insertNotification(@NonNull Notification notification) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(NotificationsTable.COL_NOTIFICATION_ID, notification.getNotificationId());
        values.put(NotificationsTable.COL_USER_ID, notification.getUserId());
        values.put(NotificationsTable.COL_RELATED_REPORT_ID, notification.getRelatedReportId());
        values.put(NotificationsTable.COL_TITLE, notification.getTitle());
        values.put(NotificationsTable.COL_MESSAGE, notification.getMessage());
        values.put(NotificationsTable.COL_TYPE, notification.getType());
        values.put(NotificationsTable.COL_IS_READ, notification.isRead() ? 1 : 0);
        values.put(NotificationsTable.COL_CREATED_AT, notification.getCreatedAt());
        return db.insertWithOnConflict(
                NotificationsTable.TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    @NonNull
    public List<Notification> getNotificationsForUser(@NonNull String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<Notification> list = new ArrayList<>();
        try (Cursor cursor = db.query(
                NotificationsTable.TABLE_NAME,
                null,
                NotificationsTable.COL_USER_ID + " = ?",
                new String[]{userId},
                null, null,
                NotificationsTable.COL_CREATED_AT + " DESC"
        )) {
            while (cursor.moveToNext()) {
                list.add(readNotification(cursor));
            }
        }
        return list;
    }

    public int markNotificationRead(@NonNull String notificationId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(NotificationsTable.COL_IS_READ, 1);
        return db.update(
                NotificationsTable.TABLE_NAME,
                values,
                NotificationsTable.COL_NOTIFICATION_ID + " = ?",
                new String[]{notificationId}
        );
    }

    public int markAllNotificationsRead(@NonNull String userId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(NotificationsTable.COL_IS_READ, 1);
        return db.update(
                NotificationsTable.TABLE_NAME,
                values,
                NotificationsTable.COL_USER_ID + " = ? AND " + NotificationsTable.COL_IS_READ + " = 0",
                new String[]{userId}
        );
    }

    // ---- Safety Listing Flags ----

    public boolean hasUserFlaggedReport(@NonNull String reportId, @NonNull String reporterUserId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                ListingFlagsTable.TABLE_NAME,
                new String[]{ListingFlagsTable.COL_FLAG_ID},
                ListingFlagsTable.COL_REPORT_ID + " = ? AND " +
                        ListingFlagsTable.COL_REPORTER_USER_ID + " = ?",
                new String[]{reportId, reporterUserId},
                null, null, null, "1"
        )) {
            return cursor.moveToFirst();
        }
    }

    public long insertListingFlag(
            @NonNull String flagId,
            @NonNull String reportId,
            @NonNull String reportType,
            @NonNull String reporterUserId,
            @NonNull String reason,
            @NonNull String details
    ) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(ListingFlagsTable.COL_FLAG_ID, flagId);
        values.put(ListingFlagsTable.COL_REPORT_ID, reportId);
        values.put(ListingFlagsTable.COL_REPORT_TYPE, reportType);
        values.put(ListingFlagsTable.COL_REPORTER_USER_ID, reporterUserId);
        values.put(ListingFlagsTable.COL_REASON, reason);
        values.put(ListingFlagsTable.COL_DETAILS, details);
        values.put(ListingFlagsTable.COL_CREATED_AT, System.currentTimeMillis());
        return db.insertWithOnConflict(
                ListingFlagsTable.TABLE_NAME, null, values, SQLiteDatabase.CONFLICT_IGNORE);
    }

    public int getUnreadNotificationCount(@NonNull String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + NotificationsTable.TABLE_NAME +
                        " WHERE " + NotificationsTable.COL_USER_ID + " = ? AND " +
                        NotificationsTable.COL_IS_READ + " = 0",
                new String[]{userId}
        )) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    // ---- Helpers ----

    private String tableForType(String type) {
        return ItemReport.TYPE_FOUND.equalsIgnoreCase(type)
                ? FoundItemsTable.TABLE_NAME
                : LostItemsTable.TABLE_NAME;
    }

    private List<ItemReport> getItemsFromTable(String tableName, String type) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<ItemReport> list = new ArrayList<>();
        try (Cursor cursor = db.query(
                tableName,
                null, null, null, null, null,
                ItemColumns.COL_CREATED_AT + " DESC"
        )) {
            while (cursor.moveToNext()) {
                list.add(readItem(cursor, type));
            }
        }
        return list;
    }

    private List<ItemReport> getItemsByUserFromTable(String tableName, String type, String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        List<ItemReport> list = new ArrayList<>();
        try (Cursor cursor = db.query(
                tableName,
                null,
                ItemColumns.COL_USER_ID + " = ?",
                new String[]{userId},
                null, null,
                ItemColumns.COL_CREATED_AT + " DESC"
        )) {
            while (cursor.moveToNext()) {
                list.add(readItem(cursor, type));
            }
        }
        return list;
    }

    private ContentValues toItemValues(ItemReport report) {
        ContentValues values = new ContentValues();
        values.put(ItemColumns.COL_REPORT_ID, report.getReportId());
        values.put(ItemColumns.COL_USER_ID, report.getUserId());
        values.put(ItemColumns.COL_REPORTER_NAME, report.getReporterName());
        values.put(ItemColumns.COL_REPORTER_CONTACT, report.getReporterContact());
        values.put(ItemColumns.COL_TITLE, report.getTitle());
        values.put(ItemColumns.COL_DESCRIPTION, report.getDescription());
        values.put(ItemColumns.COL_STATUS, report.getStatus());
        values.put(ItemColumns.COL_CATEGORY_ID, report.getCategoryId());
        values.put(ItemColumns.COL_CATEGORY_NAME, report.getCategoryName());
        values.put(ItemColumns.COL_LOCATION, report.getLocation());
        values.put(ItemColumns.COL_LATITUDE, report.getLatitude());
        values.put(ItemColumns.COL_LONGITUDE, report.getLongitude());
        values.put(ItemColumns.COL_IMAGE_URL, report.getImageUrl());
        values.put(ItemColumns.COL_EVENT_DATE_MILLIS, report.getEventDateMillis());
        values.put(ItemColumns.COL_CREATED_AT, report.getCreatedAt());
        values.put(ItemColumns.COL_UPDATED_AT, report.getUpdatedAt());
        values.put(ItemColumns.COL_REWARD_NOTE, report.getRewardNote());
        values.put(ItemColumns.COL_CONTACT_VISIBLE, report.isContactVisible() ? 1 : 0);
        return values;
    }

    private User readUser(Cursor c) {
        return new User(
                c.getString(c.getColumnIndexOrThrow(UsersTable.COL_USER_ID)),
                c.getString(c.getColumnIndexOrThrow(UsersTable.COL_FULL_NAME)),
                c.getString(c.getColumnIndexOrThrow(UsersTable.COL_EMAIL)),
                c.getString(c.getColumnIndexOrThrow(UsersTable.COL_PHONE_NUMBER)),
                c.getString(c.getColumnIndexOrThrow(UsersTable.COL_PROFILE_IMAGE_URL)),
                c.getString(c.getColumnIndexOrThrow(UsersTable.COL_LOCATION_AREA)),
                c.getString(c.getColumnIndexOrThrow(UsersTable.COL_ROLE)),
                c.getLong(c.getColumnIndexOrThrow(UsersTable.COL_CREATED_AT)),
                c.getInt(c.getColumnIndexOrThrow(UsersTable.COL_VERIFIED)) == 1
        );
    }

    private ItemReport readItem(Cursor c, String type) {
        ItemReport report = new ItemReport(
                c.getString(c.getColumnIndexOrThrow(ItemColumns.COL_REPORT_ID)),
                c.getString(c.getColumnIndexOrThrow(ItemColumns.COL_USER_ID)),
                c.getString(c.getColumnIndexOrThrow(ItemColumns.COL_REPORTER_NAME)),
                c.getString(c.getColumnIndexOrThrow(ItemColumns.COL_REPORTER_CONTACT)),
                c.getString(c.getColumnIndexOrThrow(ItemColumns.COL_TITLE)),
                c.getString(c.getColumnIndexOrThrow(ItemColumns.COL_DESCRIPTION)),
                type,
                c.getString(c.getColumnIndexOrThrow(ItemColumns.COL_STATUS)),
                c.getString(c.getColumnIndexOrThrow(ItemColumns.COL_CATEGORY_ID)),
                c.getString(c.getColumnIndexOrThrow(ItemColumns.COL_CATEGORY_NAME)),
                c.getString(c.getColumnIndexOrThrow(ItemColumns.COL_LOCATION)),
                c.getDouble(c.getColumnIndexOrThrow(ItemColumns.COL_LATITUDE)),
                c.getDouble(c.getColumnIndexOrThrow(ItemColumns.COL_LONGITUDE)),
                c.getString(c.getColumnIndexOrThrow(ItemColumns.COL_IMAGE_URL)),
                c.getLong(c.getColumnIndexOrThrow(ItemColumns.COL_EVENT_DATE_MILLIS)),
                c.getLong(c.getColumnIndexOrThrow(ItemColumns.COL_CREATED_AT)),
                c.getLong(c.getColumnIndexOrThrow(ItemColumns.COL_UPDATED_AT)),
                c.getString(c.getColumnIndexOrThrow(ItemColumns.COL_REWARD_NOTE))
        );
        int contactCol = c.getColumnIndex(ItemColumns.COL_CONTACT_VISIBLE);
        if (contactCol >= 0) {
            report.setContactVisible(c.getInt(contactCol) == 1);
        }
        return report;
    }

    private Notification readNotification(Cursor c) {
        return new Notification(
                c.getString(c.getColumnIndexOrThrow(NotificationsTable.COL_NOTIFICATION_ID)),
                c.getString(c.getColumnIndexOrThrow(NotificationsTable.COL_USER_ID)),
                c.getString(c.getColumnIndexOrThrow(NotificationsTable.COL_RELATED_REPORT_ID)),
                c.getString(c.getColumnIndexOrThrow(NotificationsTable.COL_TITLE)),
                c.getString(c.getColumnIndexOrThrow(NotificationsTable.COL_MESSAGE)),
                c.getString(c.getColumnIndexOrThrow(NotificationsTable.COL_TYPE)),
                c.getInt(c.getColumnIndexOrThrow(NotificationsTable.COL_IS_READ)) == 1,
                c.getLong(c.getColumnIndexOrThrow(NotificationsTable.COL_CREATED_AT))
        );
    }
}
