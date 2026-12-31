package com.findora.app.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Helper utilities for formatting timestamps and relative durations.
 */
public final class DateUtils {

    private static final String PATTERN_DATE = "dd MMM yyyy";
    private static final String PATTERN_DATE_TIME = "dd MMM yyyy, hh:mm a";
    private static final String PATTERN_TIME = "hh:mm a";

    private DateUtils() {
    }

    public static String formatDate(long timestampMillis) {
        if (timestampMillis <= 0L) {
            return "";
        }
        return new SimpleDateFormat(PATTERN_DATE, Locale.getDefault()).format(new Date(timestampMillis));
    }

    public static String formatDateTime(long timestampMillis) {
        if (timestampMillis <= 0L) {
            return "";
        }
        return new SimpleDateFormat(PATTERN_DATE_TIME, Locale.getDefault()).format(new Date(timestampMillis));
    }

    public static String formatTime(long timestampMillis) {
        if (timestampMillis <= 0L) {
            return "";
        }
        return new SimpleDateFormat(PATTERN_TIME, Locale.getDefault()).format(new Date(timestampMillis));
    }

    public static String formatRelativeTime(long timestampMillis) {
        return formatRelativeTime(timestampMillis, System.currentTimeMillis());
    }

    public static String formatRelativeTime(long timestampMillis, long nowMillis) {
        if (timestampMillis <= 0L) {
            return "";
        }
        long diff = Math.max(0L, nowMillis - timestampMillis);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
        if (minutes < 1) {
            return "Just now";
        }
        if (minutes < 60) {
            return minutes + "m ago";
        }
        long hours = TimeUnit.MILLISECONDS.toHours(diff);
        if (hours < 24) {
            return hours + "h ago";
        }
        long days = TimeUnit.MILLISECONDS.toDays(diff);
        if (days == 1) {
            return "Yesterday";
        }
        if (days < 7) {
            return days + "d ago";
        }
        return formatDate(timestampMillis);
    }
}
