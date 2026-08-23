package com.expensetracker.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Response body for GET /expenses: the running total across ALL expenses
 * (not just the current page) plus the paginated list itself.
 */
@Getter
@RequiredArgsConstructor
public class ExpenseListResponse {

    private final long total;
    private final SearchResponse<ExpenseResponse> expenses;
}
