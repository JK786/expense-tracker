package com.expensetracker.controller;

import com.expensetracker.dto.ApiResponse;
import com.expensetracker.dto.ExpenseListResponse;
import com.expensetracker.dto.ExpenseRequest;
import com.expensetracker.dto.ExpenseResponse;
import com.expensetracker.dto.ExpenseUpdateRequest;
import com.expensetracker.dto.SearchResponse;
import com.expensetracker.service.ExpenseService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pure unit tests: {@link ExpenseService} is mocked and controller methods
 * are called directly (no HTTP, no Spring context). This checks that the
 * controller maps a service result onto the right status code and body.
 *
 * <p>What this does NOT cover: {@code @Valid} triggering on {@link ExpenseRequest}
 * and {@link com.expensetracker.exception.GlobalExceptionHandler} being invoked —
 * both only happen through Spring's real request-dispatch pipeline, which a
 * direct method call bypasses. Those are unit-tested separately in
 * {@code GlobalExceptionHandlerTest}.
 */
@ExtendWith(MockitoExtension.class)
class ExpenseControllerTest {

    @Mock
    private ExpenseService expenseService;

    @InjectMocks
    private ExpenseController expenseController;

    @Test
    void addExpense_returnsCreatedWithServiceResponseWrappedAsData() {
        ExpenseRequest request = new ExpenseRequest();
        request.setAmount(250L);
        request.setRemark("Groceries");

        ExpenseResponse serviceResponse = new ExpenseResponse(1L, 250L, "Groceries", Instant.now());
        when(expenseService.addExpense(request)).thenReturn(serviceResponse);

        ResponseEntity<ApiResponse<ExpenseResponse>> response = expenseController.addExpense(request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().getData()).isEqualTo(serviceResponse);
        assertThat(response.getBody().getErrors()).isNull();
    }

    @Test
    void getExpenses_returnsOkWithWhateverTheServiceBuilt() {
        SearchResponse<ExpenseResponse> search = new SearchResponse<>(List.of(), 0, 0, 0);
        ExpenseListResponse listResponse = new ExpenseListResponse(0L, search);
        when(expenseService.getExpenses(0, 10)).thenReturn(listResponse);

        ResponseEntity<ExpenseListResponse> response = expenseController.getExpenses(0, 10);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(listResponse);
    }

    @Test
    void updateExpense_returnsOkWithServiceResponseWrappedAsData() {
        ExpenseUpdateRequest request = new ExpenseUpdateRequest();
        request.setAmount(300L);
        request.setRemark("Rent");

        ExpenseResponse serviceResponse = new ExpenseResponse(1L, 300L, "Rent", Instant.now());
        when(expenseService.updateExpense(1L, request)).thenReturn(serviceResponse);

        ResponseEntity<ApiResponse<ExpenseResponse>> response = expenseController.updateExpense(1L, request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getData()).isEqualTo(serviceResponse);
        assertThat(response.getBody().getErrors()).isNull();
    }

    @Test
    void deleteExpense_delegatesToServiceAndReturnsOkWithSuccessMessage() {
        ResponseEntity<ApiResponse<String>> response = expenseController.deleteExpense(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getData()).isEqualTo("Expense deleted successfully");
        assertThat(response.getBody().getErrors()).isNull();
        verify(expenseService).deleteExpense(1L);
    }
}
