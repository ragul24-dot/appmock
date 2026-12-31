package com.findora.app.data.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.NonNull;

import com.findora.app.data.db.DatabaseContract.FoundItemsTable;
import com.findora.app.data.db.DatabaseContract.ListingFlagsTable;
import com.findora.app.data.db.DatabaseContract.LostItemsTable;
import com.findora.app.data.db.DatabaseContract.NotificationsTable;
import com.findora.app.data.db.DatabaseContract.UsersTable;

/**
 * Singleton SQLiteOpenHelper managing Findora's local database schema and lifecycle.
 */
public final class FindoraDatabaseHelper extends SQLiteOpenHelper {

    private static volatile FindoraDatabaseHelper instance;

    private FindoraDatabaseHelper(@NonNull Context context) {
        super(
                context.getApplicationContext(),
                DatabaseContract.DATABASE_NAME,
                null,
                DatabaseContract.DATABASE_VERSION
        );
    }

    @NonNull
    public static FindoraDatabaseHelper getInstance(@NonNull Context context) {
        if (instance == null) {
            synchronized (FindoraDatabaseHelper.class) {
                if (instance == null) {
                    instance = new FindoraDatabaseHelper(context);
                }
            }
        }
        return instance;
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(UsersTable.SQL_CREATE);
        db.execSQL(UsersTable.SQL_INDEX_EMAIL);

        db.execSQL(LostItemsTable.SQL_CREATE);
        db.execSQL(LostItemsTable.SQL_INDEX_CREATED);
        db.execSQL(LostItemsTable.SQL_INDEX_USER);
        db.execSQL(LostItemsTable.SQL_INDEX_CATEGORY);

        db.execSQL(FoundItemsTable.SQL_CREATE);
        db.execSQL(FoundItemsTable.SQL_INDEX_CREATED);
        db.execSQL(FoundItemsTable.SQL_INDEX_USER);
        db.execSQL(FoundItemsTable.SQL_INDEX_CATEGORY);

        db.execSQL(NotificationsTable.SQL_CREATE);
        db.execSQL(NotificationsTable.SQL_INDEX_USER_TIME);

        db.execSQL(ListingFlagsTable.SQL_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + LostItemsTable.TABLE_NAME +
                    " ADD COLUMN " + DatabaseContract.ItemColumns.COL_CONTACT_VISIBLE + " INTEGER NOT NULL DEFAULT 0;");
            db.execSQL("ALTER TABLE " + FoundItemsTable.TABLE_NAME +
                    " ADD COLUMN " + DatabaseContract.ItemColumns.COL_CONTACT_VISIBLE + " INTEGER NOT NULL DEFAULT 0;");
        }
        if (oldVersion < 3) {
            db.execSQL(ListingFlagsTable.SQL_CREATE);
        }
    }
}
