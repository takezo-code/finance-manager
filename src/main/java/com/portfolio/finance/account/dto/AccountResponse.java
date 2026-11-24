package com.portfolio.finance.account.dto;

import com.portfolio.finance.account.Account;
import com.portfolio.finance.account.AccountType;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * What the API returns for an account.
 * TODO (once Transaction exists): add currentBalance = initialBalance + income - expenses.
 */
public record AccountResponse(Long id, String name, AccountType type, BigDecimal initialBalance, Instant createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getType(),
                account.getInitialBalance(),
                account.getCreatedAt()
        );
    }
}
