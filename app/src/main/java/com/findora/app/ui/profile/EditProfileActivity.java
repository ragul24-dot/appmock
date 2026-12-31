package com.findora.app.ui.profile;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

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
import com.findora.app.model.User;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.common.FindoraInputHelper;
import com.findora.app.ui.common.FindoraLoadingDialog;
import com.findora.app.util.ImageUtils;
import com.findora.app.util.SessionManager;
import com.findora.app.util.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Full Edit Profile screen allowing users to update name, phone number, location area, and profile photo.
 */
public class EditProfileActivity extends AppCompatActivity {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private SessionManager sessionManager;
    private FindoraDao dao;
    private FirestoreManager firestoreManager;
    private FirebaseStorageManager storageManager;
    private FindoraLoadingDialog loadingDialog;

    private User currentUser;
    private Bitmap selectedBitmap;
    private boolean photoRemoved = false;

    private ImageView ivAvatar;
    private ImageView ivAvatarPlaceholder;
    private View btnRemoveAvatar;
    private TextInputLayout tilName;
    private TextInputLayout tilPhone;
    private TextInputLayout tilArea;
    private TextInputEditText etName;
    private TextInputEditText etEmail;
    private TextInputEditText etPhone;
    private TextInputEditText etArea;

    private final ActivityResultLauncher<String> pickPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::onPhotoSelected);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);

        View root = findViewById(R.id.editProfileRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sessionManager = new SessionManager(getApplicationContext());
        dao = new FindoraDao(getApplicationContext());
        firestoreManager = new FirestoreManager(getApplicationContext());
        storageManager = new FirebaseStorageManager(getApplicationContext());
        loadingDialog = new FindoraLoadingDialog(this);

        currentUser = sessionManager.getCurrentUser();

        bindViews();
        populateCurrentUser();
    }

    private void bindViews() {
        ivAvatar = findViewById(R.id.ivEditAvatar);
        ivAvatarPlaceholder = findViewById(R.id.ivEditAvatarPlaceholder);
        btnRemoveAvatar = findViewById(R.id.btnRemoveAvatar);
        tilName = findViewById(R.id.tilEditProfileName);
        tilPhone = findViewById(R.id.tilEditProfilePhone);
        tilArea = findViewById(R.id.tilEditProfileArea);
        etName = findViewById(R.id.etEditProfileName);
        etEmail = findViewById(R.id.etEditProfileEmail);
        etPhone = findViewById(R.id.etEditProfilePhone);
        etArea = findViewById(R.id.etEditProfileArea);

        findViewById(R.id.btnEditProfileBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnChangePhoto).setOnClickListener(v -> pickPhotoLauncher.launch("image/*"));
        btnRemoveAvatar.setOnClickListener(v -> removePhoto());
        findViewById(R.id.btnSaveProfile).setOnClickListener(v -> attemptSave());
    }

    private void populateCurrentUser() {
        etName.setText(currentUser.getFullName());
        etEmail.setText(currentUser.getEmail());
        etPhone.setText(currentUser.getPhoneNumber());
        etArea.setText(currentUser.getLocationArea());

        String imageData = currentUser.getProfileImageUrl();
        if (ValidationUtils.isNotEmpty(imageData) && !imageData.startsWith("http")) {
            executor.execute(() -> {
                Bitmap decoded = ImageUtils.base64ToBitmap(imageData);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed() && decoded != null) {
                        selectedBitmap = decoded;
                        showAvatarBitmap(decoded);
                    }
                });
            });
        }
    }

    private void onPhotoSelected(Uri uri) {
        if (uri == null) {
            return;
        }
        executor.execute(() -> {
            Bitmap decoded = ImageUtils.decodeSampledBitmapFromUri(getApplicationContext(), uri, 512, 512);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed() || decoded == null) {
                    return;
                }
                selectedBitmap = decoded;
                photoRemoved = false;
                showAvatarBitmap(decoded);
            });
        });
    }

    private void showAvatarBitmap(Bitmap bitmap) {
        ivAvatar.setImageBitmap(bitmap);
        ivAvatar.setVisibility(View.VISIBLE);
        ivAvatarPlaceholder.setVisibility(View.GONE);
        btnRemoveAvatar.setVisibility(View.VISIBLE);
    }

    private void removePhoto() {
        selectedBitmap = null;
        photoRemoved = true;
        ivAvatar.setImageDrawable(null);
        ivAvatar.setVisibility(View.GONE);
        ivAvatarPlaceholder.setVisibility(View.VISIBLE);
        btnRemoveAvatar.setVisibility(View.GONE);
    }

    private void attemptSave() {
        String newName = FindoraInputHelper.getTrimmedText(tilName);
        String newPhone = FindoraInputHelper.getTrimmedText(tilPhone);
        String newArea = FindoraInputHelper.getTrimmedText(tilArea);

        boolean valid = true;
        if (!ValidationUtils.hasMinLength(newName, 2)) {
            tilName.setError(getString(R.string.err_name_short));
            valid = false;
        } else {
            FindoraInputHelper.clearError(tilName);
        }
        if (ValidationUtils.isNotEmpty(newPhone) && !ValidationUtils.isValidPhone(newPhone)) {
            tilPhone.setError(getString(R.string.err_phone_invalid));
            valid = false;
        } else {
            FindoraInputHelper.clearError(tilPhone);
        }
        if (!valid) {
            return;
        }

        currentUser.setFullName(newName);
        currentUser.setPhoneNumber(newPhone);
        currentUser.setLocationArea(newArea);

        loadingDialog.show(getString(R.string.loading_saving_profile));

        if (photoRemoved) {
            currentUser.setProfileImageUrl("");
            persistUser();
        } else if (selectedBitmap != null && storageManager.isUsingFirebase()) {
            storageManager.uploadProfileImage(currentUser.getUserId(), selectedBitmap, uploadResult -> {
                if (uploadResult.isSuccess() && uploadResult.getData() != null) {
                    currentUser.setProfileImageUrl(uploadResult.getData());
                }
                persistUser();
            });
        } else {
            executor.execute(() -> {
                if (selectedBitmap != null) {
                    currentUser.setProfileImageUrl(ImageUtils.bitmapToBase64(selectedBitmap));
                }
                persistUser();
            });
        }
    }

    private void persistUser() {
        executor.execute(() -> {
            dao.updateUser(currentUser);
            sessionManager.saveUserSession(currentUser);
            firestoreManager.syncUserProfile(currentUser, res ->
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        loadingDialog.dismiss();
                        setResult(RESULT_OK);
                        new FindoraAlertDialog.Builder(this)
                                .setTitle(getString(R.string.dialog_edit_profile_title))
                                .setMessage(getString(R.string.profile_updated_msg))
                                .setIcon(R.drawable.ic_check_circle, R.color.findora_success, R.drawable.bg_icon_circle_blue)
                                .setPositiveButton(getString(R.string.dialog_ok), this::finish)
                                .setCancelable(false)
                                .show();
                    }));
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
