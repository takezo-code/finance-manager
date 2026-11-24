package com.portfolio.finance.account;

import java.math.BigDecimal;

/**
 * Sum of an account's transactions, calculated by the database (see AccountRepository).
 *
 * This is a "projection": not an entity, just the shape of a query result.
 * SUM() returns null when there is nothing to sum, so nulls become zero here.
 */
public record AccountTotals(Long accountId, BigDecimal income, BigDecimal expense) {

    public AccountTotals {
        income = (income == null) ? BigDecimal.ZERO : income;
        expense = (expense == null) ? BigDecimal.ZERO : expense;
    }

    public static AccountTotals none(Long accountId) {
        return new AccountTotals(accountId, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    /** How much the transactions changed the balance: income minus expenses. */
    public BigDecimal net() {
        return income.subtract(expense);
    }
}
