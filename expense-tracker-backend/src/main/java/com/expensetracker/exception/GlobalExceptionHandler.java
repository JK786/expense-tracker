package com.expensetracker.exception;

import com.expensetracker.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Maps handled exceptions onto the same {@link ApiResponse} envelope used by
 * {@code ExpenseController}'s success responses, so every POST /expense and
 * DELETE /expense/{id} outcome — success or failure, expected or not — has
 * the same shape: {@code data} populated on success, {@code errors}
 * populated on failure.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Triggered by @Valid failures on POST /expense (e.g. null amount, blank remark).
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        return ResponseEntity.badRequest().body(ApiResponse.error(errors));
    }

    // Triggered by DELETE /expense/{id} for an id that doesn't exist.
    @ExceptionHandler(ExpenseNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(ExpenseNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(ex.getMessage()));
    }

    // Catch-all: anything not covered above (e.g. bad pagination params, a
    // datasource error) still comes back in the same envelope instead of
    // Spring Boot's default error page. The real exception is logged
    // server-side; only a generic message goes to the client so we don't
    // leak internal details.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex) {
        log.error("Unhandled exception while processing request", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Something went wrong. Please try again."));
    }
}
