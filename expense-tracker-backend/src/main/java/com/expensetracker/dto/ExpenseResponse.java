package com.expensetracker.dto;

import com.expensetracker.entity.Expense;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.Instant;

/**
 * Representation of a single expense returned to clients. Immutable.
 */
@Getter
@RequiredArgsConstructor
public class ExpenseResponse {

    private final Long id;
    private final Long amount;
    private final String remark;
    private final Instant createdAt;

    public static ExpenseResponse from(Expense expense) {
        return new ExpenseResponse(expense.getId(), expense.getAmount(), expense.getRemark(), expense.getCreatedAt());
    }
}
