package com.portfolio.finance.category.dto;

import com.portfolio.finance.category.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Payload sent by the client to create or update a category. */
public record CategoryRequest(

        @NotBlank(message = "is required")
        @Size(max = 60, message = "must have at most 60 characters")
        String name,

        @NotNull(message = "is required (INCOME or EXPENSE)")
        CategoryType type
) {
}
