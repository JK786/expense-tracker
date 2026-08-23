package com.expensetracker.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Unified response envelope for POST /expense and DELETE /expense/{id}.
 *
 * <p>Contract: {@code errors} is {@code null} when the call succeeded —
 * the payload is in {@code data}. When {@code errors} is non-null (and
 * non-empty), the call failed and {@code data} is null. Callers only need
 * to check one field ({@code errors}) to know which case they're in.
 */
@Getter
@RequiredArgsConstructor
public class ApiResponse<T> {

    private final T data;
    private final List<String> errors;

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data, null);
    }

    public static <T> ApiResponse<T> error(List<String> errors) {
        return new ApiResponse<>(null, errors);
    }

    public static <T> ApiResponse<T> error(String error) {
        return error(List.of(error));
    }
}
