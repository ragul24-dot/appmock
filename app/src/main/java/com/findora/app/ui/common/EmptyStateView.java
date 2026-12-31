package com.findora.app.ui.common;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.findora.app.R;
import com.google.android.material.button.MaterialButton;

/**
 * Reusable empty-state view component for lists, searches, and saved screens.
 */
public class EmptyStateView extends LinearLayout {

    private final ImageView iconView;
    private final TextView titleView;
    private final TextView messageView;
    private final MaterialButton actionButton;

    public EmptyStateView(@NonNull Context context) {
        this(context, null);
    }

    public EmptyStateView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public EmptyStateView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.view_empty_state, this, true);
        iconView = findViewById(R.id.ivEmptyIcon);
        titleView = findViewById(R.id.tvEmptyTitle);
        messageView = findViewById(R.id.tvEmptyMessage);
        actionButton = findViewById(R.id.btnEmptyAction);
    }

    public void setIcon(@DrawableRes int iconRes) {
        iconView.setImageResource(iconRes);
    }

    public void setTitle(@NonNull CharSequence title) {
        titleView.setText(title);
    }

    public void setMessage(@NonNull CharSequence message) {
        messageView.setText(message);
    }

    public void setAction(@Nullable CharSequence label, @Nullable OnClickListener listener) {
        if (label == null || label.length() == 0) {
            actionButton.setVisibility(View.GONE);
            actionButton.setOnClickListener(null);
        } else {
            actionButton.setVisibility(View.VISIBLE);
            actionButton.setText(label);
            actionButton.setOnClickListener(listener);
        }
    }
}
