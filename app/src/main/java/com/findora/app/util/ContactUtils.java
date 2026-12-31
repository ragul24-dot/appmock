package com.findora.app.util;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Pure Java helpers for formatting private contact visibility, phone dialer, and WhatsApp links.
 */
public final class ContactUtils {

    private ContactUtils() {
    }

    public static boolean isPhoneNumber(String contact) {
        return ValidationUtils.isValidPhone(contact);
    }

    public static String sanitizePhoneForWhatsApp(String phone) {
        if (phone == null) {
            return "";
        }
        return phone.replaceAll("[^0-9]", "");
    }

    public static String buildWhatsAppUrl(String phone, String itemTitle) {
        String digits = sanitizePhoneForWhatsApp(phone);
        if (digits.isEmpty()) {
            return "";
        }
        String message = "Hi, I saw your Findora report for \"" + ValidationUtils.safeTrim(itemTitle) + "\".";
        try {
            String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name());
            return "https://wa.me/" + digits + "?text=" + encoded;
        } catch (UnsupportedEncodingException e) {
            return "https://wa.me/" + digits;
        }
    }

    public static String displayContactForViewer(String rawContact, boolean contactPermitted, boolean isOwner) {
        if (isOwner || contactPermitted) {
            return ValidationUtils.isNotEmpty(rawContact) ? rawContact.trim() : "Not set";
        }
        return "Hidden by reporter (send match request)";
    }
}
