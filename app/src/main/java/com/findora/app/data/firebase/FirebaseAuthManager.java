package com.findora.app.data.firebase;

import android.content.Context;

import androidx.annotation.NonNull;

import com.findora.app.data.db.FindoraDao;
import com.findora.app.data.repository.OperationResult;
import com.findora.app.model.User;
import com.findora.app.util.SessionManager;
import com.findora.app.util.ValidationUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.UUID;

/**
 * Firebase Authentication wrapper that falls back seamlessly to local SQLite auth when unconfigured.
 */
public final class FirebaseAuthManager {

    public interface AuthCallback {
        void onComplete(@NonNull OperationResult<User> result);
    }

    private final Context appContext;
    private final FindoraDao localDao;
    private final SessionManager sessionManager;
    private final boolean useFirebase;

    public FirebaseAuthManager(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
        this.localDao = new FindoraDao(appContext);
        this.sessionManager = new SessionManager(appContext);
        this.useFirebase = FirebaseConfig.isFirebaseAvailable(appContext);
    }

    public boolean isUsingFirebase() {
        return useFirebase;
    }

    public void signIn(@NonNull String email, @NonNull String password, @NonNull AuthCallback callback) {
        String normalizedEmail = ValidationUtils.safeTrim(email).toLowerCase();
        if (!ValidationUtils.isValidEmail(normalizedEmail)) {
            callback.onComplete(OperationResult.error("Please enter a valid email address."));
            return;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            callback.onComplete(OperationResult.error("Password must be at least 6 characters."));
            return;
        }

        if (useFirebase) {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            auth.signInWithEmailAndPassword(normalizedEmail, password)
                    .addOnSuccessListener(result -> {
                        FirebaseUser fbUser = result.getUser();
                        if (fbUser == null) {
                            callback.onComplete(OperationResult.error("Authentication failed."));
                            return;
                        }
                        User user = new User(
                                fbUser.getUid(),
                                fbUser.getDisplayName() != null ? fbUser.getDisplayName() : normalizedEmail,
                                fbUser.getEmail() != null ? fbUser.getEmail() : normalizedEmail,
                                fbUser.getPhoneNumber() != null ? fbUser.getPhoneNumber() : "",
                                fbUser.getPhotoUrl() != null ? fbUser.getPhotoUrl().toString() : "",
                                "",
                                User.ROLE_USER,
                                System.currentTimeMillis(),
                                fbUser.isEmailVerified()
                        );
                        sessionManager.saveUserSession(user);
                        callback.onComplete(OperationResult.ok(user, "Signed in with Firebase."));
                    })
                    .addOnFailureListener(e ->
                            callback.onComplete(OperationResult.error(
                                    e.getMessage() != null ? e.getMessage() : "Unable to sign in."
                            )));
        } else {
            User localUser = localDao.authenticateUser(normalizedEmail, password);
            if (localUser == null) {
                callback.onComplete(OperationResult.error("Invalid email or password (SQLite demo mode)."));
                return;
            }
            sessionManager.saveUserSession(localUser);
            callback.onComplete(OperationResult.ok(localUser, "Signed in (SQLite demo mode)."));
        }
    }

    public void register(
            @NonNull String fullName,
            @NonNull String email,
            @NonNull String phone,
            @NonNull String password,
            @NonNull AuthCallback callback
    ) {
        String cleanName = ValidationUtils.safeTrim(fullName);
        String normalizedEmail = ValidationUtils.safeTrim(email).toLowerCase();
        String cleanPhone = ValidationUtils.safeTrim(phone);

        if (!ValidationUtils.isNotEmpty(cleanName)) {
            callback.onComplete(OperationResult.error("Please enter your full name."));
            return;
        }
        if (!ValidationUtils.isValidEmail(normalizedEmail)) {
            callback.onComplete(OperationResult.error("Please enter a valid email address."));
            return;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            callback.onComplete(OperationResult.error("Password must be at least 6 characters."));
            return;
        }

        if (useFirebase) {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            auth.createUserWithEmailAndPassword(normalizedEmail, password)
                    .addOnSuccessListener(result -> {
                        FirebaseUser fbUser = result.getUser();
                        if (fbUser == null) {
                            callback.onComplete(OperationResult.error("Registration failed."));
                            return;
                        }
                        User user = new User(
                                fbUser.getUid(), cleanName, normalizedEmail, cleanPhone,
                                "", "", User.ROLE_USER, System.currentTimeMillis(), false
                        );
                        sessionManager.saveUserSession(user);
                        callback.onComplete(OperationResult.ok(user, "Account created with Firebase."));
                    })
                    .addOnFailureListener(e ->
                            callback.onComplete(OperationResult.error(
                                    e.getMessage() != null ? e.getMessage() : "Unable to create account."
                            )));
        } else {
            if (localDao.getUserByEmail(normalizedEmail) != null) {
                callback.onComplete(OperationResult.error("An account with this email already exists."));
                return;
            }
            User user = new User(
                    "user_" + UUID.randomUUID().toString().substring(0, 8),
                    cleanName, normalizedEmail, cleanPhone,
                    "", "", User.ROLE_USER, System.currentTimeMillis(), false
            );
            long rowId = localDao.insertUser(user, password);
            if (rowId == -1L) {
                callback.onComplete(OperationResult.error("Failed to create account."));
                return;
            }
            sessionManager.saveUserSession(user);
            callback.onComplete(OperationResult.ok(user, "Account created (SQLite demo mode)."));
        }
    }

    public void signOut() {
        if (useFirebase) {
            FirebaseAuth.getInstance().signOut();
        }
        sessionManager.logout();
    }
}
