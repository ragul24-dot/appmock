package com.findora.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.findora.app.MainActivity;
import com.findora.app.R;
import com.findora.app.data.db.FindoraDao;
import com.findora.app.data.firebase.FirebaseAuthManager;
import com.findora.app.data.firebase.FirestoreManager;
import com.findora.app.data.repository.OperationResult;
import com.findora.app.model.Notification;
import com.findora.app.model.User;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.common.FindoraInputHelper;
import com.findora.app.ui.common.FindoraLoadingDialog;
import com.findora.app.util.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Registration screen validating full name, email, phone number, and password before saving new users.
 */
public class RegisterActivity extends AppCompatActivity {

    private final ExecutorService authExecutor = Executors.newSingleThreadExecutor();

    private TextInputLayout tilFullName;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPhone;
    private TextInputLayout tilPassword;
    private TextInputLayout tilConfirmPassword;

    private TextInputEditText etFullName;
    private TextInputEditText etEmail;
    private TextInputEditText etPhone;
    private TextInputEditText etPassword;
    private TextInputEditText etConfirmPassword;

    private FindoraLoadingDialog loadingDialog;
    private FirebaseAuthManager authManager;
    private FirestoreManager firestoreManager;
    private FindoraDao localDao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        View root = findViewById(R.id.registerRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tilFullName = findViewById(R.id.tilFullName);
        tilEmail = findViewById(R.id.tilRegEmail);
        tilPhone = findViewById(R.id.tilPhone);
        tilPassword = findViewById(R.id.tilRegPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etRegEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        loadingDialog = new FindoraLoadingDialog(this);
        authManager = new FirebaseAuthManager(getApplicationContext());
        firestoreManager = new FirestoreManager(getApplicationContext());
        localDao = new FindoraDao(getApplicationContext());

        clearErrorOnType(etFullName, tilFullName);
        clearErrorOnType(etEmail, tilEmail);
        clearErrorOnType(etPhone, tilPhone);
        clearErrorOnType(etPassword, tilPassword);
        clearErrorOnType(etConfirmPassword, tilConfirmPassword);

        if (etConfirmPassword != null) {
            etConfirmPassword.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    attemptRegister();
                    return true;
                }
                return false;
            });
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnGoToLogin).setOnClickListener(v -> finish());
        findViewById(R.id.btnRegister).setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String fullName = FindoraInputHelper.getTrimmedText(tilFullName);
        String email = FindoraInputHelper.getTrimmedText(tilEmail);
        String phone = FindoraInputHelper.getTrimmedText(tilPhone);
        String password = getRawText(etPassword);
        String confirmPassword = getRawText(etConfirmPassword);

        boolean valid = true;

        if (!ValidationUtils.isNotEmpty(fullName)) {
            tilFullName.setError(getString(R.string.err_name_required));
            valid = false;
        } else if (!ValidationUtils.hasMinLength(fullName, 2)) {
            tilFullName.setError(getString(R.string.err_name_short));
            valid = false;
        } else {
            FindoraInputHelper.clearError(tilFullName);
        }

        if (!ValidationUtils.isNotEmpty(email)) {
            tilEmail.setError(getString(R.string.err_email_required));
            valid = false;
        } else if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.err_email_invalid));
            valid = false;
        } else {
            FindoraInputHelper.clearError(tilEmail);
        }

        if (!ValidationUtils.isNotEmpty(phone)) {
            tilPhone.setError(getString(R.string.err_phone_required));
            valid = false;
        } else if (!ValidationUtils.isValidPhone(phone)) {
            tilPhone.setError(getString(R.string.err_phone_invalid));
            valid = false;
        } else {
            FindoraInputHelper.clearError(tilPhone);
        }

        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.err_password_required));
            valid = false;
        } else if (!ValidationUtils.isValidPassword(password)) {
            tilPassword.setError(getString(R.string.err_password_short));
            valid = false;
        } else {
            FindoraInputHelper.clearError(tilPassword);
        }

        if (!ValidationUtils.passwordsMatch(password, confirmPassword)) {
            tilConfirmPassword.setError(getString(R.string.err_confirm_password_mismatch));
            valid = false;
        } else {
            FindoraInputHelper.clearError(tilConfirmPassword);
        }

        if (!valid) {
            return;
        }

        loadingDialog.show(getString(R.string.loading_creating_account));
        if (authManager.isUsingFirebase()) {
            authManager.register(fullName, email, phone, password, this::onRegistered);
        } else {
            authExecutor.execute(() ->
                    authManager.register(fullName, email, phone, password, result ->
                            runOnUiThread(() -> onRegistered(result))));
        }
    }

    private void onRegistered(OperationResult<User> result) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (!result.isSuccess() || result.getData() == null) {
            loadingDialog.dismiss();
            FindoraAlertDialog.showWarning(
                    this,
                    getString(R.string.dialog_register_failed),
                    result.getMessage()
            );
            return;
        }

        User newUser = result.getData();
        // Save a welcome notification locally and sync profile to Firestore if configured.
        authExecutor.execute(() -> {
            if (!authManager.isUsingFirebase()) {
                localDao.insertNotification(new Notification(
                        "notif_" + UUID.randomUUID().toString().substring(0, 8),
                        newUser.getUserId(),
                        "",
                        "Welcome to Findora",
                        "Hi " + newUser.getFullName() + ", your account is ready. Report or search lost items anytime.",
                        Notification.TYPE_SYSTEM,
                        false,
                        System.currentTimeMillis()
                ));
            }
            firestoreManager.syncUserProfile(newUser, syncResult ->
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        loadingDialog.dismiss();
                        Intent intent = new Intent(this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }));
        });
    }

    private String getRawText(TextInputEditText editText) {
        return editText != null && editText.getText() != null
                ? editText.getText().toString()
                : "";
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
        authExecutor.shutdown();
        if (loadingDialog != null) {
            loadingDialog.dismiss();
        }
        super.onDestroy();
    }
}
