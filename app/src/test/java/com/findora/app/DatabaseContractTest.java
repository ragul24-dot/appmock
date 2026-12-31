package com.findora.app;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.findora.app.data.db.DatabaseContract;
import com.findora.app.data.db.PasswordHasher;

import org.junit.Test;

public class DatabaseContractTest {

    @Test
    public void contract_containsAllRequiredTables() {
        assertTrue(DatabaseContract.UsersTable.SQL_CREATE.contains("CREATE TABLE users"));
        assertTrue(DatabaseContract.LostItemsTable.SQL_CREATE.contains("CREATE TABLE lost_items"));
        assertTrue(DatabaseContract.FoundItemsTable.SQL_CREATE.contains("CREATE TABLE found_items"));
        assertTrue(DatabaseContract.NotificationsTable.SQL_CREATE.contains("CREATE TABLE notifications"));
    }

    @Test
    public void passwordHasher_saltsAndVerifiesPasswords() {
        String hash1 = PasswordHasher.hashPassword("Findora@2026");
        String hash2 = PasswordHasher.hashPassword("Findora@2026");
        assertFalse(hash1.equals(hash2));
        assertTrue(PasswordHasher.verifyPassword("Findora@2026", hash1));
        assertFalse(PasswordHasher.verifyPassword("wrongPassword", hash1));
    }
}
