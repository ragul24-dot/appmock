package com.findora.app.ui.notifications;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.findora.app.R;
import com.findora.app.data.db.FindoraDao;
import com.findora.app.model.ItemReport;
import com.findora.app.model.Notification;
import com.findora.app.ui.common.EmptyStateView;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.detail.ItemDetailsActivity;
import com.findora.app.util.SessionManager;
import com.findora.app.util.ValidationUtils;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Displays in-app notifications (matches, claims, status updates, safety notices)
 * and lets users mark items read individually or all at once.
 */
public class NotificationsActivity extends AppCompatActivity {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private SessionManager sessionManager;
    private FindoraDao dao;
    private NotificationAdapter adapter;
    private RecyclerView recyclerView;
    private EmptyStateView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notifications);

        View root = findViewById(R.id.notificationsRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(getApplicationContext());
        dao = new FindoraDao(getApplicationContext());

        recyclerView = findViewById(R.id.rvNotifications);
        emptyView = findViewById(R.id.emptyNotificationsView);

        emptyView.setIcon(R.drawable.ic_notifications);
        emptyView.setTitle(getString(R.string.notifications_empty_title));
        emptyView.setMessage(getString(R.string.notifications_empty_message));
        emptyView.setAction(null, null);

        adapter = new NotificationAdapter(this::handleNotificationClick);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        findViewById(R.id.btnNotifBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnMarkAllRead).setOnClickListener(v -> markAllRead());

        loadNotifications();
    }

    private void loadNotifications() {
        String userId = sessionManager.getUserId();
        if (!ValidationUtils.isNotEmpty(userId)) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            return;
        }
        executor.execute(() -> {
            List<Notification> list = dao.getNotificationsForUser(userId);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                adapter.submitList(list);
                recyclerView.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
                emptyView.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }

    private void handleNotificationClick(@NonNull Notification notification) {
        executor.execute(() -> {
            if (!notification.isRead()) {
                dao.markNotificationRead(notification.getNotificationId());
            }
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setResult(RESULT_OK);
                String reportId = notification.getRelatedReportId();
                if (ValidationUtils.isNotEmpty(reportId)) {
                    String type = reportId.startsWith("found_")
                            ? ItemReport.TYPE_FOUND
                            : ItemReport.TYPE_LOST;
                    Intent intent = new Intent(this, ItemDetailsActivity.class);
                    intent.putExtra(ItemDetailsActivity.EXTRA_REPORT_ID, reportId);
                    intent.putExtra(ItemDetailsActivity.EXTRA_REPORT_TYPE, type);
                    startActivity(intent);
                }
                loadNotifications();
            });
        });
    }

    private void markAllRead() {
        String userId = sessionManager.getUserId();
        if (!ValidationUtils.isNotEmpty(userId)) {
            return;
        }
        executor.execute(() -> {
            dao.markAllNotificationsRead(userId);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setResult(RESULT_OK);
                loadNotifications();
                FindoraAlertDialog.showInfo(
                        this,
                        getString(R.string.notifications_title),
                        getString(R.string.notifications_marked_read)
                );
            });
        });
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }
}
