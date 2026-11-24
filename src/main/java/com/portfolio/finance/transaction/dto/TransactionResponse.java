package com.portfolio.finance.transaction.dto;

import com.portfolio.finance.category.CategoryType;
import com.portfolio.finance.transaction.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * What the API returns for a transaction.
 *
 * Account and category come as small { id, name } objects so the client can show
 * "Groceries · Main Checking" without making extra requests.
 */
public record TransactionResponse(
        Long id,
        String description,
        BigDecimal amount,
        LocalDate date,
        CategoryType type,
        Reference account,
        Reference category,
        Instant createdAt
) {

    /** A lightweight pointer to a related resource. */
    public record Reference(Long id, String name) {
    }

    public static TransactionResponse from(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getDate(),
                transaction.getType(),
                new Reference(transaction.getAccount().getId(), transaction.getAccount().getName()),
                new Reference(transaction.getCategory().getId(), transaction.getCategory().getName()),
                transaction.getCreatedAt()
        );
    }
}
