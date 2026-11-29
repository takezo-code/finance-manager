package com.portfolio.finance.report;

import com.portfolio.finance.category.CategoryType;

import java.math.BigDecimal;

/**
 * Sum of one category's transactions in a period, calculated by the database (see ReportRepository).
 *
 * Like AccountTotals, this is a projection: the shape of a query row, not an entity.
 */
public record CategoryTotal(Long categoryId, String categoryName, CategoryType type, BigDecimal total) {
}
