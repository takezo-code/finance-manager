package com.portfolio.finance.account.dto;

import com.portfolio.finance.account.AccountType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Payload sent by the client to create or update an account.
 *
 * initialBalance may be negative (e.g. a checking account that starts in overdraft).
 * @Digits matches the NUMERIC(19,2) column: at most 17 integer digits and 2 decimals,
 * so 10.555 is rejected instead of being silently rounded.
 */
public record AccountRequest(

        @NotBlank(message = "is required")
        @Size(max = 60, message = "must have at most 60 characters")
        String name,

        @NotNull(message = "is required (CHECKING, SAVINGS or WALLET)")
        AccountType type,

        @NotNull(message = "is required")
        @Digits(integer = 17, fraction = 2, message = "must have at most 2 decimal places")
        BigDecimal initialBalance
) {
}
