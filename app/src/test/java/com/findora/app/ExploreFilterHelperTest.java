package com.findora.app;

import static org.junit.Assert.assertEquals;

import com.findora.app.model.ItemReport;
import com.findora.app.ui.main.ExploreFilterHelper;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class ExploreFilterHelperTest {

    private List<ItemReport> sampleReports() {
        ItemReport a = new ItemReport("r1", "u1", "Alex", "", "Wallet", "Black leather",
                ItemReport.TYPE_LOST, ItemReport.STATUS_OPEN, "cat_documents", "ID & Documents",
                "Central Library", 0, 0, "", 1000, 1000, 1000, "");
        ItemReport b = new ItemReport("r2", "u2", "Priya", "", "Earbuds", "White case",
                ItemReport.TYPE_FOUND, ItemReport.STATUS_OPEN, "cat_electronics", "Electronics",
                "Coffee Lounge", 0, 0, "", 3000, 3000, 3000, "");
        ItemReport c = new ItemReport("r3", "u3", "Jordan", "", "Keys", "Purple lanyard",
                ItemReport.TYPE_LOST, ItemReport.STATUS_OPEN, "cat_keys", "Keys",
                "Central Library", 0, 0, "", 2000, 2000, 2000, "");
        return Arrays.asList(a, b, c);
    }

    @Test
    public void filterAndSort_sortsByLatestAndFiltersByCategoryAndLocation() {
        List<ItemReport> source = sampleReports();

        List<ItemReport> latest = ExploreFilterHelper.filterAndSort(
                source, "", ExploreFilterHelper.TYPE_ALL, ExploreFilterHelper.CATEGORY_ALL,
                ExploreFilterHelper.LOCATION_ALL, ExploreFilterHelper.SORT_LATEST);
        assertEquals("r2", latest.get(0).getReportId());
        assertEquals("r3", latest.get(1).getReportId());
        assertEquals("r1", latest.get(2).getReportId());

        List<ItemReport> libraryLost = ExploreFilterHelper.filterAndSort(
                source, "", ItemReport.TYPE_LOST, ExploreFilterHelper.CATEGORY_ALL,
                "Central Library", ExploreFilterHelper.SORT_LATEST);
        assertEquals(2, libraryLost.size());
        assertEquals("r3", libraryLost.get(0).getReportId());

        List<ItemReport> electronics = ExploreFilterHelper.filterAndSort(
                source, "", ExploreFilterHelper.TYPE_ALL, "cat_electronics",
                ExploreFilterHelper.LOCATION_ALL, ExploreFilterHelper.SORT_LATEST);
        assertEquals(1, electronics.size());
        assertEquals("r2", electronics.get(0).getReportId());
    }

    @Test
    public void extractLocations_returnsUniqueOptionsWithAllPrefix() {
        List<String> locations = ExploreFilterHelper.extractLocations(sampleReports());
        assertEquals(3, locations.size());
        assertEquals(ExploreFilterHelper.LOCATION_ALL, locations.get(0));
    }
}
