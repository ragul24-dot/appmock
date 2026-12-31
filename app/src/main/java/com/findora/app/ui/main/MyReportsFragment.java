package com.findora.app.ui.main;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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
import com.findora.app.ui.home.ItemReportAdapter;
import com.findora.app.util.DateUtils;
import com.findora.app.util.SessionManager;
import com.findora.app.util.ValidationUtils;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * My Reports tab showing only reports owned by the currently signed-in user with owner-only delete.
 */
public class MyReportsFragment extends Fragment {

    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();

    private SessionManager sessionManager;
    private ReportRepository reportRepository;
    private ItemReportAdapter adapter;
    private RecyclerView recyclerView;
    private EmptyStateView emptyView;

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

        emptyView.setIcon(R.drawable.ic_bookmark);
        emptyView.setTitle(getString(R.string.my_reports_empty_title));
        emptyView.setMessage(getString(R.string.my_reports_empty_message));
        emptyView.setAction(getString(R.string.nav_explore), v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_explore);
            }
        });

        adapter = new ItemReportAdapter(this::showOwnerReportDialog);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        refreshData();
    }

    public void refreshData() {
        if (!isAdded() || dbExecutor.isShutdown()) {
            return;
        }
        String userId = sessionManager.getUserId();
        if (!ValidationUtils.isNotEmpty(userId)) {
            adapter.submitList(java.util.Collections.emptyList());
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
                adapter.submitList(mine);
                recyclerView.setVisibility(mine.isEmpty() ? View.GONE : View.VISIBLE);
                emptyView.setVisibility(mine.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }

    private void showOwnerReportDialog(@NonNull ItemReport report) {
        String message = report.getDescription()
                + "\n\nCategory: " + report.getCategoryName()
                + "\nLocation: " + report.getLocation()
                + "\nStatus: " + report.getStatus()
                + "\nReported: " + DateUtils.formatRelativeTime(report.getCreatedAt());

        new FindoraAlertDialog.Builder(requireActivity())
                .setTitle(report.getTitle())
                .setMessage(message)
                .setIcon(
                        report.isLost() ? R.drawable.ic_lost_item : R.drawable.ic_found_item,
                        report.isLost() ? R.color.findora_primary : R.color.findora_accent_blue_strong,
                        report.isLost() ? R.drawable.bg_icon_circle_purple : R.drawable.bg_icon_circle_blue
                )
                .setNegativeButton(getString(R.string.dialog_ok), null)
                .setPositiveButton(getString(R.string.btn_delete_report), () -> confirmDelete(report))
                .setDestructive(true)
                .show();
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
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).refreshAllTabs();
                    } else {
                        refreshData();
                    }
                } else {
                    FindoraAlertDialog.showWarning(
                            requireActivity(),
                            getString(R.string.dialog_delete_title),
                            result.getMessage()
                    );
                }
            });
        });
    }

    @Override
    public void onDestroy() {
        dbExecutor.shutdown();
        super.onDestroy();
    }
}
