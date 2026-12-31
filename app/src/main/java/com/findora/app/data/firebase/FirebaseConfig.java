package com.findora.app.data.firebase;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

/**
 * Central Firebase configuration and graceful SQLite demo-mode detector.
 */
public final class FirebaseConfig {

    public static final String COLLECTION_USERS = "users";
    public static final String COLLECTION_LOST_ITEMS = "lost_items";
    public static final String COLLECTION_FOUND_ITEMS = "found_items";
    public static final String COLLECTION_NOTIFICATIONS = "notifications";

    public static final String STORAGE_REPORTS_PATH = "reports/";
    public static final String STORAGE_PROFILES_PATH = "profiles/";

    public static final String MODE_FIREBASE = "FIREBASE";
    public static final String MODE_SQLITE_DEMO = "SQLITE_DEMO";

    private static volatile boolean initializedChecked = false;
    private static volatile boolean firebaseAvailable = false;

    private FirebaseConfig() {
    }

    /**
     * Checks safely whether Firebase is configured via google-services.json.
     * Never throws when configuration is missing; returns false to stay in SQLite demo mode.
     */
    public static boolean isFirebaseAvailable(@NonNull Context context) {
        if (!initializedChecked) {
            synchronized (FirebaseConfig.class) {
                if (!initializedChecked) {
                    try {
                        Context appContext = context.getApplicationContext();
                        if (!FirebaseApp.getApps(appContext).isEmpty()) {
                            firebaseAvailable = true;
                        } else {
                            FirebaseOptions options = FirebaseOptions.fromResource(appContext);
                            if (options != null && hasValidProjectId(options.getProjectId())) {
                                FirebaseApp.initializeApp(appContext, options);
                                firebaseAvailable = true;
                            } else {
                                firebaseAvailable = false;
                            }
                        }
                    } catch (Throwable ignored) {
                        firebaseAvailable = false;
                    }
                    initializedChecked = true;
                }
            }
        }
        return firebaseAvailable;
    }

    @NonNull
    public static String getActiveBackendMode(@NonNull Context context) {
        return isFirebaseAvailable(context) ? MODE_FIREBASE : MODE_SQLITE_DEMO;
    }

    public static boolean hasValidProjectId(String projectId) {
        return projectId != null
                && !projectId.trim().isEmpty()
                && !projectId.contains("REPLACE_WITH");
    }
}
