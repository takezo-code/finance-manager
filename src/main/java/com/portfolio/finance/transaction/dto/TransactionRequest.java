package com.portfolio.finance.transaction.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Payload to create or update a transaction.
 *
 * There is no "type" field on purpose: income or expense comes from the category (ADR 004).
 * The amount is always positive; an expense of R$ 50 is sent as 50, not -50.
 * Account and category are referenced by id.
 */
public record TransactionRequest(

        @NotBlank(message = "is required")
        @Size(max = 120, message = "must have at most 120 characters")
        String description,

        @NotNull(message = "is required")
        @Positive(message = "must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "must have at most 2 decimal places")
        BigDecimal amount,

        @NotNull(message = "is required (yyyy-MM-dd)")
        LocalDate date,

        @NotNull(message = "is required")
        Long accountId,

        @NotNull(message = "is required")
        Long categoryId
) {
}
