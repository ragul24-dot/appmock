package com.findora.app.ui.common;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.findora.app.R;

/**
 * Reusable modal loading indicator matching the Findora design system.
 */
public final class FindoraLoadingDialog {

    private final Activity activity;
    private Dialog dialog;
    private TextView messageView;

    public FindoraLoadingDialog(@NonNull Activity activity) {
        this.activity = activity;
    }

    public void show(@Nullable CharSequence message) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (dialog == null) {
            dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            View content = LayoutInflater.from(activity).inflate(R.layout.view_loading_overlay, null);
            messageView = content.findViewById(R.id.tvLoadingMessage);
            dialog.setContentView(content);
            dialog.setCancelable(false);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            }
        }
        if (messageView != null) {
            messageView.setText(message != null ? message : activity.getString(R.string.loading_default));
        }
        if (!dialog.isShowing()) {
            dialog.show();
        }
    }

    public void updateMessage(@NonNull CharSequence message) {
        if (messageView != null) {
            messageView.setText(message);
        }
    }

    public void dismiss() {
        if (dialog != null && dialog.isShowing() && !activity.isFinishing() && !activity.isDestroyed()) {
            dialog.dismiss();
        }
    }

    public boolean isShowing() {
        return dialog != null && dialog.isShowing();
    }
}
