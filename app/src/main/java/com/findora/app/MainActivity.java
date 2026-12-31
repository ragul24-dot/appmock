package com.findora.app;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.findora.app.model.ItemReport;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.main.ExploreFragment;
import com.findora.app.ui.main.HomeFragment;
import com.findora.app.ui.main.MyReportsFragment;
import com.findora.app.ui.main.ProfileFragment;
import com.findora.app.util.DateUtils;
import com.findora.app.util.ValidationUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Main host activity coordinating four bottom navigation tabs:
 * Home, Explore, My Reports, and Profile.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG_HOME = "tab_home";
    private static final String TAG_EXPLORE = "tab_explore";
    private static final String TAG_MY_REPORTS = "tab_my_reports";
    private static final String TAG_PROFILE = "tab_profile";
    private static final String KEY_ACTIVE_TAB = "active_tab_id";

    private BottomNavigationView bottomNavigation;
    private HomeFragment homeFragment;
    private ExploreFragment exploreFragment;
    private MyReportsFragment myReportsFragment;
    private ProfileFragment profileFragment;
    private @IdRes int activeTabId = R.id.nav_home;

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

        bottomNavigation = findViewById(R.id.bottomNavigation);

        FragmentManager fm = getSupportFragmentManager();
        if (savedInstanceState == null) {
            homeFragment = new HomeFragment();
            exploreFragment = new ExploreFragment();
            myReportsFragment = new MyReportsFragment();
            profileFragment = new ProfileFragment();

            fm.beginTransaction()
                    .add(R.id.fragmentContainer, profileFragment, TAG_PROFILE).hide(profileFragment)
                    .add(R.id.fragmentContainer, myReportsFragment, TAG_MY_REPORTS).hide(myReportsFragment)
                    .add(R.id.fragmentContainer, exploreFragment, TAG_EXPLORE).hide(exploreFragment)
                    .add(R.id.fragmentContainer, homeFragment, TAG_HOME)
                    .commit();
            activeTabId = R.id.nav_home;
        } else {
            homeFragment = (HomeFragment) fm.findFragmentByTag(TAG_HOME);
            exploreFragment = (ExploreFragment) fm.findFragmentByTag(TAG_EXPLORE);
            myReportsFragment = (MyReportsFragment) fm.findFragmentByTag(TAG_MY_REPORTS);
            profileFragment = (ProfileFragment) fm.findFragmentByTag(TAG_PROFILE);
            activeTabId = savedInstanceState.getInt(KEY_ACTIVE_TAB, R.id.nav_home);
        }

        bottomNavigation.setOnItemSelectedListener(item -> {
            showFragmentForTab(item.getItemId());
            return true;
        });

        bottomNavigation.setSelectedItemId(activeTabId);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putInt(KEY_ACTIVE_TAB, activeTabId);
        super.onSaveInstanceState(outState);
    }

    public void switchToTab(@IdRes int menuItemId) {
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(menuItemId);
        }
    }

    public void refreshAllTabs() {
        if (homeFragment != null) homeFragment.refreshData();
        if (exploreFragment != null) exploreFragment.refreshData();
        if (myReportsFragment != null) myReportsFragment.refreshData();
        if (profileFragment != null) profileFragment.refreshData();
    }

    public void showReportDetailsDialog(@NonNull ItemReport report) {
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

    private void showFragmentForTab(@IdRes int menuItemId) {
        Fragment target = fragmentForId(menuItemId);
        if (target == null) {
            return;
        }
        FragmentTransaction tx = getSupportFragmentManager().beginTransaction();
        if (homeFragment != null) tx.hide(homeFragment);
        if (exploreFragment != null) tx.hide(exploreFragment);
        if (myReportsFragment != null) tx.hide(myReportsFragment);
        if (profileFragment != null) tx.hide(profileFragment);
        tx.show(target).commit();
        activeTabId = menuItemId;
    }

    private Fragment fragmentForId(@IdRes int menuItemId) {
        if (menuItemId == R.id.nav_explore) return exploreFragment;
        if (menuItemId == R.id.nav_my_reports) return myReportsFragment;
        if (menuItemId == R.id.nav_profile) return profileFragment;
        return homeFragment;
    }
}
