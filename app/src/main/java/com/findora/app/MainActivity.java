package com.findora.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.findora.app.data.db.DemoDataSeeder;
import com.findora.app.data.db.FindoraDao;
import com.findora.app.data.firebase.FirebaseAuthManager;
import com.findora.app.data.repository.ReportRepository;
import com.findora.app.model.Category;
import com.findora.app.model.ItemReport;
import com.findora.app.ui.auth.LoginActivity;
import com.findora.app.ui.common.EmptyStateView;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.home.ItemReportAdapter;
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
 * Findora Home Dashboard displaying greeting, search, categories, quick reports, and recent listings.
 */
public class MainActivity extends AppCompatActivity {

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
    private EmptyStateView emptyStateView;
    private RecyclerView rvRecentItems;
    private ChipGroup chipGroupCategories;

    private String selectedFilter = FILTER_ALL;
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(getApplicationContext());
        reportRepository = new ReportRepository(getApplicationContext());
        dao = new FindoraDao(getApplicationContext());

        bindViews();
        setupGreeting();
        setupRecyclerView();
        setupCategoryChips();
        setupSearch();
        setupActions();

        loadDashboardData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void bindViews() {
        tvStatLost = findViewById(R.id.tvStatLost);
        tvStatFound = findViewById(R.id.tvStatFound);
        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvResultCount = findViewById(R.id.tvResultCount);
        tvNotifBadge = findViewById(R.id.tvNotifBadge);
        etSearch = findViewById(R.id.etSearch);
        emptyCard = findViewById(R.id.emptyCard);
        emptyStateView = findViewById(R.id.emptyStateView);
        rvRecentItems = findViewById(R.id.rvRecentItems);
        chipGroupCategories = findViewById(R.id.chipGroupCategories);

        emptyStateView.setIcon(R.drawable.ic_search);
        emptyStateView.setTitle(getString(R.string.home_empty_title));
        emptyStateView.setMessage(getString(R.string.home_empty_message));
        emptyStateView.setAction(getString(R.string.home_clear_filters), v -> resetFilters());
    }

    private void setupGreeting() {
        TextView greetingView = findViewById(R.id.tvWelcomeGreeting);
        String name = sessionManager.getUserName();
        if (ValidationUtils.isNotEmpty(name)) {
            String firstName = name.split("\\s+")[0];
            greetingView.setText(getString(R.string.home_welcome_named, firstName));
        } else {
            greetingView.setText(R.string.home_welcome_default);
        }
    }

    private void setupRecyclerView() {
        adapter = new ItemReportAdapter(this::showReportDetails);
        rvRecentItems.setLayoutManager(new LinearLayoutManager(this));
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
        Chip chip = new Chip(this);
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

    private void setupActions() {
        findViewById(R.id.btnReportLost).setOnClickListener(v ->
                FindoraAlertDialog.showInfo(
                        this,
                        getString(R.string.btn_report_lost),
                        getString(R.string.home_report_soon)
                ));

        findViewById(R.id.btnReportFound).setOnClickListener(v ->
                FindoraAlertDialog.showInfo(
                        this,
                        getString(R.string.btn_report_found),
                        getString(R.string.home_report_soon)
                ));

        findViewById(R.id.btnNotifications).setOnClickListener(v ->
                FindoraAlertDialog.showInfo(
                        this,
                        getString(R.string.cd_notifications),
                        "Unread alerts: " + tvNotifBadge.getText()
                ));

        findViewById(R.id.btnProfile).setOnClickListener(v -> confirmSignOut());
    }

    private void loadDashboardData() {
        dbExecutor.execute(() -> {
            DemoDataSeeder.seedIfNeeded(getApplicationContext());
            List<ItemReport> fetched = reportRepository.getAllReports();
            int lostCount = reportRepository.getLostReports().size();
            int foundCount = reportRepository.getFoundReports().size();
            String userId = sessionManager.getUserId();
            int unreadCount = ValidationUtils.isNotEmpty(userId)
                    ? dao.getUnreadNotificationCount(userId)
                    : 0;

            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                allReports.clear();
                allReports.addAll(fetched);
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

        if (filtered.isEmpty()) {
            rvRecentItems.setVisibility(View.GONE);
            emptyCard.setVisibility(View.VISIBLE);
        } else {
            rvRecentItems.setVisibility(View.VISIBLE);
            emptyCard.setVisibility(View.GONE);
        }
    }

    private boolean matchesSelectedFilter(@NonNull ItemReport report) {
        if (FILTER_ALL.equals(selectedFilter)) {
            return true;
        }
        if (FILTER_TYPE_LOST.equals(selectedFilter)) {
            return report.isLost();
        }
        if (FILTER_TYPE_FOUND.equals(selectedFilter)) {
            return !report.isLost();
        }
        return selectedFilter.equalsIgnoreCase(report.getCategoryId());
    }

    private boolean matchesQuery(@NonNull ItemReport report, @NonNull String lowerQuery) {
        return containsIgnoreCase(report.getTitle(), lowerQuery)
                || containsIgnoreCase(report.getDescription(), lowerQuery)
                || containsIgnoreCase(report.getLocation(), lowerQuery)
                || containsIgnoreCase(report.getCategoryName(), lowerQuery);
    }

    private boolean containsIgnoreCase(String value, String lowerQuery) {
        return value != null && value.toLowerCase(Locale.getDefault()).contains(lowerQuery);
    }

    private void resetFilters() {
        searchQuery = "";
        if (etSearch != null) {
            etSearch.setText("");
        }
        selectedFilter = FILTER_ALL;
        if (chipGroupCategories.getChildCount() > 0) {
            View first = chipGroupCategories.getChildAt(0);
            if (first instanceof Chip) {
                ((Chip) first).setChecked(true);
            }
        }
        applyFilters();
    }

    private void showReportDetails(@NonNull ItemReport report) {
        StringBuilder details = new StringBuilder();
        details.append(report.getDescription()).append("\n\n")
                .append("Category: ").append(report.getCategoryName()).append('\n')
                .append("Location: ").append(report.getLocation()).append('\n')
                .append("Status: ").append(report.getStatus()).append('\n')
                .append("Reported: ").append(DateUtils.formatRelativeTime(report.getCreatedAt())).append('\n')
                .append("By: ").append(report.getReporterName());
        if (ValidationUtils.isNotEmpty(report.getReporterContact())) {
            details.append(" (").append(report.getReporterContact()).append(')');
        }
        if (ValidationUtils.isNotEmpty(report.getRewardNote())) {
            details.append("\nReward: ").append(report.getRewardNote());
        }

        new FindoraAlertDialog.Builder(this)
                .setTitle(report.getTitle())
                .setMessage(details.toString())
                .setIcon(
                        report.isLost() ? R.drawable.ic_lost_item : R.drawable.ic_found_item,
                        report.isLost() ? R.color.findora_primary : R.color.findora_accent_blue_strong,
                        report.isLost() ? R.drawable.bg_icon_circle_purple : R.drawable.bg_icon_circle_blue
                )
                .setPositiveButton(getString(R.string.dialog_ok), null)
                .show();
    }

    private void confirmSignOut() {
        String account = ValidationUtils.isNotEmpty(sessionManager.getUserEmail())
                ? sessionManager.getUserEmail()
                : "your account";
        new FindoraAlertDialog.Builder(this)
                .setTitle(getString(R.string.home_logout_title))
                .setMessage(getString(R.string.home_logout_message, account))
                .setIcon(R.drawable.ic_logout, R.color.findora_danger, R.drawable.bg_icon_circle_purple)
                .setDestructive(true)
                .setNegativeButton(getString(R.string.dialog_cancel), null)
                .setPositiveButton(getString(R.string.btn_sign_out), () -> {
                    new FirebaseAuthManager(getApplicationContext()).signOut();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .show();
    }

    @Override
    protected void onDestroy() {
        dbExecutor.shutdown();
        super.onDestroy();
    }
}
