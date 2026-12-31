package com.findora.app.data.db;

/**
 * Schema contract for the local Findora SQLite database.
 */
public final class DatabaseContract {

    public static final String DATABASE_NAME = "findora.db";
    public static final int DATABASE_VERSION = 3;

    private DatabaseContract() {
    }

    public static final class UsersTable {
        public static final String TABLE_NAME = "users";
        public static final String COL_USER_ID = "user_id";
        public static final String COL_FULL_NAME = "full_name";
        public static final String COL_EMAIL = "email";
        public static final String COL_PASSWORD_HASH = "password_hash";
        public static final String COL_PHONE_NUMBER = "phone_number";
        public static final String COL_PROFILE_IMAGE_URL = "profile_image_url";
        public static final String COL_LOCATION_AREA = "location_area";
        public static final String COL_ROLE = "role";
        public static final String COL_CREATED_AT = "created_at";
        public static final String COL_VERIFIED = "verified";

        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE_NAME + " (" +
                        COL_USER_ID + " TEXT PRIMARY KEY, " +
                        COL_FULL_NAME + " TEXT NOT NULL, " +
                        COL_EMAIL + " TEXT NOT NULL UNIQUE, " +
                        COL_PASSWORD_HASH + " TEXT NOT NULL, " +
                        COL_PHONE_NUMBER + " TEXT, " +
                        COL_PROFILE_IMAGE_URL + " TEXT, " +
                        COL_LOCATION_AREA + " TEXT, " +
                        COL_ROLE + " TEXT NOT NULL DEFAULT 'USER', " +
                        COL_CREATED_AT + " INTEGER NOT NULL DEFAULT 0, " +
                        COL_VERIFIED + " INTEGER NOT NULL DEFAULT 0" +
                        ");";

        public static final String SQL_INDEX_EMAIL =
                "CREATE INDEX idx_users_email ON " + TABLE_NAME + "(" + COL_EMAIL + ");";

        private UsersTable() {
        }
    }

    /**
     * Shared column names for both lost_items and found_items tables.
     */
    public static final class ItemColumns {
        public static final String COL_REPORT_ID = "report_id";
        public static final String COL_USER_ID = "user_id";
        public static final String COL_REPORTER_NAME = "reporter_name";
        public static final String COL_REPORTER_CONTACT = "reporter_contact";
        public static final String COL_TITLE = "title";
        public static final String COL_DESCRIPTION = "description";
        public static final String COL_STATUS = "status";
        public static final String COL_CATEGORY_ID = "category_id";
        public static final String COL_CATEGORY_NAME = "category_name";
        public static final String COL_LOCATION = "location";
        public static final String COL_LATITUDE = "latitude";
        public static final String COL_LONGITUDE = "longitude";
        public static final String COL_IMAGE_URL = "image_url";
        public static final String COL_EVENT_DATE_MILLIS = "event_date_millis";
        public static final String COL_CREATED_AT = "created_at";
        public static final String COL_UPDATED_AT = "updated_at";
        public static final String COL_REWARD_NOTE = "reward_note";
        public static final String COL_CONTACT_VISIBLE = "contact_visible";

        private ItemColumns() {
        }
    }

    public static final class LostItemsTable {
        public static final String TABLE_NAME = "lost_items";

        public static final String SQL_CREATE = buildItemTableSql(TABLE_NAME);

        public static final String SQL_INDEX_CREATED =
                "CREATE INDEX idx_lost_items_created ON " + TABLE_NAME + "(" + ItemColumns.COL_CREATED_AT + " DESC);";

        public static final String SQL_INDEX_USER =
                "CREATE INDEX idx_lost_items_user ON " + TABLE_NAME + "(" + ItemColumns.COL_USER_ID + ");";

        public static final String SQL_INDEX_CATEGORY =
                "CREATE INDEX idx_lost_items_category ON " + TABLE_NAME + "(" + ItemColumns.COL_CATEGORY_ID + ");";

        private LostItemsTable() {
        }
    }

    public static final class FoundItemsTable {
        public static final String TABLE_NAME = "found_items";

        public static final String SQL_CREATE = buildItemTableSql(TABLE_NAME);

        public static final String SQL_INDEX_CREATED =
                "CREATE INDEX idx_found_items_created ON " + TABLE_NAME + "(" + ItemColumns.COL_CREATED_AT + " DESC);";

        public static final String SQL_INDEX_USER =
                "CREATE INDEX idx_found_items_user ON " + TABLE_NAME + "(" + ItemColumns.COL_USER_ID + ");";

        public static final String SQL_INDEX_CATEGORY =
                "CREATE INDEX idx_found_items_category ON " + TABLE_NAME + "(" + ItemColumns.COL_CATEGORY_ID + ");";

        private FoundItemsTable() {
        }
    }

    public static final class NotificationsTable {
        public static final String TABLE_NAME = "notifications";
        public static final String COL_NOTIFICATION_ID = "notification_id";
        public static final String COL_USER_ID = "user_id";
        public static final String COL_RELATED_REPORT_ID = "related_report_id";
        public static final String COL_TITLE = "title";
        public static final String COL_MESSAGE = "message";
        public static final String COL_TYPE = "type";
        public static final String COL_IS_READ = "is_read";
        public static final String COL_CREATED_AT = "created_at";

        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE_NAME + " (" +
                        COL_NOTIFICATION_ID + " TEXT PRIMARY KEY, " +
                        COL_USER_ID + " TEXT NOT NULL, " +
                        COL_RELATED_REPORT_ID + " TEXT, " +
                        COL_TITLE + " TEXT NOT NULL, " +
                        COL_MESSAGE + " TEXT NOT NULL, " +
                        COL_TYPE + " TEXT NOT NULL DEFAULT 'SYSTEM', " +
                        COL_IS_READ + " INTEGER NOT NULL DEFAULT 0, " +
                        COL_CREATED_AT + " INTEGER NOT NULL DEFAULT 0, " +
                        "FOREIGN KEY(" + COL_USER_ID + ") REFERENCES " +
                        UsersTable.TABLE_NAME + "(" + UsersTable.COL_USER_ID + ") ON DELETE CASCADE" +
                        ");";

        public static final String SQL_INDEX_USER_TIME =
                "CREATE INDEX idx_notifications_user_time ON " + TABLE_NAME +
                        "(" + COL_USER_ID + ", " + COL_CREATED_AT + " DESC);";

        private NotificationsTable() {
        }
    }

    public static final class ListingFlagsTable {
        public static final String TABLE_NAME = "listing_flags";
        public static final String COL_FLAG_ID = "flag_id";
        public static final String COL_REPORT_ID = "report_id";
        public static final String COL_REPORT_TYPE = "report_type";
        public static final String COL_REPORTER_USER_ID = "reporter_user_id";
        public static final String COL_REASON = "reason";
        public static final String COL_DETAILS = "details";
        public static final String COL_CREATED_AT = "created_at";

        public static final String SQL_CREATE =
                "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                        COL_FLAG_ID + " TEXT PRIMARY KEY, " +
                        COL_REPORT_ID + " TEXT NOT NULL, " +
                        COL_REPORT_TYPE + " TEXT NOT NULL, " +
                        COL_REPORTER_USER_ID + " TEXT NOT NULL, " +
                        COL_REASON + " TEXT NOT NULL, " +
                        COL_DETAILS + " TEXT, " +
                        COL_CREATED_AT + " INTEGER NOT NULL DEFAULT 0, " +
                        "UNIQUE(" + COL_REPORT_ID + ", " + COL_REPORTER_USER_ID + ")" +
                        ");";

        private ListingFlagsTable() {
        }
    }

    private static String buildItemTableSql(String tableName) {
        return "CREATE TABLE " + tableName + " (" +
                ItemColumns.COL_REPORT_ID + " TEXT PRIMARY KEY, " +
                ItemColumns.COL_USER_ID + " TEXT NOT NULL, " +
                ItemColumns.COL_REPORTER_NAME + " TEXT, " +
                ItemColumns.COL_REPORTER_CONTACT + " TEXT, " +
                ItemColumns.COL_TITLE + " TEXT NOT NULL, " +
                ItemColumns.COL_DESCRIPTION + " TEXT, " +
                ItemColumns.COL_STATUS + " TEXT NOT NULL DEFAULT 'OPEN', " +
                ItemColumns.COL_CATEGORY_ID + " TEXT, " +
                ItemColumns.COL_CATEGORY_NAME + " TEXT, " +
                ItemColumns.COL_LOCATION + " TEXT, " +
                ItemColumns.COL_LATITUDE + " REAL NOT NULL DEFAULT 0, " +
                ItemColumns.COL_LONGITUDE + " REAL NOT NULL DEFAULT 0, " +
                ItemColumns.COL_IMAGE_URL + " TEXT, " +
                ItemColumns.COL_EVENT_DATE_MILLIS + " INTEGER NOT NULL DEFAULT 0, " +
                ItemColumns.COL_CREATED_AT + " INTEGER NOT NULL DEFAULT 0, " +
                ItemColumns.COL_UPDATED_AT + " INTEGER NOT NULL DEFAULT 0, " +
                ItemColumns.COL_REWARD_NOTE + " TEXT, " +
                ItemColumns.COL_CONTACT_VISIBLE + " INTEGER NOT NULL DEFAULT 0, " +
                "FOREIGN KEY(" + ItemColumns.COL_USER_ID + ") REFERENCES " +
                UsersTable.TABLE_NAME + "(" + UsersTable.COL_USER_ID + ") ON DELETE CASCADE" +
                ");";
    }
}
