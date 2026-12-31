package com.findora.app.ui.main;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.findora.app.MainActivity;
import com.findora.app.R;
import com.findora.app.data.repository.OperationResult;
import com.findora.app.data.repository.ReportRepository;
import com.findora.app.model.ItemReport;
import com.findora.app.ui.common.EmptyStateView;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.report.ReportItemActivity;
import com.findora.app.util.SessionManager;
import com.findora.app.util.ValidationUtils;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * My Reports tab displaying the signed-in user's lost and found reports
 * with inline Edit, Mark Resolved/Reopen, and Delete actions.
 */
public class MyReportsFragment extends Fragment {

    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    private final List<ItemReport> myReports = new ArrayList<>();

    private SessionManager sessionManager;
    private ReportRepository reportRepository;
    private MyReportAdapter adapter;
    private RecyclerView recyclerView;
    private EmptyStateView emptyView;
    private ChipGroup chipGroup;
    private TextView tvStatLost;
    private TextView tvStatFound;
    private TextView tvStatResolved;
    private int selectedChipId = R.id.chipMyAll;

    private final ActivityResultLauncher<Intent> editLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).refreshAllTabs();
                }
            });

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_my_reports, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        reportRepository = new ReportRepository(requireContext());

        recyclerView = view.findViewById(R.id.rvMyReports);
        emptyView = view.findViewById(R.id.emptyMyReportsView);
        chipGroup = view.findViewById(R.id.chipGroupMyReports);
        tvStatLost = view.findViewById(R.id.tvMyStatLost);
        tvStatFound = view.findViewById(R.id.tvMyStatFound);
        tvStatResolved = view.findViewById(R.id.tvMyStatResolved);

        emptyView.setIcon(R.drawable.ic_bookmark);
        emptyView.setTitle(getString(R.string.my_reports_empty_title));
        emptyView.setMessage(getString(R.string.my_reports_empty_message));
        emptyView.setAction(getString(R.string.btn_report_lost), v -> {
            Intent intent = new Intent(requireContext(), ReportItemActivity.class);
            intent.putExtra(ReportItemActivity.EXTRA_REPORT_TYPE, ItemReport.TYPE_LOST);
            editLauncher.launch(intent);
        });

        adapter = new MyReportAdapter(new MyReportAdapter.ReportActionListener() {
            @Override
            public void onOpenDetails(@NonNull ItemReport report) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).showReportDetailsDialog(report);
                }
            }

            @Override
            public void onEdit(@NonNull ItemReport report) {
                openEditScreen(report);
            }

            @Override
            public void onToggleResolved(@NonNull ItemReport report) {
                toggleResolved(report);
            }

            @Override
            public void onDelete(@NonNull ItemReport report) {
                confirmDelete(report);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            selectedChipId = checkedIds.isEmpty() ? R.id.chipMyAll : checkedIds.get(0);
            applyFilter();
        });

        refreshData();
    }

    public void refreshData() {
        if (!isAdded() || dbExecutor.isShutdown()) {
            return;
        }
        String userId = sessionManager.getUserId();
        if (!ValidationUtils.isNotEmpty(userId)) {
            myReports.clear();
            updateStats();
            adapter.submitList(Collections.emptyList());
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            return;
        }

        dbExecutor.execute(() -> {
            List<ItemReport> mine = reportRepository.getReportsByUser(userId);
            if (getActivity() == null) {
                return;
            }
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) {
                    return;
                }
                myReports.clear();
                myReports.addAll(mine);
                updateStats();
                applyFilter();
            });
        });
    }

    private void updateStats() {
        int lost = 0;
        int found = 0;
        int resolved = 0;
        for (ItemReport report : myReports) {
            if (report.isLost()) lost++;
            else found++;
            if (report.isResolved()) resolved++;
        }
        tvStatLost.setText(String.valueOf(lost));
        tvStatFound.setText(String.valueOf(found));
        tvStatResolved.setText(String.valueOf(resolved));
    }

    private void applyFilter() {
        List<ItemReport> filtered = new ArrayList<>();
        for (ItemReport report : myReports) {
            if (selectedChipId == R.id.chipMyLost && !report.isLost()) continue;
            if (selectedChipId == R.id.chipMyFound && report.isLost()) continue;
            if (selectedChipId == R.id.chipMyResolved && !report.isResolved()) continue;
            filtered.add(report);
        }
        adapter.submitList(filtered);
        recyclerView.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
        emptyView.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openEditScreen(@NonNull ItemReport report) {
        Intent intent = new Intent(requireContext(), ReportItemActivity.class);
        intent.putExtra(ReportItemActivity.EXTRA_REPORT_TYPE, report.getType());
        intent.putExtra(ReportItemActivity.EXTRA_EDIT_REPORT_ID, report.getReportId());
        editLauncher.launch(intent);
    }

    private void toggleResolved(@NonNull ItemReport report) {
        String newStatus = report.isResolved() ? ItemReport.STATUS_OPEN : ItemReport.STATUS_RESOLVED;
        String currentUserId = sessionManager.getUserId();
        dbExecutor.execute(() -> {
            OperationResult<Void> result = reportRepository.updateReportStatus(
                    report.getType(), report.getReportId(), newStatus, currentUserId);
            if (getActivity() == null) {
                return;
            }
            requireActivity().runOnUiThread(() -> {
                if (!isAdded()) {
                    return;
                }
                if (result.isSuccess()) {
                    notifyAllTabs();
                } else {
                    FindoraAlertDialog.showWarning(
                            requireActivity(), getString(R.string.my_reports_title), result.getMessage());
                }
            });
        });
    }

    private void confirmDelete(@NonNull ItemReport report) {
        new FindoraAlertDialog.Builder(requireActivity())
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage(getString(R.string.dialog_delete_message, report.getTitle()))
                .setIcon(R.drawable.ic_delete, R.color.findora_danger, R.drawable.bg_icon_circle_purple)
                .setDestructive(true)
                .setNegativeButton(getString(R.string.dialog_cancel), null)
                .setPositiveButton(getString(R.string.btn_delete_report), () -> performDelete(report))
                .show();
    }

    private void performDelete(@NonNull ItemReport report) {
        String currentUserId = sessionManager.getUserId();
        dbExecutor.execute(() -> {
            OperationResult<Void> result = reportRepository.deleteReport(
                    report.getType(), report.getReportId(), currentUserId);
            if (getActivity() == null) {
                return;
            }
            requireActivity().runOnUiThread(() -> {
                if (!isAdded()) {
                    return;
                }
                if (result.isSuccess()) {
                    notifyAllTabs();
                } else {
                    FindoraAlertDialog.showWarning(
                            requireActivity(), getString(R.string.dialog_delete_title), result.getMessage());
                }
            });
        });
    }

    private void notifyAllTabs() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).refreshAllTabs();
        } else {
            refreshData();
        }
    }

    @Override
    public void onDestroy() {
        dbExecutor.shutdown();
        super.onDestroy();
    }
}
