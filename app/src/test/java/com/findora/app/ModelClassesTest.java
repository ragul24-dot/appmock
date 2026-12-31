package com.findora.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.findora.app.model.Category;
import com.findora.app.model.ItemReport;
import com.findora.app.model.Notification;
import com.findora.app.model.User;

import org.junit.Test;

import java.util.List;

public class ModelClassesTest {

    @Test
    public void userModel_preservesFields() {
        User user = new User("u1", "Ragul K", "ragul@example.com", "9876543210",
                "https://example.com/p.png", "Main Campus", User.ROLE_USER, 1000L, true);
        assertEquals("u1", user.getUserId());
        assertEquals("Ragul K", user.getFullName());
        assertEquals("ragul@example.com", user.getEmail());
        assertEquals("9876543210", user.getPhoneNumber());
        assertEquals("Main Campus", user.getLocationArea());
        assertEquals(User.ROLE_USER, user.getRole());
        assertEquals(1000L, user.getCreatedAt());
        assertTrue(user.isVerified());
    }

    @Test
    public void itemReportModel_helpersWorkCorrectly() {
        ItemReport report = new ItemReport(
                "r1", "u1", "Ragul K", "9876543210",
                "Black Wallet", "Leather wallet lost near library",
                ItemReport.TYPE_LOST, ItemReport.STATUS_OPEN,
                "cat_documents", "ID & Documents", "Central Library",
                11.0168, 76.9558, "", 2000L, 2100L, 2200L, "Thank you"
        );
        assertEquals("r1", report.getReportId());
        assertEquals("Black Wallet", report.getTitle());
        assertTrue(report.isLost());
        assertFalse(report.isResolved());
        report.setStatus(ItemReport.STATUS_RESOLVED);
        assertTrue(report.isResolved());
    }

    @Test
    public void categoryModel_returnsDefaultCategories() {
        List<Category> defaults = Category.getDefaultCategories();
        assertFalse(defaults.isEmpty());
        assertEquals("cat_electronics", defaults.get(0).getCategoryId());
        assertTrue(defaults.get(0).isActive());
    }

    @Test
    public void notificationModel_tracksReadState() {
        Notification notification = new Notification(
                "n1", "u1", "r1",
                "Possible Match Found", "A wallet was reported near Central Library.",
                Notification.TYPE_MATCH, false, 3000L
        );
        assertEquals("n1", notification.getNotificationId());
        assertEquals(Notification.TYPE_MATCH, notification.getType());
        assertFalse(notification.isRead());
        notification.setRead(true);
        assertTrue(notification.isRead());
    }
}
