package com.findora.app.ui.main;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.findora.app.MainActivity;
import com.findora.app.R;
import com.findora.app.data.repository.ReportRepository;
import com.findora.app.model.Category;
import com.findora.app.model.ItemReport;
import com.findora.app.ui.common.EmptyStateView;
import com.findora.app.ui.home.ItemReportAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Explore tab displaying all lost and found reports with search, type, category, location filters, and sorting.
 */
public class ExploreFragment extends Fragment {

    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    private final List<ItemReport> allReports = new ArrayList<>();
    private final List<String> locationOptions = new ArrayList<>();

    private ReportRepository reportRepository;
    private ItemReportAdapter adapter;
    private RecyclerView recyclerView;
    private EmptyStateView emptyView;
    private TextInputEditText etSearch;
    private ChipGroup chipGroupType;
    private ChipGroup chipGroupCategory;
    private AutoCompleteTextView actvLocation;
    private ArrayAdapter<String> locationAdapter;
    private MaterialButton btnSortMode;
    private TextView tvExploreCount;

    private String query = "";
    private String selectedType = ExploreFilterHelper.TYPE_ALL;
    private String selectedCategory = ExploreFilterHelper.CATEGORY_ALL;
    private String selectedLocation = ExploreFilterHelper.LOCATION_ALL;
    private int sortMode = ExploreFilterHelper.SORT_LATEST;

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
        chipGroupType = view.findViewById(R.id.chipGroupExploreType);
        chipGroupCategory = view.findViewById(R.id.chipGroupExploreCategory);
        actvLocation = view.findViewById(R.id.actvLocationFilter);
        btnSortMode = view.findViewById(R.id.btnSortMode);
        tvExploreCount = view.findViewById(R.id.tvExploreCount);

        emptyView.setIcon(R.drawable.ic_explore);
        emptyView.setTitle(getString(R.string.home_empty_title));
        emptyView.setMessage(getString(R.string.home_empty_message));
        emptyView.setAction(getString(R.string.home_clear_filters), v -> resetAllFilters());

        view.findViewById(R.id.btnExploreReset).setOnClickListener(v -> resetAllFilters());

        adapter = new ItemReportAdapter(report -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).showReportDetailsDialog(report);
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        setupTypeChips();
        setupCategoryChips();
        setupLocationDropdown();
        setupSortToggle();
        setupSearch();

        refreshData();
    }

    private void setupTypeChips() {
        chipGroupType.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checked = checkedIds.isEmpty() ? R.id.chipExploreAll : checkedIds.get(0);
            if (checked == R.id.chipExploreLost) {
                selectedType = ItemReport.TYPE_LOST;
            } else if (checked == R.id.chipExploreFound) {
                selectedType = ItemReport.TYPE_FOUND;
            } else {
                selectedType = ExploreFilterHelper.TYPE_ALL;
            }
            applyFilter();
        });
    }

    private void setupCategoryChips() {
        chipGroupCategory.removeAllViews();
        addCategoryChip(getString(R.string.filter_all_categories), ExploreFilterHelper.CATEGORY_ALL, true);
        for (Category category : Category.getDefaultCategories()) {
            addCategoryChip(category.getName(), category.getCategoryId(), false);
        }
        chipGroupCategory.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedCategory = ExploreFilterHelper.CATEGORY_ALL;
            } else {
                Chip chip = group.findViewById(checkedIds.get(0));
                selectedCategory = chip != null && chip.getTag() instanceof String
                        ? (String) chip.getTag()
                        : ExploreFilterHelper.CATEGORY_ALL;
            }
            applyFilter();
        });
    }

    private void addCategoryChip(String label, String categoryId, boolean checked) {
        Chip chip = new Chip(requireContext());
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setTag(categoryId);
        chip.setCheckable(true);
        chip.setChecked(checked);
        chip.setClickable(true);
        chip.setChipCornerRadius(getResources().getDimension(R.dimen.radius_pill));
        chipGroupCategory.addView(chip);
    }

    private void setupLocationDropdown() {
        locationOptions.clear();
        locationOptions.add(ExploreFilterHelper.LOCATION_ALL);
        locationAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                locationOptions
        );
        actvLocation.setAdapter(locationAdapter);
        actvLocation.setText(ExploreFilterHelper.LOCATION_ALL, false);
        actvLocation.setOnItemClickListener((parent, view, position, id) -> {
            selectedLocation = locationOptions.get(position);
            applyFilter();
        });
    }

    private void setupSortToggle() {
        btnSortMode.setOnClickListener(v -> {
            sortMode = (sortMode + 1) % 3;
            updateSortLabel();
            applyFilter();
        });
        updateSortLabel();
    }

    private void updateSortLabel() {
        if (sortMode == ExploreFilterHelper.SORT_OLDEST) {
            btnSortMode.setText(R.string.sort_oldest);
        } else if (sortMode == ExploreFilterHelper.SORT_TITLE_AZ) {
            btnSortMode.setText(R.string.sort_title_az);
        } else {
            btnSortMode.setText(R.string.sort_latest);
        }
    }

    private String currentSortLabel() {
        if (sortMode == ExploreFilterHelper.SORT_OLDEST) return getString(R.string.sort_oldest);
        if (sortMode == ExploreFilterHelper.SORT_TITLE_AZ) return getString(R.string.sort_title_az);
        return getString(R.string.sort_latest);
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
                query = s == null ? "" : s.toString().trim();
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    public void refreshData() {
        if (!isAdded() || dbExecutor.isShutdown()) {
            return;
        }
        dbExecutor.execute(() -> {
            List<ItemReport> fetched = reportRepository.getAllReports();
            List<String> locations = ExploreFilterHelper.extractLocations(fetched);
            if (getActivity() == null) {
                return;
            }
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) {
                    return;
                }
                allReports.clear();
                allReports.addAll(fetched);
                locationOptions.clear();
                locationOptions.addAll(locations);
                locationAdapter.notifyDataSetChanged();
                applyFilter();
            });
        });
    }

    private void applyFilter() {
        List<ItemReport> filtered = ExploreFilterHelper.filterAndSort(
                allReports, query, selectedType, selectedCategory, selectedLocation, sortMode);
        adapter.submitList(filtered);

        String countText = (filtered.size() == 1 ? "1 report" : filtered.size() + " reports")
                + " • " + currentSortLabel();
        tvExploreCount.setText(countText);

        recyclerView.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
        emptyView.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void resetAllFilters() {
        query = "";
        if (etSearch != null) etSearch.setText("");
        selectedType = ExploreFilterHelper.TYPE_ALL;
        chipGroupType.check(R.id.chipExploreAll);
        selectedCategory = ExploreFilterHelper.CATEGORY_ALL;
        if (chipGroupCategory.getChildCount() > 0 && chipGroupCategory.getChildAt(0) instanceof Chip) {
            ((Chip) chipGroupCategory.getChildAt(0)).setChecked(true);
        }
        selectedLocation = ExploreFilterHelper.LOCATION_ALL;
        actvLocation.setText(ExploreFilterHelper.LOCATION_ALL, false);
        sortMode = ExploreFilterHelper.SORT_LATEST;
        updateSortLabel();
        applyFilter();
    }

    @Override
    public void onDestroy() {
        dbExecutor.shutdown();
        super.onDestroy();
    }
}
