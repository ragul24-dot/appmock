package com.findora.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.findora.app.data.repository.OperationResult;
import com.findora.app.data.repository.ReportRepository;
import com.findora.app.model.ItemReport;

import org.junit.Test;

public class ReportRepositoryTest {

    @Test
    public void canModifyReport_allowsOnlyOwner() {
        ItemReport report = new ItemReport();
        report.setReportId("lost_001");
        report.setUserId("user_demo_alex");

        assertTrue(ReportRepository.canModifyReport(report, "user_demo_alex"));
        assertFalse(ReportRepository.canModifyReport(report, "user_demo_priya"));
        assertFalse(ReportRepository.canModifyReport(report, ""));
        assertFalse(ReportRepository.canModifyReport(report, null));
        assertFalse(ReportRepository.canModifyReport(null, "user_demo_alex"));
    }

    @Test
    public void validateReport_enforcesRequiredFields() {
        ItemReport report = new ItemReport();
        assertNotNull(ReportRepository.validateReport(report));

        report.setTitle("Black Wallet");
        assertNotNull(ReportRepository.validateReport(report));

        report.setLocation("Central Library");
        report.setType(ItemReport.TYPE_LOST);
        assertNull(ReportRepository.validateReport(report));

        report.setType("INVALID");
        assertNotNull(ReportRepository.validateReport(report));
    }

    @Test
    public void operationResult_tracksUnauthorizedState() {
        OperationResult<Void> denied = OperationResult.unauthorized(ReportRepository.ERR_EDIT_UNAUTHORIZED);
        assertFalse(denied.isSuccess());
        assertTrue(denied.isUnauthorized());
        assertEquals(ReportRepository.ERR_EDIT_UNAUTHORIZED, denied.getMessage());

        OperationResult<String> ok = OperationResult.ok("saved", "Done");
        assertTrue(ok.isSuccess());
        assertFalse(ok.isUnauthorized());
        assertEquals("saved", ok.getData());
    }
}
