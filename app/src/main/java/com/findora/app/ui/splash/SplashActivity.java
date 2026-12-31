package com.findora.app.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.findora.app.MainActivity;
import com.findora.app.R;
import com.findora.app.data.db.DemoDataSeeder;
import com.findora.app.data.firebase.FirebaseConfig;
import com.findora.app.ui.auth.LoginActivity;
import com.findora.app.util.SessionManager;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Branded Findora splash screen that seeds demo data and routes based on session state.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long MIN_SPLASH_DURATION_MS = 1600L;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ExecutorService initExecutor = Executors.newSingleThreadExecutor();

    private boolean delayElapsed = false;
    private boolean dataReady = false;
    private boolean navigated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        View root = findViewById(R.id.splashRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        animateBrandEntrance();

        TextView statusView = findViewById(R.id.tvSplashStatus);
        boolean cloudEnabled = FirebaseConfig.isFirebaseAvailable(getApplicationContext());
        statusView.setText(cloudEnabled ? R.string.splash_mode_cloud : R.string.splash_mode_demo);

        // Prepare local SQLite demo data in background while splash animates.
        initExecutor.execute(() -> {
            DemoDataSeeder.seedIfNeeded(getApplicationContext());
            mainHandler.post(() -> {
                dataReady = true;
                tryNavigateNext();
            });
        });

        mainHandler.postDelayed(() -> {
            delayElapsed = true;
            tryNavigateNext();
        }, MIN_SPLASH_DURATION_MS);
    }

    private void animateBrandEntrance() {
        View logoContainer = findViewById(R.id.logoContainer);
        logoContainer.setAlpha(0f);
        logoContainer.setScaleX(0.92f);
        logoContainer.setScaleY(0.92f);
        logoContainer.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(650L)
                .start();
    }

    private void tryNavigateNext() {
        if (navigated || !delayElapsed || !dataReady || isFinishing() || isDestroyed()) {
            return;
        }
        navigated = true;

        SessionManager sessionManager = new SessionManager(getApplicationContext());
        Class<?> destination = sessionManager.isLoggedIn()
                ? MainActivity.class
                : LoginActivity.class;

        Intent intent = new Intent(this, destination);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        mainHandler.removeCallbacksAndMessages(null);
        initExecutor.shutdown();
        super.onDestroy();
    }
}
