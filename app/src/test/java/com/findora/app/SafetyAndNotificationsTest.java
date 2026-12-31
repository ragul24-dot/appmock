package com.findora.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.findora.app.data.db.DatabaseContract;
import com.findora.app.model.Notification;

import org.junit.Test;

public class SafetyAndNotificationsTest {

    @Test
    public void listingFlagsTable_definedInSchemaV3() {
        assertEquals(3, DatabaseContract.DATABASE_VERSION);
        assertTrue(DatabaseContract.ListingFlagsTable.SQL_CREATE.contains("CREATE TABLE IF NOT EXISTS listing_flags"));
        assertTrue(DatabaseContract.ListingFlagsTable.SQL_CREATE.contains("UNIQUE("));
    }

    @Test
    public void notificationTypes_coverAllEvents() {
        assertEquals("MATCH", Notification.TYPE_MATCH);
        assertEquals("CLAIM", Notification.TYPE_CLAIM);
        assertEquals("STATUS_UPDATE", Notification.TYPE_STATUS_UPDATE);
        assertEquals("SYSTEM", Notification.TYPE_SYSTEM);
    }
}
