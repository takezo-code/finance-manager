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

        @NotBlank(message = "{validation.required}")
        @Size(max = 60, message = "{validation.max-length}")
        String name,

        @NotNull(message = "{validation.required}")
        @Positive(message = "{validation.positive}")
        @Digits(integer = 17, fraction = 2, message = "{validation.decimal-places}")
        BigDecimal targetAmount,

        @NotNull(message = "{validation.required-date}")
        LocalDate deadline,

        @NotNull(message = "{validation.required}")
        Long accountId
) {
}
