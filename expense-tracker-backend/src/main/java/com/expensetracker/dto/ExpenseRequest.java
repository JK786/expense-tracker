package com.expensetracker.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for POST /expense. Mutable with a no-args constructor so
 * Jackson can bind it from the incoming JSON.
 */
@Getter
@Setter
@NoArgsConstructor
public class ExpenseRequest {

    public static final long MAX_AMOUNT = 10_000L;

    @NotNull(message = "amount is required")
    @Positive(message = "amount must be greater than 0")
    @Max(value = MAX_AMOUNT, message = "amount must not exceed " + MAX_AMOUNT)
    private Long amount;

    @NotBlank(message = "remark is required")
    private String remark;
}
