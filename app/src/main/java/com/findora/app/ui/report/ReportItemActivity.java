package com.findora.app.ui.report;

import android.app.DatePickerDialog;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.findora.app.R;
import com.findora.app.data.db.FindoraDao;
import com.findora.app.data.firebase.FirebaseStorageManager;
import com.findora.app.data.firebase.FirestoreManager;
import com.findora.app.data.repository.OperationResult;
import com.findora.app.data.repository.ReportRepository;
import com.findora.app.model.Category;
import com.findora.app.model.ItemReport;
import com.findora.app.model.Notification;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.common.FindoraInputHelper;
import com.findora.app.ui.common.FindoraLoadingDialog;
import com.findora.app.util.DateUtils;
import com.findora.app.util.ImageUtils;
import com.findora.app.util.SessionManager;
import com.findora.app.util.ValidationUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Form screen for submitting lost (and found) item reports with category, date, location, photo, and contact details.
 */
public class ReportItemActivity extends AppCompatActivity {

    public static final String EXTRA_REPORT_TYPE = "extra_report_type";
    public static final String EXTRA_EDIT_REPORT_ID = "extra_edit_report_id";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final List<Category> categories = Category.getDefaultCategories();

    private String reportType = ItemReport.TYPE_LOST;
    private String editReportId;
    private ItemReport existingReport;
    private Category selectedCategory;
    private long selectedDateMillis = System.currentTimeMillis();
    private Bitmap selectedBitmap;

    private TextInputLayout tilItemTitle;
    private TextInputLayout tilCategory;
    private TextInputLayout tilDescription;
    private TextInputLayout tilDate;
    private TextInputLayout tilLocation;
    private TextInputLayout tilContact;
    private TextInputLayout tilRewardNote;

    private TextInputEditText etItemTitle;
    private AutoCompleteTextView actvCategory;
    private TextInputEditText etDescription;
    private TextInputEditText etDate;
    private TextInputEditText etLocation;
    private TextInputEditText etContact;
    private TextInputEditText etRewardNote;

    private ImageView ivPhotoPreview;
    private View btnRemovePhoto;
    private MaterialSwitch swShareContact;
    private FindoraLoadingDialog loadingDialog;

    private SessionManager sessionManager;
    private ReportRepository reportRepository;
    private FindoraDao dao;
    private FirestoreManager firestoreManager;
    private FirebaseStorageManager storageManager;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::onPhotoSelected);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_report_item);

        View root = findViewById(R.id.reportRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String passedType = getIntent().getStringExtra(EXTRA_REPORT_TYPE);
        if (ItemReport.TYPE_FOUND.equalsIgnoreCase(passedType)) {
            reportType = ItemReport.TYPE_FOUND;
        }
        editReportId = getIntent().getStringExtra(EXTRA_EDIT_REPORT_ID);

        sessionManager = new SessionManager(getApplicationContext());
        reportRepository = new ReportRepository(getApplicationContext());
        dao = new FindoraDao(getApplicationContext());
        firestoreManager = new FirestoreManager(getApplicationContext());
        storageManager = new FirebaseStorageManager(getApplicationContext());
        loadingDialog = new FindoraLoadingDialog(this);

        bindViews();
        configureForReportType();
        setupCategoryDropdown();
        setupDatePicker();
        if (ValidationUtils.isNotEmpty(editReportId)) {
            loadReportForEditing();
        } else {
            prefillContact();
        }

        findViewById(R.id.btnReportBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnChoosePhoto).setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        btnRemovePhoto.setOnClickListener(v -> clearSelectedPhoto());
        findViewById(R.id.btnSubmitReport).setOnClickListener(v -> attemptSubmit());
    }

    private void bindViews() {
        tilItemTitle = findViewById(R.id.tilItemTitle);
        tilCategory = findViewById(R.id.tilCategory);
        tilDescription = findViewById(R.id.tilDescription);
        tilDate = findViewById(R.id.tilDate);
        tilLocation = findViewById(R.id.tilLocation);
        tilContact = findViewById(R.id.tilContact);
        tilRewardNote = findViewById(R.id.tilRewardNote);

        etItemTitle = findViewById(R.id.etItemTitle);
        actvCategory = findViewById(R.id.actvCategory);
        etDescription = findViewById(R.id.etDescription);
        etDate = findViewById(R.id.etDate);
        etLocation = findViewById(R.id.etLocation);
        etContact = findViewById(R.id.etContact);
        etRewardNote = findViewById(R.id.etRewardNote);

        ivPhotoPreview = findViewById(R.id.ivPhotoPreview);
        btnRemovePhoto = findViewById(R.id.btnRemovePhoto);
        swShareContact = findViewById(R.id.swShareContact);

        clearErrorOnType(etItemTitle, tilItemTitle);
        clearErrorOnType(etDescription, tilDescription);
        clearErrorOnType(etLocation, tilLocation);
        clearErrorOnType(etContact, tilContact);
    }

    private void configureForReportType() {
        TextView headerTitle = findViewById(R.id.tvReportHeaderTitle);
        TextView headerSubtitle = findViewById(R.id.tvReportHeaderSubtitle);
        MaterialButton submitBtn = findViewById(R.id.btnSubmitReport);

        boolean isEdit = ValidationUtils.isNotEmpty(editReportId);
        if (ItemReport.TYPE_FOUND.equals(reportType)) {
            headerTitle.setText(isEdit ? R.string.report_edit_found_title : R.string.report_found_title);
            headerSubtitle.setText(isEdit ? R.string.report_edit_subtitle : R.string.report_found_subtitle);
            tilDate.setHint(getString(R.string.label_date_found));
            tilItemTitle.setStartIconDrawable(R.drawable.ic_found_item);
            tilRewardNote.setVisibility(View.GONE);
            submitBtn.setText(isEdit ? R.string.btn_save_changes : R.string.btn_submit_found);
        } else {
            headerTitle.setText(isEdit ? R.string.report_edit_lost_title : R.string.report_lost_title);
            headerSubtitle.setText(isEdit ? R.string.report_edit_subtitle : R.string.report_lost_subtitle);
            tilDate.setHint(getString(R.string.label_date_lost));
            tilItemTitle.setStartIconDrawable(R.drawable.ic_lost_item);
            tilRewardNote.setVisibility(View.VISIBLE);
            submitBtn.setText(isEdit ? R.string.btn_save_changes : R.string.btn_submit_lost);
        }
    }

    private void setupCategoryDropdown() {
        ArrayAdapter<Category> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                categories
        );
        actvCategory.setAdapter(adapter);
        actvCategory.setOnItemClickListener((parent, view, position, id) -> {
            selectedCategory = categories.get(position);
            FindoraInputHelper.clearError(tilCategory);
        });
    }

    private void setupDatePicker() {
        etDate.setText(DateUtils.formatDate(selectedDateMillis));
        etDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(selectedDateMillis);
            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (picker, year, month, dayOfMonth) -> {
                        Calendar picked = Calendar.getInstance();
                        picked.set(year, month, dayOfMonth, 12, 0, 0);
                        selectedDateMillis = picked.getTimeInMillis();
                        etDate.setText(DateUtils.formatDate(selectedDateMillis));
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH)
            );
            dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            dialog.show();
        });
    }

    private void loadReportForEditing() {
        String currentUserId = sessionManager.getUserId();
        executor.execute(() -> {
            OperationResult<ItemReport> result = reportRepository.getReportById(reportType, editReportId);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (!result.isSuccess() || result.getData() == null) {
                    FindoraAlertDialog.showWarning(this, getString(R.string.dialog_report_failed_title),
                            ReportRepository.ERR_NOT_FOUND);
                    finish();
                    return;
                }
                ItemReport loaded = result.getData();
                if (!ReportRepository.canModifyReport(loaded, currentUserId)) {
                    new FindoraAlertDialog.Builder(this)
                            .setTitle(getString(R.string.dialog_report_failed_title))
                            .setMessage(ReportRepository.ERR_EDIT_UNAUTHORIZED)
                            .setPositiveButton(getString(R.string.dialog_ok), this::finish)
                            .setCancelable(false)
                            .show();
                    return;
                }
                existingReport = loaded;
                etItemTitle.setText(loaded.getTitle());
                etDescription.setText(loaded.getDescription());
                etLocation.setText(loaded.getLocation());
                etContact.setText(loaded.getReporterContact());
                etRewardNote.setText(loaded.getRewardNote());
                if (swShareContact != null) {
                    swShareContact.setChecked(loaded.isContactVisible());
                }
                if (loaded.getEventDateMillis() > 0L) {
                    selectedDateMillis = loaded.getEventDateMillis();
                    etDate.setText(DateUtils.formatDate(selectedDateMillis));
                }
                for (Category cat : categories) {
                    if (cat.getCategoryId().equalsIgnoreCase(loaded.getCategoryId())) {
                        selectedCategory = cat;
                        actvCategory.setText(cat.getName(), false);
                        break;
                    }
                }
                String img = loaded.getImageUrl();
                if (ValidationUtils.isNotEmpty(img) && !img.startsWith("http")) {
                    executor.execute(() -> {
                        Bitmap decoded = ImageUtils.base64ToBitmap(img);
                        runOnUiThread(() -> {
                            if (!isFinishing() && !isDestroyed() && decoded != null) {
                                selectedBitmap = decoded;
                                ivPhotoPreview.setImageBitmap(decoded);
                                ivPhotoPreview.setVisibility(View.VISIBLE);
                                btnRemovePhoto.setVisibility(View.VISIBLE);
                            }
                        });
                    });
                }
            });
        });
    }

    private void prefillContact() {
        String phone = sessionManager.getUserPhone();
        String email = sessionManager.getUserEmail();
        if (ValidationUtils.isNotEmpty(phone)) {
            etContact.setText(phone);
        } else if (ValidationUtils.isNotEmpty(email)) {
            etContact.setText(email);
        }
    }

    private void onPhotoSelected(Uri uri) {
        if (uri == null) {
            return;
        }
        executor.execute(() -> {
            Bitmap decoded = ImageUtils.decodeSampledBitmapFromUri(getApplicationContext(), uri, 800, 800);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed() || decoded == null) {
                    return;
                }
                selectedBitmap = decoded;
                ivPhotoPreview.setImageBitmap(decoded);
                ivPhotoPreview.setVisibility(View.VISIBLE);
                btnRemovePhoto.setVisibility(View.VISIBLE);
            });
        });
    }

    private void clearSelectedPhoto() {
        selectedBitmap = null;
        ivPhotoPreview.setImageDrawable(null);
        ivPhotoPreview.setVisibility(View.GONE);
        btnRemovePhoto.setVisibility(View.GONE);
    }

    private void attemptSubmit() {
        String title = FindoraInputHelper.getTrimmedText(tilItemTitle);
        String description = FindoraInputHelper.getTrimmedText(tilDescription);
        String location = FindoraInputHelper.getTrimmedText(tilLocation);
        String contact = FindoraInputHelper.getTrimmedText(tilContact);
        String rewardNote = FindoraInputHelper.getTrimmedText(tilRewardNote);

        boolean valid = true;
        if (!ValidationUtils.isNotEmpty(title)) {
            tilItemTitle.setError(getString(R.string.err_item_required));
            valid = false;
        }
        if (selectedCategory == null) {
            tilCategory.setError(getString(R.string.err_category_required));
            valid = false;
        }
        if (!ValidationUtils.isNotEmpty(description)) {
            tilDescription.setError(getString(R.string.err_description_required));
            valid = false;
        }
        if (!ValidationUtils.isNotEmpty(location)) {
            tilLocation.setError(getString(R.string.err_location_required));
            valid = false;
        }
        if (!ValidationUtils.isNotEmpty(contact)) {
            tilContact.setError(getString(R.string.err_contact_required));
            valid = false;
        }
        if (!valid) {
            return;
        }

        String userId = sessionManager.getUserId();
        String userName = sessionManager.getUserName();
        long now = System.currentTimeMillis();
        boolean isEdit = existingReport != null;
        String prefix = ItemReport.TYPE_FOUND.equals(reportType) ? "found_" : "lost_";
        String reportId = isEdit ? existingReport.getReportId() : prefix + UUID.randomUUID().toString().substring(0, 8);

        loadingDialog.show(getString(R.string.loading_saving_report));

        ItemReport report = new ItemReport(
                reportId,
                userId,
                ValidationUtils.isNotEmpty(userName) ? userName : "Findora User",
                contact,
                title,
                description,
                reportType,
                isEdit ? existingReport.getStatus() : ItemReport.STATUS_OPEN,
                selectedCategory.getCategoryId(),
                selectedCategory.getName(),
                location,
                isEdit ? existingReport.getLatitude() : 0.0,
                isEdit ? existingReport.getLongitude() : 0.0,
                isEdit ? existingReport.getImageUrl() : "",
                selectedDateMillis,
                isEdit ? existingReport.getCreatedAt() : now,
                now,
                rewardNote
        );
        report.setContactVisible(swShareContact != null && swShareContact.isChecked());

        if (selectedBitmap != null && storageManager.isUsingFirebase()) {
            storageManager.uploadReportImage(reportId, selectedBitmap, uploadResult -> {
                if (uploadResult.isSuccess() && uploadResult.getData() != null) {
                    report.setImageUrl(uploadResult.getData());
                }
                persistReport(report, userId, isEdit);
            });
        } else {
            executor.execute(() -> {
                if (selectedBitmap != null) {
                    report.setImageUrl(ImageUtils.bitmapToBase64(selectedBitmap));
                } else if (isEdit && ivPhotoPreview.getVisibility() != View.VISIBLE) {
                    report.setImageUrl("");
                }
                persistReport(report, userId, isEdit);
            });
        }
    }

    private void persistReport(ItemReport report, String userId, boolean isEdit) {
        executor.execute(() -> {
            OperationResult<ItemReport> result = isEdit
                    ? reportRepository.updateReport(report, userId)
                    : reportRepository.addReport(report, userId);
            if (result.isSuccess() && result.getData() != null) {
                ItemReport saved = result.getData();
                if (!isEdit) {
                    dao.insertNotification(new Notification(
                            "notif_" + UUID.randomUUID().toString().substring(0, 8),
                            userId,
                            saved.getReportId(),
                            saved.isLost() ? "Lost Report Posted" : "Found Report Posted",
                            "Your report \"" + saved.getTitle() + "\" is now live.",
                            Notification.TYPE_STATUS_UPDATE,
                            false,
                            System.currentTimeMillis()
                    ));
                    notifyPossibleMatches(saved);
                }
                firestoreManager.syncReport(saved, syncRes ->
                        runOnUiThread(() -> onSaveComplete(result, isEdit)));
            } else {
                runOnUiThread(() -> onSaveComplete(result, isEdit));
            }
        });
    }

    private void notifyPossibleMatches(ItemReport saved) {
        String oppositeType = saved.isLost() ? ItemReport.TYPE_FOUND : ItemReport.TYPE_LOST;
        List<ItemReport> candidates = reportRepository.getReportsByCategory(oppositeType, saved.getCategoryId());
        for (ItemReport candidate : candidates) {
            if (candidate.getUserId().equals(saved.getUserId()) || candidate.isResolved()) {
                continue;
            }
            dao.insertNotification(new Notification(
                    "notif_" + UUID.randomUUID().toString().substring(0, 8),
                    candidate.getUserId(),
                    saved.getReportId(),
                    "Possible Match Found",
                    "\"" + saved.getTitle() + "\" was reported in " + saved.getCategoryName() + " near " + saved.getLocation() + ".",
                    Notification.TYPE_MATCH,
                    false,
                    System.currentTimeMillis()
            ));
        }
    }

    private void onSaveComplete(OperationResult<ItemReport> result, boolean isEdit) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        loadingDialog.dismiss();
        if (result.isSuccess()) {
            setResult(RESULT_OK);
            new FindoraAlertDialog.Builder(this)
                    .setTitle(getString(isEdit ? R.string.dialog_report_updated_title : R.string.dialog_report_saved_title))
                    .setMessage(result.getMessage())
                    .setIcon(R.drawable.ic_check_circle, R.color.findora_success, R.drawable.bg_icon_circle_blue)
                    .setPositiveButton(getString(R.string.dialog_ok), this::finish)
                    .setCancelable(false)
                    .show();
        } else {
            FindoraAlertDialog.showWarning(
                    this,
                    getString(R.string.dialog_report_failed_title),
                    result.getMessage()
            );
        }
    }

    private void clearErrorOnType(TextInputEditText editText, TextInputLayout inputLayout) {
        if (editText == null) {
            return;
        }
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                FindoraInputHelper.clearError(inputLayout);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        if (loadingDialog != null) {
            loadingDialog.dismiss();
        }
        super.onDestroy();
    }
}
