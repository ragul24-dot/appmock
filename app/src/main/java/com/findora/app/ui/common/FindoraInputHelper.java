package com.findora.app.ui.common;

import android.text.Editable;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.textfield.TextInputLayout;

/**
 * Utility helpers for reading and validating reusable Findora input fields.
 */
public final class FindoraInputHelper {

    private FindoraInputHelper() {
    }

    @NonNull
    public static String getTrimmedText(@Nullable TextInputLayout inputLayout) {
        if (inputLayout == null) {
            return "";
        }
        EditText editText = inputLayout.getEditText();
        if (editText == null) {
            return "";
        }
        Editable editable = editText.getText();
        return editable == null ? "" : editable.toString().trim();
    }

    public static void clearError(@Nullable TextInputLayout inputLayout) {
        if (inputLayout != null) {
            inputLayout.setError(null);
            inputLayout.setErrorEnabled(false);
        }
    }

    public static boolean requireNonEmpty(@NonNull TextInputLayout inputLayout, @NonNull String errorMessage) {
        String value = getTrimmedText(inputLayout);
        if (isBlank(value)) {
            inputLayout.setError(errorMessage);
            inputLayout.setErrorEnabled(true);
            return false;
        }
        clearError(inputLayout);
        return true;
    }

    public static boolean isBlank(@Nullable String text) {
        return text == null || text.trim().isEmpty();
    }
}
