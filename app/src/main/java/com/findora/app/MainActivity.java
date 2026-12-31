package com.findora.app;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.findora.app.data.db.DemoDataSeeder;
import com.findora.app.ui.common.EmptyStateView;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.common.FindoraInputHelper;
import com.findora.app.ui.common.FindoraLoadingDialog;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    private FindoraLoadingDialog loadingDialog;
    private TextInputLayout searchInputLayout;
    private EmptyStateView emptyStateView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        dbExecutor.execute(() -> DemoDataSeeder.seedIfNeeded(getApplicationContext()));

        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loadingDialog = new FindoraLoadingDialog(this);
        searchInputLayout = findViewById(R.id.tilSearch);
        TextInputEditText searchEditText = findViewById(R.id.etSearch);
        emptyStateView = findViewById(R.id.emptyStateView);

        emptyStateView.setIcon(R.drawable.ic_search);
        emptyStateView.setTitle(getString(R.string.empty_title));
        emptyStateView.setMessage(getString(R.string.empty_message));
        emptyStateView.setAction(getString(R.string.empty_action), v -> {
            if (searchEditText != null) {
                searchEditText.setText("");
            }
            FindoraInputHelper.clearError(searchInputLayout);
        });

        if (searchEditText != null) {
            searchEditText.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    runSearchCheck();
                    return true;
                }
                return false;
            });
        }

        findViewById(R.id.btnExplore).setOnClickListener(v ->
                FindoraAlertDialog.showInfo(
                        this,
                        getString(R.string.dialog_explore_title),
                        getString(R.string.dialog_explore_message)
                ));

        findViewById(R.id.btnQuickPost).setOnClickListener(v ->
                new FindoraAlertDialog.Builder(this)
                        .setTitle(getString(R.string.dialog_post_title))
                        .setMessage(getString(R.string.dialog_post_message))
                        .setIcon(R.drawable.ic_add, R.color.findora_primary, R.drawable.bg_icon_circle_purple)
                        .setNegativeButton(getString(R.string.dialog_cancel), null)
                        .setPositiveButton(getString(R.string.dialog_ok), null)
                        .show());

        findViewById(R.id.btnGetStarted).setOnClickListener(v -> runSearchCheck());
    }

    private void runSearchCheck() {
        if (!FindoraInputHelper.requireNonEmpty(searchInputLayout, getString(R.string.dialog_search_error))) {
            return;
        }
        String query = FindoraInputHelper.getTrimmedText(searchInputLayout);
        loadingDialog.show(getString(R.string.loading_searching));
        mainHandler.postDelayed(() -> {
            loadingDialog.dismiss();
            emptyStateView.setTitle(getString(R.string.empty_title));
            emptyStateView.setMessage("No results found for \"" + query + "\" yet.");
            emptyStateView.setVisibility(View.VISIBLE);
        }, 700);
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacksAndMessages(null);
        dbExecutor.shutdown();
        if (loadingDialog != null) {
            loadingDialog.dismiss();
        }
        super.onDestroy();
    }
}
