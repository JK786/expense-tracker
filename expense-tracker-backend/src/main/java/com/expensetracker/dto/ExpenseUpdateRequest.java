package com.expensetracker.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Request body for PUT /expense/{id}. Deliberately mirrors {@link ExpenseResponse}'s
 * shape (the exact object the client already holds from GET /expenses), per spec.
 *
 * <p>Only {@code amount} and {@code remark} are actually applied by the
 * service: {@code id} is taken from the path (the path variable is the
 * source of truth, this field is not used to look up the record), and
 * {@code createdAt} is immutable once an expense is created.
 */
@Getter
@Setter
@NoArgsConstructor
public class ExpenseUpdateRequest {

    private Long id;

    @NotNull(message = "amount is required")
    @Positive(message = "amount must be greater than 0")
    @Max(value = ExpenseRequest.MAX_AMOUNT, message = "amount must not exceed " + ExpenseRequest.MAX_AMOUNT)
    private Long amount;

    @NotBlank(message = "remark is required")
    private String remark;

    private Instant createdAt;
}
