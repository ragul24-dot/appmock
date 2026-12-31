package com.findora.app.ui.report;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.findora.app.model.ItemReport;

/**
 * Dedicated entry activity for reporting a found item.
 * Reuses the unified ReportItemActivity form configured for FOUND items.
 */
public class ReportFoundActivity extends ReportItemActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        Intent intent = getIntent();
        if (intent != null) {
            intent.putExtra(EXTRA_REPORT_TYPE, ItemReport.TYPE_FOUND);
        }
        super.onCreate(savedInstanceState);
    }
}
