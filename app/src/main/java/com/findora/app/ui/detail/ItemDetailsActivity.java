package com.findora.app.ui.detail;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.findora.app.R;
import com.findora.app.data.db.FindoraDao;
import com.findora.app.data.repository.OperationResult;
import com.findora.app.data.repository.ReportRepository;
import com.findora.app.model.ItemReport;
import com.findora.app.model.Notification;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.common.FindoraInputHelper;
import com.findora.app.ui.report.ReportItemActivity;
import com.findora.app.util.ContactUtils;
import com.findora.app.util.DateUtils;
import com.findora.app.util.ImageUtils;
import com.findora.app.util.SessionManager;
import com.findora.app.util.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Displays complete item details (photo, name, description, category, location, date, reporter info)
 * with contact, share, claim/flag, and owner-only resolve/delete options.
 */
public class ItemDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_REPORT_ID = "extra_report_id";
    public static final String EXTRA_REPORT_TYPE = "extra_report_type";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private SessionManager sessionManager;
    private ReportRepository reportRepository;
    private FindoraDao dao;

    private String reportId;
    private String reportType;
    private ItemReport currentReport;

    private ImageView ivDetailPhoto;
    private ImageView ivPlaceholderIcon;
    private TextView tvTypeBadge;
    private TextView tvStatusBadge;
    private TextView tvTitle;
    private TextView tvPostedTime;
    private TextView tvDescription;
    private View rewardContainer;
    private TextView tvReward;
    private TextView tvCategory;
    private TextView tvLocation;
    private TextView tvDate;
    private TextView tvReporterName;
    private TextView tvReporterContact;
    private TextView tvContactPrivacyBadge;
    private View tvContactHiddenNotice;
    private View contactActionsRow;
    private View nonOwnerOptions;
    private View ownerOptions;
    private MaterialButton btnCallOwner;
    private MaterialButton btnWhatsAppOwner;
    private MaterialButton btnToggleContactVisibility;
    private MaterialButton btnToggleResolved;

    private final ActivityResultLauncher<Intent> editLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    setResult(RESULT_OK);
                    loadReport();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_item_details);

        View root = findViewById(R.id.detailsRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(getApplicationContext());
        reportRepository = new ReportRepository(getApplicationContext());
        dao = new FindoraDao(getApplicationContext());

        reportId = getIntent().getStringExtra(EXTRA_REPORT_ID);
        reportType = getIntent().getStringExtra(EXTRA_REPORT_TYPE);

        bindViews();
        loadReport();
    }

    private void bindViews() {
        ivDetailPhoto = findViewById(R.id.ivDetailPhoto);
        ivPlaceholderIcon = findViewById(R.id.ivDetailPlaceholderIcon);
        tvTypeBadge = findViewById(R.id.tvDetailTypeBadge);
        tvStatusBadge = findViewById(R.id.tvDetailStatusBadge);
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvPostedTime = findViewById(R.id.tvDetailPostedTime);
        tvDescription = findViewById(R.id.tvDetailDescription);
        rewardContainer = findViewById(R.id.rewardContainer);
        tvReward = findViewById(R.id.tvDetailReward);
        tvCategory = findViewById(R.id.tvDetailCategory);
        tvLocation = findViewById(R.id.tvDetailLocation);
        tvDate = findViewById(R.id.tvDetailDate);
        tvReporterName = findViewById(R.id.tvReporterName);
        tvReporterContact = findViewById(R.id.tvReporterContact);
        tvContactPrivacyBadge = findViewById(R.id.tvContactPrivacyBadge);
        tvContactHiddenNotice = findViewById(R.id.tvContactHiddenNotice);
        contactActionsRow = findViewById(R.id.contactActionsRow);
        btnCallOwner = findViewById(R.id.btnCallOwner);
        btnWhatsAppOwner = findViewById(R.id.btnWhatsAppOwner);
        btnToggleContactVisibility = findViewById(R.id.btnToggleContactVisibility);
        nonOwnerOptions = findViewById(R.id.nonOwnerOptions);
        ownerOptions = findViewById(R.id.ownerOptions);
        btnToggleResolved = findViewById(R.id.btnToggleResolved);

        findViewById(R.id.btnDetailBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnDetailShareTop).setOnClickListener(v -> shareReport());
        findViewById(R.id.btnShareReport).setOnClickListener(v -> shareReport());
        btnCallOwner.setOnClickListener(v -> openPhoneDialer());
        btnWhatsAppOwner.setOnClickListener(v -> openWhatsAppChat());
        btnToggleContactVisibility.setOnClickListener(v -> toggleContactVisibility());
        findViewById(R.id.btnEditOwnReport).setOnClickListener(v -> openEditReport());
        findViewById(R.id.btnClaimItem).setOnClickListener(v -> confirmClaimNotification());
        findViewById(R.id.btnFlagReport).setOnClickListener(v -> confirmFlagReport());
        btnToggleResolved.setOnClickListener(v -> toggleResolvedStatus());
        findViewById(R.id.btnDeleteOwnReport).setOnClickListener(v -> confirmDeleteReport());
    }

    private void loadReport() {
        if (!ValidationUtils.isNotEmpty(reportId) || !ValidationUtils.isNotEmpty(reportType)) {
            showMissingAndClose();
            return;
        }
        executor.execute(() -> {
            OperationResult<ItemReport> result = reportRepository.getReportById(reportType, reportId);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (!result.isSuccess() || result.getData() == null) {
                    showMissingAndClose();
                    return;
                }
                currentReport = result.getData();
                bindReport(currentReport);
            });
        });
    }

    private void bindReport(@NonNull ItemReport report) {
        if (report.isLost()) {
            tvTypeBadge.setBackgroundResource(R.drawable.bg_status_lost);
            tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.findora_primary));
            tvTypeBadge.setText(R.string.badge_lost);
            ivPlaceholderIcon.setImageResource(R.drawable.ic_lost_item);
        } else {
            tvTypeBadge.setBackgroundResource(R.drawable.bg_status_found);
            tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.findora_on_blue_soft));
            tvTypeBadge.setText(R.string.badge_found);
            ivPlaceholderIcon.setImageResource(R.drawable.ic_found_item);
        }

        tvStatusBadge.setText(report.getStatus());
        tvTitle.setText(report.getTitle());
        tvPostedTime.setText("Posted " + DateUtils.formatRelativeTime(report.getCreatedAt()));
        tvDescription.setText(report.getDescription());
        tvCategory.setText(report.getCategoryName());
        tvLocation.setText(report.getLocation());

        long eventDate = report.getEventDateMillis() > 0 ? report.getEventDateMillis() : report.getCreatedAt();
        tvDate.setText(DateUtils.formatDate(eventDate));

        if (ValidationUtils.isNotEmpty(report.getRewardNote())) {
            tvReward.setText(report.getRewardNote());
            rewardContainer.setVisibility(View.VISIBLE);
        } else {
            rewardContainer.setVisibility(View.GONE);
        }

        boolean isOwner = ReportRepository.canModifyReport(report, sessionManager.getUserId());
        boolean canViewContact = isOwner || report.isContactVisible();
        String rawContact = ValidationUtils.safeTrim(report.getReporterContact());
        boolean hasPhone = ContactUtils.isPhoneNumber(rawContact);

        tvReporterName.setText(ValidationUtils.isNotEmpty(report.getReporterName())
                ? report.getReporterName()
                : "Findora Member");
        tvReporterContact.setText(ContactUtils.displayContactForViewer(rawContact, report.isContactVisible(), isOwner));

        if (isOwner) {
            tvContactPrivacyBadge.setVisibility(View.VISIBLE);
            tvContactPrivacyBadge.setText(report.isContactVisible()
                    ? R.string.contact_visible_owner
                    : R.string.contact_private_owner);
            btnToggleContactVisibility.setText(report.isContactVisible()
                    ? R.string.btn_toggle_contact_hide
                    : R.string.btn_toggle_contact_show);
        } else {
            tvContactPrivacyBadge.setVisibility(View.GONE);
        }

        if (canViewContact && ValidationUtils.isNotEmpty(rawContact)) {
            tvContactHiddenNotice.setVisibility(View.GONE);
            contactActionsRow.setVisibility(View.VISIBLE);
            btnCallOwner.setEnabled(hasPhone || ValidationUtils.isValidEmail(rawContact));
            btnCallOwner.setText(hasPhone ? R.string.btn_call_owner : R.string.btn_contact_reporter);
            btnWhatsAppOwner.setVisibility(hasPhone ? View.VISIBLE : View.GONE);
        } else {
            contactActionsRow.setVisibility(View.GONE);
            tvContactHiddenNotice.setVisibility(isOwner ? View.GONE : View.VISIBLE);
        }

        String imageData = report.getImageUrl();
        if (ValidationUtils.isNotEmpty(imageData) && !imageData.startsWith("http")) {
            executor.execute(() -> {
                Bitmap bitmap = ImageUtils.base64ToBitmap(imageData);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed() && bitmap != null) {
                        ivDetailPhoto.setImageBitmap(bitmap);
                        ivDetailPhoto.setVisibility(View.VISIBLE);
                        ivPlaceholderIcon.setVisibility(View.GONE);
                    }
                });
            });
        }

        ownerOptions.setVisibility(isOwner ? View.VISIBLE : View.GONE);
        nonOwnerOptions.setVisibility(isOwner ? View.GONE : View.VISIBLE);
        btnToggleResolved.setText(report.isResolved()
                ? R.string.btn_reopen_report
                : R.string.btn_mark_resolved);
    }

    private void openPhoneDialer() {
        if (currentReport == null) {
            return;
        }
        boolean isOwner = ReportRepository.canModifyReport(currentReport, sessionManager.getUserId());
        if (!isOwner && !currentReport.isContactVisible()) {
            FindoraAlertDialog.showInfo(this, getString(R.string.details_section_reporter),
                    getString(R.string.contact_hidden_notice));
            return;
        }
        String contact = ValidationUtils.safeTrim(currentReport.getReporterContact());
        if (contact.isEmpty()) {
            FindoraAlertDialog.showInfo(this, getString(R.string.btn_call_owner),
                    getString(R.string.dialog_no_contact));
            return;
        }
        Intent intent;
        if (ContactUtils.isPhoneNumber(contact)) {
            // Uses ACTION_DIAL so the user reviews the number inside the phone dialer before calling.
            intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + contact));
        } else if (ValidationUtils.isValidEmail(contact)) {
            intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + contact));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Findora: " + currentReport.getTitle());
        } else {
            FindoraAlertDialog.showInfo(this, getString(R.string.btn_contact_reporter),
                    "Contact details: " + contact);
            return;
        }
        try {
            startActivity(intent);
        } catch (Exception e) {
            FindoraAlertDialog.showInfo(this, getString(R.string.btn_contact_reporter),
                    "Contact details: " + contact);
        }
    }

    private void openWhatsAppChat() {
        if (currentReport == null) {
            return;
        }
        boolean isOwner = ReportRepository.canModifyReport(currentReport, sessionManager.getUserId());
        if (!isOwner && !currentReport.isContactVisible()) {
            FindoraAlertDialog.showInfo(this, getString(R.string.details_section_reporter),
                    getString(R.string.contact_hidden_notice));
            return;
        }
        String url = ContactUtils.buildWhatsAppUrl(currentReport.getReporterContact(), currentReport.getTitle());
        if (url.isEmpty()) {
            FindoraAlertDialog.showInfo(this, getString(R.string.btn_whatsapp_owner),
                    getString(R.string.dialog_no_contact));
            return;
        }
        Intent waIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        try {
            startActivity(waIntent);
        } catch (Exception e) {
            FindoraAlertDialog.showWarning(this, getString(R.string.btn_whatsapp_owner),
                    getString(R.string.dialog_whatsapp_missing));
        }
    }

    private void openEditReport() {
        if (currentReport == null) {
            return;
        }
        Intent intent = new Intent(this, ReportItemActivity.class);
        intent.putExtra(ReportItemActivity.EXTRA_REPORT_TYPE, currentReport.getType());
        intent.putExtra(ReportItemActivity.EXTRA_EDIT_REPORT_ID, currentReport.getReportId());
        editLauncher.launch(intent);
    }

    private void toggleContactVisibility() {
        if (currentReport == null) {
            return;
        }
        boolean updatedPermission = !currentReport.isContactVisible();
        currentReport.setContactVisible(updatedPermission);
        String userId = sessionManager.getUserId();
        executor.execute(() -> {
            OperationResult<ItemReport> result = reportRepository.updateReport(currentReport, userId);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (result.isSuccess()) {
                    bindReport(currentReport);
                    setResult(RESULT_OK);
                } else {
                    currentReport.setContactVisible(!updatedPermission);
                    FindoraAlertDialog.showWarning(this, getString(R.string.details_section_options), result.getMessage());
                }
            });
        });
    }

    private void shareReport() {
        if (currentReport == null) {
            return;
        }
        String text = currentReport.getType() + ": " + currentReport.getTitle()
                + "\nCategory: " + currentReport.getCategoryName()
                + "\nLocation: " + currentReport.getLocation()
                + "\nDetails: " + currentReport.getDescription()
                + "\nShared via Findora";
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(share, getString(R.string.btn_share_report)));
    }

    private void confirmClaimNotification() {
        if (currentReport == null) {
            return;
        }
        new FindoraAlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_claim_title))
                .setMessage(getString(R.string.dialog_claim_message,
                        currentReport.getReporterName(), currentReport.getTitle()))
                .setIcon(R.drawable.ic_message, R.color.findora_accent_blue_strong, R.drawable.bg_icon_circle_blue)
                .setNegativeButton(getString(R.string.dialog_cancel), null)
                .setPositiveButton(getString(R.string.dialog_ok), () -> executor.execute(() -> {
                    String sender = ValidationUtils.isNotEmpty(sessionManager.getUserName())
                            ? sessionManager.getUserName()
                            : "A Findora user";
                    dao.insertNotification(new Notification(
                            "notif_" + UUID.randomUUID().toString().substring(0, 8),
                            currentReport.getUserId(),
                            currentReport.getReportId(),
                            "Match / Claim Alert",
                            sender + " reached out about \"" + currentReport.getTitle() + "\".",
                            Notification.TYPE_CLAIM,
                            false,
                            System.currentTimeMillis()
                    ));
                    runOnUiThread(() -> FindoraAlertDialog.showInfo(
                            this,
                            getString(R.string.dialog_claim_title),
                            getString(R.string.dialog_claim_sent)
                    ));
                }))
                .show();
    }

    private void confirmFlagReport() {
        if (currentReport == null) {
            return;
        }
        String reporterId = sessionManager.getUserId();
        if (!ValidationUtils.isNotEmpty(reporterId)) {
            FindoraAlertDialog.showWarning(this, getString(R.string.flag_error_title),
                    ReportRepository.ERR_LOGIN_REQUIRED);
            return;
        }

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_report_listing, null);

        RadioGroup reasonGroup = content.findViewById(R.id.rgFlagReasons);
        TextView tvError = content.findViewById(R.id.tvFlagError);
        TextInputLayout tilDetails = content.findViewById(R.id.tilFlagDetails);

        reasonGroup.setOnCheckedChangeListener((group, checkedId) -> tvError.setVisibility(View.GONE));

        content.findViewById(R.id.btnFlagCancel).setOnClickListener(v -> dialog.dismiss());
        content.findViewById(R.id.btnFlagSubmit).setOnClickListener(v -> {
            int checkedId = reasonGroup.getCheckedRadioButtonId();
            if (checkedId == -1) {
                tvError.setText(R.string.flag_err_reason_required);
                tvError.setVisibility(View.VISIBLE);
                return;
            }
            RadioButton selected = content.findViewById(checkedId);
            String reason = selected.getText().toString();
            String details = FindoraInputHelper.getTrimmedText(tilDetails);
            dialog.dismiss();

            executor.execute(() -> {
                if (dao.hasUserFlaggedReport(currentReport.getReportId(), reporterId)) {
                    runOnUiThread(() -> FindoraAlertDialog.showWarning(
                            this,
                            getString(R.string.flag_error_title),
                            getString(R.string.flag_err_already_reported)
                    ));
                    return;
                }
                long rowId = dao.insertListingFlag(
                        "flag_" + UUID.randomUUID().toString().substring(0, 8),
                        currentReport.getReportId(),
                        currentReport.getType(),
                        reporterId,
                        reason,
                        details
                );
                if (rowId != -1L) {
                    dao.insertNotification(new Notification(
                            "notif_" + UUID.randomUUID().toString().substring(0, 8),
                            reporterId,
                            currentReport.getReportId(),
                            getString(R.string.flag_success_title),
                            "We received your report for \"" + currentReport.getTitle() + "\" (" + reason + ").",
                            Notification.TYPE_SYSTEM,
                            false,
                            System.currentTimeMillis()
                    ));
                    runOnUiThread(() -> {
                        setResult(RESULT_OK);
                        FindoraAlertDialog.showInfo(
                                this,
                                getString(R.string.flag_success_title),
                                getString(R.string.flag_success_message)
                        );
                    });
                } else {
                    runOnUiThread(() -> FindoraAlertDialog.showWarning(
                            this,
                            getString(R.string.flag_error_title),
                            getString(R.string.flag_err_save_failed)
                    ));
                }
            });
        });

        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private void toggleResolvedStatus() {
        if (currentReport == null) {
            return;
        }
        String newStatus = currentReport.isResolved()
                ? ItemReport.STATUS_OPEN
                : ItemReport.STATUS_RESOLVED;
        String userId = sessionManager.getUserId();

        executor.execute(() -> {
            OperationResult<Void> result = reportRepository.updateReportStatus(
                    currentReport.getType(), currentReport.getReportId(), newStatus, userId);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (result.isSuccess()) {
                    currentReport.setStatus(newStatus);
                    bindReport(currentReport);
                    setResult(RESULT_OK);
                } else {
                    FindoraAlertDialog.showWarning(this, getString(R.string.details_section_options), result.getMessage());
                }
            });
        });
    }

    private void confirmDeleteReport() {
        if (currentReport == null) {
            return;
        }
        new FindoraAlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage(getString(R.string.dialog_delete_message, currentReport.getTitle()))
                .setIcon(R.drawable.ic_delete, R.color.findora_danger, R.drawable.bg_icon_circle_purple)
                .setDestructive(true)
                .setNegativeButton(getString(R.string.dialog_cancel), null)
                .setPositiveButton(getString(R.string.btn_delete_report), () -> {
                    String userId = sessionManager.getUserId();
                    executor.execute(() -> {
                        OperationResult<Void> result = reportRepository.deleteReport(
                                currentReport.getType(), currentReport.getReportId(), userId);
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (result.isSuccess()) {
                                setResult(RESULT_OK);
                                finish();
                            } else {
                                FindoraAlertDialog.showWarning(this, getString(R.string.dialog_delete_title), result.getMessage());
                            }
                        });
                    });
                })
                .show();
    }

    private void showMissingAndClose() {
        new FindoraAlertDialog.Builder(this)
                .setTitle(getString(R.string.details_section_info))
                .setMessage(getString(R.string.details_not_found))
                .setPositiveButton(getString(R.string.dialog_ok), this::finish)
                .setCancelable(false)
                .show();
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }
}
