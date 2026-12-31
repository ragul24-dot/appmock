package com.findora.app.util;

import java.util.regex.Pattern;

/**
 * Pure Java validation helpers for user forms and item reports.
 */
public final class ValidationUtils {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^[+]?[0-9\\s\\-()]{7,15}$"
    );

    private ValidationUtils() {
    }

    public static String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    public static boolean isNotEmpty(String value) {
        return !safeTrim(value).isEmpty();
    }

    public static boolean hasMinLength(String value, int minLength) {
        return safeTrim(value).length() >= minLength;
    }

    public static boolean isValidEmail(String email) {
        String trimmed = safeTrim(email);
        return !trimmed.isEmpty() && EMAIL_PATTERN.matcher(trimmed).matches();
    }

    public static boolean isValidPhone(String phone) {
        String trimmed = safeTrim(phone);
        if (trimmed.isEmpty() || !PHONE_PATTERN.matcher(trimmed).matches()) {
            return false;
        }
        String digits = trimmed.replaceAll("[^0-9]", "");
        return digits.length() >= 7 && digits.length() <= 15;
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isLetter(ch)) hasLetter = true;
            if (Character.isDigit(ch)) hasDigit = true;
        }
        return hasLetter && hasDigit;
    }

    public static boolean passwordsMatch(String password, String confirmPassword) {
        return password != null && password.equals(confirmPassword);
    }

    public static boolean isValidCoordinates(double latitude, double longitude) {
        return !Double.isNaN(latitude) && !Double.isNaN(longitude)
                && latitude >= -90.0 && latitude <= 90.0
                && longitude >= -180.0 && longitude <= 180.0;
    }
}
