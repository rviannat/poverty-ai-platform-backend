package com.poverty.ai.dto;

import lombok.*;
import java.util.*;

// ── API Response Wrapper ───────────────────────────────────────────────────
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ApiResponseDTO<T> {
    private boolean success;
    private String message;
    private T data;
    private long timestamp;

    public static <T> ApiResponseDTO<T> ok(T data) {
        return ApiResponseDTO.<T>builder()
                .success(true).data(data).timestamp(System.currentTimeMillis()).build();
    }

    public static <T> ApiResponseDTO<T> ok(String message, T data) {
        return ApiResponseDTO.<T>builder()
                .success(true).message(message).data(data).timestamp(System.currentTimeMillis()).build();
    }

    public static <T> ApiResponseDTO<T> error(String message) {
        return ApiResponseDTO.<T>builder()
                .success(false).message(message).timestamp(System.currentTimeMillis()).build();
    }
}