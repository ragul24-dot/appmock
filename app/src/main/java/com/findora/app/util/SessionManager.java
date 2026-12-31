package com.findora.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;

import com.findora.app.model.User;

/**
 * Manages persisted user session and onboarding state via private SharedPreferences.
 */
public final class SessionManager {

    private static final String PREF_NAME = "findora_session_prefs";

    private static final String KEY_LOGGED_IN = "is_logged_in";
    private static final String KEY_ONBOARDING_DONE = "onboarding_done";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_LOCATION = "location_area";
    private static final String KEY_ROLE = "role";
    private static final String KEY_PROFILE_IMAGE = "profile_image_url";
    private static final String KEY_VERIFIED = "verified";

    private final SharedPreferences prefs;

    public SessionManager(@NonNull Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveUserSession(@NonNull User user) {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_USER_ID, ValidationUtils.safeTrim(user.getUserId()))
                .putString(KEY_FULL_NAME, ValidationUtils.safeTrim(user.getFullName()))
                .putString(KEY_EMAIL, ValidationUtils.safeTrim(user.getEmail()))
                .putString(KEY_PHONE, ValidationUtils.safeTrim(user.getPhoneNumber()))
                .putString(KEY_LOCATION, ValidationUtils.safeTrim(user.getLocationArea()))
                .putString(KEY_ROLE, ValidationUtils.isNotEmpty(user.getRole()) ? user.getRole() : User.ROLE_USER)
                .putString(KEY_PROFILE_IMAGE, ValidationUtils.safeTrim(user.getProfileImageUrl()))
                .putBoolean(KEY_VERIFIED, user.isVerified())
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false) && !getUserId().isEmpty();
    }

    @NonNull
    public User getCurrentUser() {
        User user = new User();
        user.setUserId(getUserId());
        user.setFullName(getUserName());
        user.setEmail(getUserEmail());
        user.setPhoneNumber(getUserPhone());
        user.setLocationArea(getUserLocation());
        user.setRole(getUserRole());
        user.setProfileImageUrl(prefs.getString(KEY_PROFILE_IMAGE, ""));
        user.setVerified(prefs.getBoolean(KEY_VERIFIED, false));
        return user;
    }

    @NonNull
    public String getUserId() {
        return nonNull(prefs.getString(KEY_USER_ID, ""));
    }

    @NonNull
    public String getUserName() {
        return nonNull(prefs.getString(KEY_FULL_NAME, ""));
    }

    @NonNull
    public String getUserEmail() {
        return nonNull(prefs.getString(KEY_EMAIL, ""));
    }

    @NonNull
    public String getUserPhone() {
        return nonNull(prefs.getString(KEY_PHONE, ""));
    }

    @NonNull
    public String getUserLocation() {
        return nonNull(prefs.getString(KEY_LOCATION, ""));
    }

    @NonNull
    public String getUserRole() {
        String role = prefs.getString(KEY_ROLE, User.ROLE_USER);
        return ValidationUtils.isNotEmpty(role) ? role : User.ROLE_USER;
    }

    public boolean isOnboardingCompleted() {
        return prefs.getBoolean(KEY_ONBOARDING_DONE, false);
    }

    public void setOnboardingCompleted(boolean completed) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, completed).apply();
    }

    public void logout() {
        boolean onboardingDone = isOnboardingCompleted();
        prefs.edit()
                .clear()
                .putBoolean(KEY_ONBOARDING_DONE, onboardingDone)
                .apply();
    }

    @NonNull
    private String nonNull(String value) {
        return value == null ? "" : value;
    }
}
