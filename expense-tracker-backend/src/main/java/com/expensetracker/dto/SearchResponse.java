package com.expensetracker.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;

/**
 * Generic paginated response wrapper.
 *
 * <p>Note on field naming: {@code pageNumber} is the total number of pages
 * available for the query, while {@code currentPage} is the (0-indexed) page
 * this response represents. They're kept as separate fields so the client
 * can render "Page {currentPage + 1} of {pageNumber}" without a second call.
 */
@Getter
@RequiredArgsConstructor
public class SearchResponse<T> {

    private final List<T> items;
    private final int pageNumber;
    private final long totalItems;
    private final int currentPage;
}
