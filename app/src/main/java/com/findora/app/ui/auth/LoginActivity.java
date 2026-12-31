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
import com.findora.app.data.db.DemoDataSeeder;
import com.findora.app.data.firebase.FirebaseAuthManager;
import com.findora.app.data.firebase.FirebaseConfig;
import com.findora.app.data.repository.OperationResult;
import com.findora.app.model.User;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.common.FindoraInputHelper;
import com.findora.app.ui.common.FindoraLoadingDialog;
import com.findora.app.util.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Login screen with validation, forgot-password flow, Firebase/SQLite auth, and demo login.
 */
public class LoginActivity extends AppCompatActivity {

    private final ExecutorService authExecutor = Executors.newSingleThreadExecutor();

    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private FindoraLoadingDialog loadingDialog;
    private FirebaseAuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        View root = findViewById(R.id.loginRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        loadingDialog = new FindoraLoadingDialog(this);
        authManager = new FirebaseAuthManager(getApplicationContext());

        clearErrorOnType(etEmail, tilEmail);
        clearErrorOnType(etPassword, tilPassword);

        if (etPassword != null) {
            etPassword.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE) {
                    attemptLogin();
                    return true;
                }
                return false;
            });
        }

        findViewById(R.id.btnLogin).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.btnDemoLogin).setOnClickListener(v -> performDemoLogin());
        findViewById(R.id.btnForgotPassword).setOnClickListener(v -> handleForgotPassword());
        findViewById(R.id.btnGoToRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = FindoraInputHelper.getTrimmedText(tilEmail);
        String password = etPassword != null && etPassword.getText() != null
                ? etPassword.getText().toString()
                : "";

        boolean valid = true;
        if (!ValidationUtils.isNotEmpty(email)) {
            tilEmail.setError(getString(R.string.err_email_required));
            valid = false;
        } else if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.err_email_invalid));
            valid = false;
        } else {
            FindoraInputHelper.clearError(tilEmail);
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

        if (!valid) {
            return;
        }

        executeSignIn(email, password);
    }

    private void performDemoLogin() {
        if (etEmail != null) {
            etEmail.setText(DemoDataSeeder.DEMO_EMAIL);
        }
        if (etPassword != null) {
            etPassword.setText(DemoDataSeeder.DEMO_PASSWORD);
        }
        FindoraInputHelper.clearError(tilEmail);
        FindoraInputHelper.clearError(tilPassword);

        loadingDialog.show(getString(R.string.loading_signing_in));
        authExecutor.execute(() -> {
            DemoDataSeeder.seedIfNeeded(getApplicationContext());
            runOnUiThread(() -> executeSignIn(DemoDataSeeder.DEMO_EMAIL, DemoDataSeeder.DEMO_PASSWORD));
        });
    }

    private void executeSignIn(String email, String password) {
        if (!loadingDialog.isShowing()) {
            loadingDialog.show(getString(R.string.loading_signing_in));
        }
        if (authManager.isUsingFirebase()) {
            authManager.signIn(email, password, this::handleAuthResult);
        } else {
            authExecutor.execute(() -> {
                DemoDataSeeder.seedIfNeeded(getApplicationContext());
                authManager.signIn(email, password, result ->
                        runOnUiThread(() -> handleAuthResult(result)));
            });
        }
    }

    private void handleAuthResult(OperationResult<User> result) {
        if (isFinishing() || isDestroyed()) {
            return;
        }
        loadingDialog.dismiss();
        if (result.isSuccess()) {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            FindoraAlertDialog.showWarning(
                    this,
                    getString(R.string.dialog_login_failed),
                    result.getMessage()
            );
        }
    }

    private void handleForgotPassword() {
        String email = FindoraInputHelper.getTrimmedText(tilEmail);
        if (!ValidationUtils.isValidEmail(email)) {
            tilEmail.setError(getString(R.string.err_email_invalid));
            return;
        }
        FindoraInputHelper.clearError(tilEmail);

        if (FirebaseConfig.isFirebaseAvailable(getApplicationContext())) {
            loadingDialog.show(getString(R.string.loading_default));
            FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        loadingDialog.dismiss();
                        FindoraAlertDialog.showInfo(
                                this,
                                getString(R.string.dialog_forgot_title),
                                getString(R.string.dialog_forgot_firebase_message, email)
                        );
                    });
        } else {
            FindoraAlertDialog.showInfo(
                    this,
                    getString(R.string.dialog_forgot_title),
                    getString(R.string.dialog_forgot_demo_message)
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
        authExecutor.shutdown();
        if (loadingDialog != null) {
            loadingDialog.dismiss();
        }
        super.onDestroy();
    }
}
