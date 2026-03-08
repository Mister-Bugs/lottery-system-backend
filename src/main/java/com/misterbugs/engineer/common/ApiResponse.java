package com.misterbugs.engineer.common;

import java.time.Instant;

public record ApiResponse<T>(
        boolean success,
        String code,
        String message,
        T data,
        String timestamp
) {
    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, ErrorCode.OK.name(), message, data, Instant.now().toString());
    }

    public static <T> ApiResponse<T> fail(ErrorCode code, String message, T data) {
        return new ApiResponse<>(false, code.name(), message, data, Instant.now().toString());
    }
}
