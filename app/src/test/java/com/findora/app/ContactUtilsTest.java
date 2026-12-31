package com.findora.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.findora.app.util.ContactUtils;

import org.junit.Test;

public class ContactUtilsTest {

    @Test
    public void sanitizeAndBuildWhatsAppUrl_worksCleanly() {
        assertTrue(ContactUtils.isPhoneNumber("+1 555-0101"));
        assertFalse(ContactUtils.isPhoneNumber("alex@findora.app"));
        assertEquals("15550101", ContactUtils.sanitizePhoneForWhatsApp("+1 (555) 010-1"));
        String url = ContactUtils.buildWhatsAppUrl("+1 555-0101", "Black Wallet");
        assertTrue(url.startsWith("https://wa.me/15550101?text="));
        assertTrue(url.contains("Black+Wallet"));
    }

    @Test
    public void displayContactForViewer_respectsPermissionAndOwnership() {
        assertEquals("Hidden by reporter (send match request)",
                ContactUtils.displayContactForViewer("+1 555-0101", false, false));
        assertEquals("+1 555-0101",
                ContactUtils.displayContactForViewer("+1 555-0101", true, false));
        assertEquals("+1 555-0101",
                ContactUtils.displayContactForViewer("+1 555-0101", false, true));
    }
}
