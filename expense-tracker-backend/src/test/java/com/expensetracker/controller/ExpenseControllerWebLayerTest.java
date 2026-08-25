package com.expensetracker.controller;

import com.expensetracker.dto.ExpenseListResponse;
import com.expensetracker.dto.ExpenseResponse;
import com.expensetracker.dto.SearchResponse;
import com.expensetracker.exception.ExpenseNotFoundException;
import com.expensetracker.service.ExpenseService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * HTTP-layer tests: real request dispatch through Spring MVC -- JSON
 * (de)serialization, {@code @Valid}, and
 * {@link com.expensetracker.exception.GlobalExceptionHandler} all run for
 * real -- with {@link ExpenseService} mocked out via {@code @WebMvcTest}, so
 * no real database is loaded.
 *
 * <p>This exists specifically to cover what {@link ExpenseControllerTest}
 * (a pure Mockito unit test that calls controller methods directly, no
 * Spring context) cannot: a direct method call never goes through Spring's
 * dispatch pipeline, so it can't prove validation actually rejects a bad
 * payload or that a thrown exception actually gets mapped to the right
 * response by the {@code @RestControllerAdvice}.
 */
@WebMvcTest(ExpenseController.class)
class ExpenseControllerWebLayerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ExpenseService expenseService;

    @Test
    void postExpense_withValidPayload_returnsCreatedWithData() throws Exception {
        ExpenseResponse serviceResponse = new ExpenseResponse(1L, 250L, "Groceries", Instant.now());
        when(expenseService.addExpense(any())).thenReturn(serviceResponse);

        mockMvc.perform(post("/expense")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("amount", 250, "remark", "Groceries"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.amount").value(250))
                .andExpect(jsonPath("$.data.remark").value("Groceries"))
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    void postExpense_withNullAmount_isRejectedByValidationBeforeReachingService() throws Exception {
        mockMvc.perform(post("/expense")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("remark", "Groceries"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.errors[0]").value("amount: amount is required"));

        verifyNoInteractions(expenseService);
    }

    @Test
    void postExpense_withBlankRemark_isRejectedByValidationBeforeReachingService() throws Exception {
        mockMvc.perform(post("/expense")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("amount", 100, "remark", ""))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value("remark: remark is required"));

        verifyNoInteractions(expenseService);
    }

    @Test
    void postExpense_withAmountAboveLimit_isRejectedByValidationBeforeReachingService() throws Exception {
        mockMvc.perform(post("/expense")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("amount", 10001, "remark", "Rent"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value("amount: amount must not exceed 10000"));

        verifyNoInteractions(expenseService);
    }

    @Test
    void putExpense_withValidPayload_returnsOkWithData() throws Exception {
        ExpenseResponse serviceResponse = new ExpenseResponse(1L, 400L, "Updated rent", Instant.now());
        when(expenseService.updateExpense(any(), any())).thenReturn(serviceResponse);

        mockMvc.perform(put("/expense/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("id", 1, "amount", 400, "remark", "Updated rent", "createdAt", Instant.now()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.amount").value(400))
                .andExpect(jsonPath("$.data.remark").value("Updated rent"))
                .andExpect(jsonPath("$.errors").doesNotExist());
    }

    @Test
    void putExpense_withAmountAboveLimit_isRejectedByValidationBeforeReachingService() throws Exception {
        mockMvc.perform(put("/expense/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("id", 1, "amount", 10001, "remark", "Rent"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value("amount: amount must not exceed 10000"));

        verifyNoInteractions(expenseService);
    }

    @Test
    void putExpense_withUnknownId_returnsNotFoundThroughExceptionHandler() throws Exception {
        when(expenseService.updateExpense(any(), any())).thenThrow(new ExpenseNotFoundException(999999L));

        mockMvc.perform(put("/expense/{id}", 999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("id", 999999, "amount", 100, "remark", "Rent"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errors[0]").value("Expense not found with id: 999999"));
    }

    @Test
    void getExpenses_returnsServiceResultAsIsWithoutEnvelope() throws Exception {
        SearchResponse<ExpenseResponse> search = new SearchResponse<>(
                List.of(new ExpenseResponse(1L, 300L, "Rent", Instant.now())), 1, 1, 0);
        when(expenseService.getExpenses(0, 10)).thenReturn(new ExpenseListResponse(300L, search));

        mockMvc.perform(get("/expenses").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(300))
                .andExpect(jsonPath("$.expenses.items[0].remark").value("Rent"))
                .andExpect(jsonPath("$.expenses.currentPage").value(0));
    }

    @Test
    void deleteExpense_withKnownId_returnsOkWithSuccessMessage() throws Exception {
        mockMvc.perform(delete("/expense/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Expense deleted successfully"))
                .andExpect(jsonPath("$.errors").doesNotExist());

        verify(expenseService).deleteExpense(1L);
    }

    @Test
    void deleteExpense_withUnknownId_returnsNotFoundThroughExceptionHandler() throws Exception {
        doThrow(new ExpenseNotFoundException(999999L)).when(expenseService).deleteExpense(999999L);

        mockMvc.perform(delete("/expense/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.data").doesNotExist())
                .andExpect(jsonPath("$.errors[0]").value("Expense not found with id: 999999"));
    }

    @Test
    void getExpenses_withUnexpectedServiceFailure_returnsServerErrorThroughCatchAllHandler() throws Exception {
        when(expenseService.getExpenses(anyInt(), anyInt())).thenThrow(new IllegalStateException("db exploded"));

        mockMvc.perform(get("/expenses"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.errors[0]").value("Something went wrong. Please try again."));
    }
}
