package com.portfolio.finance.transaction.dto;

import com.portfolio.finance.category.CategoryType;
import io.swagger.v3.oas.annotations.Parameter;

import java.time.LocalDate;

/**
 * Optional filters for listing transactions, read from the query string:
 * GET /api/transactions?accountId=1&type=EXPENSE&from=2026-11-01&to=2026-11-30
 *
 * Spring builds this record from the request parameters automatically.
 * Any field left out is null and simply not applied.
 */
public record TransactionFilter(

        @Parameter(description = "Only transactions of this account")
        Long accountId,

        @Parameter(description = "Only transactions of this category")
        Long categoryId,

        @Parameter(description = "INCOME or EXPENSE")
        CategoryType type,

        @Parameter(description = "From this date, inclusive (yyyy-MM-dd)")
        LocalDate from,

        @Parameter(description = "Up to this date, inclusive (yyyy-MM-dd)")
        LocalDate to
) {
}
