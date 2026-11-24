package com.portfolio.finance.goal.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Payload to create or update a goal.
 *
 * The deadline is not required to be in the future: updating the name of an overdue goal
 * must still work. A past deadline simply makes the goal OVERDUE (or COMPLETED).
 */
public record GoalRequest(

        @NotBlank(message = "is required")
        @Size(max = 60, message = "must have at most 60 characters")
        String name,

        @NotNull(message = "is required")
        @Positive(message = "must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "must have at most 2 decimal places")
        BigDecimal targetAmount,

        @NotNull(message = "is required (yyyy-MM-dd)")
        LocalDate deadline,

        @NotNull(message = "is required")
        Long accountId
) {
}
