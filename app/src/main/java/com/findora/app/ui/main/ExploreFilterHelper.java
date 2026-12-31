package com.findora.app.ui.main;

import androidx.annotation.NonNull;

import com.findora.app.model.ItemReport;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Pure Java helper applying search, type, category, location filters, and sorting to Explore reports.
 */
public final class ExploreFilterHelper {

    public static final String TYPE_ALL = "ALL";
    public static final String CATEGORY_ALL = "ALL";
    public static final String LOCATION_ALL = "All Locations";

    public static final int SORT_LATEST = 0;
    public static final int SORT_OLDEST = 1;
    public static final int SORT_TITLE_AZ = 2;

    private ExploreFilterHelper() {
    }

    @NonNull
    public static List<ItemReport> filterAndSort(
            @NonNull List<ItemReport> source,
            @NonNull String query,
            @NonNull String typeFilter,
            @NonNull String categoryFilter,
            @NonNull String locationFilter,
            int sortMode
    ) {
        String lowerQuery = query.trim().toLowerCase(Locale.getDefault());
        String lowerLocation = locationFilter.trim().toLowerCase(Locale.getDefault());
        boolean filterByLocation = !lowerLocation.isEmpty()
                && !LOCATION_ALL.equalsIgnoreCase(locationFilter.trim());

        List<ItemReport> result = new ArrayList<>();
        for (ItemReport report : source) {
            if (ItemReport.TYPE_LOST.equalsIgnoreCase(typeFilter) && !report.isLost()) {
                continue;
            }
            if (ItemReport.TYPE_FOUND.equalsIgnoreCase(typeFilter) && report.isLost()) {
                continue;
            }
            if (!CATEGORY_ALL.equalsIgnoreCase(categoryFilter)
                    && !categoryFilter.equalsIgnoreCase(report.getCategoryId())) {
                continue;
            }
            if (filterByLocation && !contains(report.getLocation(), lowerLocation)) {
                continue;
            }
            if (!lowerQuery.isEmpty()
                    && !contains(report.getTitle(), lowerQuery)
                    && !contains(report.getDescription(), lowerQuery)
                    && !contains(report.getLocation(), lowerQuery)
                    && !contains(report.getCategoryName(), lowerQuery)
                    && !contains(report.getReporterName(), lowerQuery)) {
                continue;
            }
            result.add(report);
        }

        Comparator<ItemReport> comparator;
        if (sortMode == SORT_OLDEST) {
            comparator = Comparator.comparingLong(ItemReport::getCreatedAt);
        } else if (sortMode == SORT_TITLE_AZ) {
            comparator = (a, b) -> safe(a.getTitle()).compareToIgnoreCase(safe(b.getTitle()));
        } else {
            comparator = (a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt());
        }
        result.sort(comparator);
        return result;
    }

    @NonNull
    public static List<String> extractLocations(@NonNull List<ItemReport> reports) {
        Set<String> unique = new LinkedHashSet<>();
        unique.add(LOCATION_ALL);
        for (ItemReport report : reports) {
            String location = safe(report.getLocation()).trim();
            if (!location.isEmpty()) {
                unique.add(location);
            }
        }
        return new ArrayList<>(unique);
    }

    private static boolean contains(String value, String lowerNeedle) {
        return value != null && value.toLowerCase(Locale.getDefault()).contains(lowerNeedle);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
