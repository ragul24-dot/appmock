package com.findora.app.ui.main;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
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
import com.findora.app.data.db.DemoDataSeeder;
import com.findora.app.data.db.FindoraDao;
import com.findora.app.data.repository.ReportRepository;
import com.findora.app.model.Category;
import com.findora.app.model.ItemReport;
import com.findora.app.ui.common.EmptyStateView;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.home.ItemReportAdapter;
import com.findora.app.ui.notifications.NotificationsActivity;
import com.findora.app.ui.report.ReportFoundActivity;
import com.findora.app.ui.report.ReportItemActivity;
import com.findora.app.util.DateUtils;
import com.findora.app.util.SessionManager;
import com.findora.app.util.ValidationUtils;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Home dashboard tab showing greeting, search, categories, quick reports, stats, and recent items.
 */
public class HomeFragment extends Fragment {

    private static final String FILTER_ALL = "ALL";
    private static final String FILTER_TYPE_LOST = "TYPE_LOST";
    private static final String FILTER_TYPE_FOUND = "TYPE_FOUND";

    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    private final List<ItemReport> allReports = new ArrayList<>();

    private SessionManager sessionManager;
    private ReportRepository reportRepository;
    private FindoraDao dao;
    private ItemReportAdapter adapter;

    private TextView tvStatLost;
    private TextView tvStatFound;
    private TextView tvStatTotal;
    private TextView tvResultCount;
    private TextView tvNotifBadge;
    private TextInputEditText etSearch;
    private View emptyCard;
    private RecyclerView rvRecentItems;
    private ChipGroup chipGroupCategories;

    private String selectedFilter = FILTER_ALL;
    private String searchQuery = "";

    private final ActivityResultLauncher<Intent> reportLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).refreshAllTabs();
                }
            });

    private final ActivityResultLauncher<Intent> notificationsLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                refreshData();
            });

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        reportRepository = new ReportRepository(requireContext());
        dao = new FindoraDao(requireContext());

        tvStatLost = view.findViewById(R.id.tvStatLost);
        tvStatFound = view.findViewById(R.id.tvStatFound);
        tvStatTotal = view.findViewById(R.id.tvStatTotal);
        tvResultCount = view.findViewById(R.id.tvResultCount);
        tvNotifBadge = view.findViewById(R.id.tvNotifBadge);
        etSearch = view.findViewById(R.id.etSearch);
        emptyCard = view.findViewById(R.id.emptyCard);
        rvRecentItems = view.findViewById(R.id.rvRecentItems);
        chipGroupCategories = view.findViewById(R.id.chipGroupCategories);

        EmptyStateView emptyStateView = view.findViewById(R.id.emptyStateView);
        emptyStateView.setIcon(R.drawable.ic_search);
        emptyStateView.setTitle(getString(R.string.home_empty_title));
        emptyStateView.setMessage(getString(R.string.home_empty_message));
        emptyStateView.setAction(getString(R.string.home_clear_filters), v -> resetFilters());

        setupGreeting(view);
        setupRecyclerView();
        setupCategoryChips();
        setupSearch();
        setupActions(view);

        refreshData();
    }

    private void setupGreeting(@NonNull View view) {
        TextView greetingView = view.findViewById(R.id.tvWelcomeGreeting);
        String name = sessionManager.getUserName();
        if (ValidationUtils.isNotEmpty(name)) {
            greetingView.setText(getString(R.string.home_welcome_named, name.split("\\s+")[0]));
        } else {
            greetingView.setText(R.string.home_welcome_default);
        }
    }

    private void setupRecyclerView() {
        adapter = new ItemReportAdapter(this::showReportDetails);
        rvRecentItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRecentItems.setAdapter(adapter);
    }

    private void setupCategoryChips() {
        chipGroupCategories.removeAllViews();
        addFilterChip(getString(R.string.chip_all), FILTER_ALL, true);
        addFilterChip(getString(R.string.chip_lost), FILTER_TYPE_LOST, false);
        addFilterChip(getString(R.string.chip_found), FILTER_TYPE_FOUND, false);
        for (Category category : Category.getDefaultCategories()) {
            addFilterChip(category.getName(), category.getCategoryId(), false);
        }

        chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedFilter = FILTER_ALL;
            } else {
                Chip chip = group.findViewById(checkedIds.get(0));
                if (chip != null && chip.getTag() instanceof String) {
                    selectedFilter = (String) chip.getTag();
                }
            }
            applyFilters();
        });
    }

    private void addFilterChip(String label, String tag, boolean checked) {
        Chip chip = new Chip(requireContext());
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setTag(tag);
        chip.setCheckable(true);
        chip.setChecked(checked);
        chip.setClickable(true);
        chip.setChipCornerRadius(getResources().getDimension(R.dimen.radius_pill));
        chipGroupCategories.addView(chip);
    }

    private void setupSearch() {
        if (etSearch == null) {
            return;
        }
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s == null ? "" : s.toString().trim();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                applyFilters();
                return true;
            }
            return false;
        });
    }

    private void setupActions(@NonNull View view) {
        view.findViewById(R.id.btnReportLost).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ReportItemActivity.class);
            intent.putExtra(ReportItemActivity.EXTRA_REPORT_TYPE, ItemReport.TYPE_LOST);
            reportLauncher.launch(intent);
        });

        view.findViewById(R.id.btnReportFound).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ReportFoundActivity.class);
            intent.putExtra(ReportItemActivity.EXTRA_REPORT_TYPE, ItemReport.TYPE_FOUND);
            reportLauncher.launch(intent);
        });

        view.findViewById(R.id.btnNotifications).setOnClickListener(v ->
                notificationsLauncher.launch(new Intent(requireContext(), NotificationsActivity.class)));
    }

    public void refreshData() {
        if (!isAdded() || dbExecutor.isShutdown()) {
            return;
        }
        dbExecutor.execute(() -> {
            DemoDataSeeder.seedIfNeeded(requireContext().getApplicationContext());
            List<ItemReport> fetched = reportRepository.getAllReports();
            int lostCount = reportRepository.getLostReports().size();
            int foundCount = reportRepository.getFoundReports().size();
            String userId = sessionManager.getUserId();
            int unreadCount = ValidationUtils.isNotEmpty(userId)
                    ? dao.getUnreadNotificationCount(userId)
                    : 0;

            if (getActivity() == null) {
                return;
            }
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) {
                    return;
                }
                allReports.clear();
                allReports.addAll(fetched);
                setupGreeting(getView());
                tvStatLost.setText(String.valueOf(lostCount));
                tvStatFound.setText(String.valueOf(foundCount));
                tvStatTotal.setText(String.valueOf(fetched.size()));

                if (unreadCount > 0) {
                    tvNotifBadge.setText(String.valueOf(Math.min(unreadCount, 99)));
                    tvNotifBadge.setVisibility(View.VISIBLE);
                } else {
                    tvNotifBadge.setText("0");
                    tvNotifBadge.setVisibility(View.GONE);
                }
                applyFilters();
            });
        });
    }

    private void applyFilters() {
        String lowerQuery = searchQuery.toLowerCase(Locale.getDefault());
        List<ItemReport> filtered = new ArrayList<>();
        for (ItemReport report : allReports) {
            if (!matchesSelectedFilter(report)) {
                continue;
            }
            if (!lowerQuery.isEmpty() && !matchesQuery(report, lowerQuery)) {
                continue;
            }
            filtered.add(report);
        }
        adapter.submitList(filtered);
        tvResultCount.setText(filtered.size() == 1 ? "1 item" : filtered.size() + " items");
        rvRecentItems.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
        emptyCard.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private boolean matchesSelectedFilter(@NonNull ItemReport report) {
        if (FILTER_ALL.equals(selectedFilter)) return true;
        if (FILTER_TYPE_LOST.equals(selectedFilter)) return report.isLost();
        if (FILTER_TYPE_FOUND.equals(selectedFilter)) return !report.isLost();
        return selectedFilter.equalsIgnoreCase(report.getCategoryId());
    }

    private boolean matchesQuery(@NonNull ItemReport report, @NonNull String lowerQuery) {
        return contains(report.getTitle(), lowerQuery)
                || contains(report.getDescription(), lowerQuery)
                || contains(report.getLocation(), lowerQuery)
                || contains(report.getCategoryName(), lowerQuery);
    }

    private boolean contains(String value, String lowerQuery) {
        return value != null && value.toLowerCase(Locale.getDefault()).contains(lowerQuery);
    }

    private void resetFilters() {
        searchQuery = "";
        if (etSearch != null) etSearch.setText("");
        selectedFilter = FILTER_ALL;
        if (chipGroupCategories.getChildCount() > 0 && chipGroupCategories.getChildAt(0) instanceof Chip) {
            ((Chip) chipGroupCategories.getChildAt(0)).setChecked(true);
        }
        applyFilters();
    }

    private void showReportDetails(@NonNull ItemReport report) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showReportDetailsDialog(report);
        }
    }

    @Override
    public void onDestroy() {
        dbExecutor.shutdown();
        super.onDestroy();
    }
}
