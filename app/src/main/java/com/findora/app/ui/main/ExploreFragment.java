package com.findora.app.ui.main;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.findora.app.data.repository.ReportRepository;
import com.findora.app.model.ItemReport;
import com.findora.app.ui.common.EmptyStateView;
import com.findora.app.ui.home.ItemReportAdapter;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Explore tab allowing users to browse and filter all lost and found reports.
 */
public class ExploreFragment extends Fragment {

    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    private final List<ItemReport> allReports = new ArrayList<>();

    private ReportRepository reportRepository;
    private ItemReportAdapter adapter;
    private RecyclerView recyclerView;
    private EmptyStateView emptyView;
    private TextInputEditText etSearch;
    private ChipGroup chipGroup;

    private String query = "";
    private int selectedChipId = R.id.chipExploreAll;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_explore, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        reportRepository = new ReportRepository(requireContext());

        recyclerView = view.findViewById(R.id.rvExploreItems);
        emptyView = view.findViewById(R.id.emptyExploreView);
        etSearch = view.findViewById(R.id.etExploreSearch);
        chipGroup = view.findViewById(R.id.chipGroupExploreType);

        emptyView.setIcon(R.drawable.ic_explore);
        emptyView.setTitle(getString(R.string.home_empty_title));
        emptyView.setMessage(getString(R.string.home_empty_message));
        emptyView.setAction(getString(R.string.home_clear_filters), v -> {
            query = "";
            if (etSearch != null) etSearch.setText("");
            chipGroup.check(R.id.chipExploreAll);
            applyFilter();
        });

        adapter = new ItemReportAdapter(report -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).showReportDetailsDialog(report);
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            selectedChipId = checkedIds.isEmpty() ? R.id.chipExploreAll : checkedIds.get(0);
            applyFilter();
        });

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    query = s == null ? "" : s.toString().trim();
                    applyFilter();
                }

                @Override
                public void afterTextChanged(Editable s) {
                }
            });
        }

        refreshData();
    }

    public void refreshData() {
        if (!isAdded() || dbExecutor.isShutdown()) {
            return;
        }
        dbExecutor.execute(() -> {
            List<ItemReport> fetched = reportRepository.getAllReports();
            if (getActivity() == null) {
                return;
            }
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) {
                    return;
                }
                allReports.clear();
                allReports.addAll(fetched);
                applyFilter();
            });
        });
    }

    private void applyFilter() {
        String lower = query.toLowerCase(Locale.getDefault());
        List<ItemReport> filtered = new ArrayList<>();
        for (ItemReport report : allReports) {
            if (selectedChipId == R.id.chipExploreLost && !report.isLost()) continue;
            if (selectedChipId == R.id.chipExploreFound && report.isLost()) continue;
            if (!lower.isEmpty()) {
                boolean match = contains(report.getTitle(), lower)
                        || contains(report.getDescription(), lower)
                        || contains(report.getLocation(), lower)
                        || contains(report.getCategoryName(), lower);
                if (!match) continue;
            }
            filtered.add(report);
        }
        adapter.submitList(filtered);
        recyclerView.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
        emptyView.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private boolean contains(String value, String lower) {
        return value != null && value.toLowerCase(Locale.getDefault()).contains(lower);
    }

    @Override
    public void onDestroy() {
        dbExecutor.shutdown();
        super.onDestroy();
    }
}
