package com.portfolio.finance.account.dto;

import com.portfolio.finance.account.Account;
import com.portfolio.finance.account.AccountTotals;
import com.portfolio.finance.account.AccountType;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * What the API returns for an account.
 *
 * currentBalance is calculated, never stored: initialBalance + income - expenses (ADR 005).
 */
public record AccountResponse(
        Long id,
        String name,
        AccountType type,
        BigDecimal initialBalance,
        BigDecimal currentBalance,
        Instant createdAt
) {

    public static AccountResponse from(Account account, AccountTotals totals) {
        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getType(),
                account.getInitialBalance(),
                account.getInitialBalance().add(totals.net()),
                account.getCreatedAt()
        );
    }
}
