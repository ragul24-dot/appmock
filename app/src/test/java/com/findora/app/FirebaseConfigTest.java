package com.findora.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.findora.app.data.firebase.FirebaseConfig;

import org.junit.Test;

public class FirebaseConfigTest {

    @Test
    public void hasValidProjectId_rejectsEmptyAndPlaceholder() {
        assertFalse(FirebaseConfig.hasValidProjectId(null));
        assertFalse(FirebaseConfig.hasValidProjectId(""));
        assertFalse(FirebaseConfig.hasValidProjectId("REPLACE_WITH_PROJECT_ID"));
        assertTrue(FirebaseConfig.hasValidProjectId("findora-prod-123"));
    }

    @Test
    public void collectionsAndPaths_matchSchemaContract() {
        assertEquals("users", FirebaseConfig.COLLECTION_USERS);
        assertEquals("lost_items", FirebaseConfig.COLLECTION_LOST_ITEMS);
        assertEquals("found_items", FirebaseConfig.COLLECTION_FOUND_ITEMS);
        assertEquals("notifications", FirebaseConfig.COLLECTION_NOTIFICATIONS);
        assertEquals("reports/", FirebaseConfig.STORAGE_REPORTS_PATH);
        assertEquals("profiles/", FirebaseConfig.STORAGE_PROFILES_PATH);
    }
}
