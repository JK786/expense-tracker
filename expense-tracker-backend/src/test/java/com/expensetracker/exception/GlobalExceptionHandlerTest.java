package com.expensetracker.exception;

import com.expensetracker.dto.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Pure unit tests for the exception -> {@link ApiResponse} mapping, calling
 * the handler methods directly. This is what actually verifies the
 * validation-failure and not-found-failure JSON shapes — the equivalent
 * checks can't be done through {@link ExpenseControllerTest} since that
 * bypasses Spring's dispatch pipeline entirely.
 */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleValidation_returnsBadRequestWithFieldErrorsList() {
        FieldError fieldError = new FieldError("expenseRequest", "amount", "amount is required");
        BindingResult bindingResult = mock(BindingResult.class);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);

        ResponseEntity<ApiResponse<Void>> response = handler.handleValidation(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().getData()).isNull();
        assertThat(response.getBody().getErrors()).containsExactly("amount: amount is required");
    }

    @Test
    void handleNotFound_returnsNotFoundWithMessageInErrorsList() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleNotFound(new ExpenseNotFoundException(999L));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().getErrors()).containsExactly("Expense not found with id: 999");
    }

    @Test
    void handleUnexpected_returnsServerErrorWithGenericMessageOnly() {
        ResponseEntity<ApiResponse<Void>> response = handler.handleUnexpected(new RuntimeException("db exploded"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().getErrors()).containsExactly("Something went wrong. Please try again.");
        // the real exception message must not leak to the client
        assertThat(response.getBody().getErrors().toString()).doesNotContain("db exploded");
    }
}
