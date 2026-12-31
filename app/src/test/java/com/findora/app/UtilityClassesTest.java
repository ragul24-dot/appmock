package com.findora.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.findora.app.util.DateUtils;
import com.findora.app.util.ValidationUtils;

import org.junit.Test;

import java.util.concurrent.TimeUnit;

public class UtilityClassesTest {

    @Test
    public void validationUtils_checksEmailPhoneAndPassword() {
        assertTrue(ValidationUtils.isValidEmail("user@findora.app"));
        assertFalse(ValidationUtils.isValidEmail("not-an-email"));
        assertTrue(ValidationUtils.isValidPhone("+91 9876543210"));
        assertFalse(ValidationUtils.isValidPhone("123"));
        assertTrue(ValidationUtils.isValidPassword("secret1"));
        assertFalse(ValidationUtils.isValidPassword("123"));
        assertTrue(ValidationUtils.isStrongPassword("Findora1"));
        assertFalse(ValidationUtils.isStrongPassword("weakpass"));
        assertTrue(ValidationUtils.passwordsMatch("abc123", "abc123"));
        assertFalse(ValidationUtils.passwordsMatch("abc123", "xyz789"));
        assertTrue(ValidationUtils.isValidCoordinates(11.0168, 76.9558));
        assertFalse(ValidationUtils.isValidCoordinates(120.0, 76.9558));
    }

    @Test
    public void dateUtils_formatsRelativeTimes() {
        long now = 1_700_000_000_000L;
        assertEquals("Just now", DateUtils.formatRelativeTime(now - 20_000L, now));
        assertEquals("5m ago", DateUtils.formatRelativeTime(now - TimeUnit.MINUTES.toMillis(5), now));
        assertEquals("3h ago", DateUtils.formatRelativeTime(now - TimeUnit.HOURS.toMillis(3), now));
        assertEquals("Yesterday", DateUtils.formatRelativeTime(now - TimeUnit.DAYS.toMillis(1), now));
        assertEquals("4d ago", DateUtils.formatRelativeTime(now - TimeUnit.DAYS.toMillis(4), now));
        assertEquals("", DateUtils.formatDate(0L));
    }
}
