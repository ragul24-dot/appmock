package com.findora.app.ui.common;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.findora.app.R;
import com.google.android.material.button.MaterialButton;

/**
 * Reusable rounded Material alert dialog styled for Findora.
 */
public final class FindoraAlertDialog {

    private FindoraAlertDialog() {
    }

    public static final class Builder {
        private final Activity activity;
        private CharSequence title = "";
        private CharSequence message = "";
        private CharSequence positiveText;
        private CharSequence negativeText;
        private @DrawableRes int iconRes = R.drawable.ic_check_circle;
        private @ColorRes int iconTintRes = R.color.findora_primary;
        private @DrawableRes int iconBgRes = R.drawable.bg_icon_circle_purple;
        private Runnable onPositive;
        private Runnable onNegative;
        private boolean cancelable = true;
        private boolean isDestructive = false;

        public Builder(@NonNull Activity activity) {
            this.activity = activity;
            this.positiveText = activity.getString(R.string.dialog_ok);
        }

        public Builder setTitle(@NonNull CharSequence title) {
            this.title = title;
            return this;
        }

        public Builder setMessage(@NonNull CharSequence message) {
            this.message = message;
            return this;
        }

        public Builder setIcon(@DrawableRes int iconRes, @ColorRes int iconTintRes, @DrawableRes int iconBgRes) {
            this.iconRes = iconRes;
            this.iconTintRes = iconTintRes;
            this.iconBgRes = iconBgRes;
            return this;
        }

        public Builder setPositiveButton(@NonNull CharSequence text, @Nullable Runnable listener) {
            this.positiveText = text;
            this.onPositive = listener;
            return this;
        }

        public Builder setNegativeButton(@NonNull CharSequence text, @Nullable Runnable listener) {
            this.negativeText = text;
            this.onNegative = listener;
            return this;
        }

        public Builder setDestructive(boolean destructive) {
            this.isDestructive = destructive;
            return this;
        }

        public Builder setCancelable(boolean cancelable) {
            this.cancelable = cancelable;
            return this;
        }

        public void show() {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            View view = LayoutInflater.from(activity).inflate(R.layout.dialog_findora_alert, null);

            FrameLayout iconContainer = view.findViewById(R.id.dialogIconContainer);
            ImageView iconView = view.findViewById(R.id.ivDialogIcon);
            TextView titleView = view.findViewById(R.id.tvDialogTitle);
            TextView messageView = view.findViewById(R.id.tvDialogMessage);
            MaterialButton positiveButton = view.findViewById(R.id.btnDialogPositive);
            MaterialButton negativeButton = view.findViewById(R.id.btnDialogNegative);

            iconContainer.setBackgroundResource(iconBgRes);
            iconView.setImageResource(iconRes);
            iconView.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(activity, iconTintRes)));
            titleView.setText(title);
            messageView.setText(message);

            positiveButton.setText(positiveText);
            if (isDestructive) {
                positiveButton.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(activity, R.color.findora_danger)));
            }
            positiveButton.setOnClickListener(v -> {
                dialog.dismiss();
                if (onPositive != null) {
                    onPositive.run();
                }
            });

            if (negativeText != null && negativeText.length() > 0) {
                negativeButton.setVisibility(View.VISIBLE);
                negativeButton.setText(negativeText);
                negativeButton.setOnClickListener(v -> {
                    dialog.dismiss();
                    if (onNegative != null) {
                        onNegative.run();
                    }
                });
            } else {
                negativeButton.setVisibility(View.GONE);
            }

            dialog.setContentView(view);
            dialog.setCancelable(cancelable);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
            dialog.show();
        }
    }

    public static void showInfo(@NonNull Activity activity, @NonNull CharSequence title, @NonNull CharSequence message) {
        new Builder(activity)
                .setTitle(title)
                .setMessage(message)
                .setIcon(R.drawable.ic_check_circle, R.color.findora_accent_blue_strong, R.drawable.bg_icon_circle_blue)
                .setPositiveButton(activity.getString(R.string.dialog_ok), null)
                .show();
    }

    public static void showWarning(@NonNull Activity activity, @NonNull CharSequence title, @NonNull CharSequence message) {
        new Builder(activity)
                .setTitle(title)
                .setMessage(message)
                .setIcon(R.drawable.ic_warning, R.color.findora_warning, R.drawable.bg_icon_circle_purple)
                .setPositiveButton(activity.getString(R.string.dialog_ok), null)
                .show();
    }
}
