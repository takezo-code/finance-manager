package com.portfolio.finance.category.dto;

import com.portfolio.finance.category.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Payload sent by the client to create or update a category. */
public record CategoryRequest(

        @NotBlank(message = "{validation.required}")
        @Size(max = 60, message = "{validation.max-length}")
        String name,

        @NotNull(message = "{validation.required-category-type}")
        CategoryType type
) {
}
