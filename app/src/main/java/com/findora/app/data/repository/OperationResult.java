package com.findora.app.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Typed outcome wrapper for database and repository operations.
 */
public final class OperationResult<T> {

    private final boolean success;
    private final boolean unauthorized;
    @Nullable
    private final T data;
    @NonNull
    private final String message;

    private OperationResult(boolean success, boolean unauthorized, @Nullable T data, @NonNull String message) {
        this.success = success;
        this.unauthorized = unauthorized;
        this.data = data;
        this.message = message;
    }

    public static <T> OperationResult<T> ok(@Nullable T data) {
        return new OperationResult<>(true, false, data, "");
    }

    public static <T> OperationResult<T> ok(@Nullable T data, @NonNull String message) {
        return new OperationResult<>(true, false, data, message);
    }

    public static <T> OperationResult<T> error(@NonNull String message) {
        return new OperationResult<>(false, false, null, message);
    }

    public static <T> OperationResult<T> unauthorized(@NonNull String message) {
        return new OperationResult<>(false, true, null, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isUnauthorized() {
        return unauthorized;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @NonNull
    public String getMessage() {
        return message;
    }
}
