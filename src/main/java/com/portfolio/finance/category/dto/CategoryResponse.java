package com.portfolio.finance.category.dto;

import com.portfolio.finance.category.Category;
import com.portfolio.finance.category.CategoryType;

import java.time.Instant;

/** What the API returns. Decouples the API contract from the JPA entity. */
public record CategoryResponse(Long id, String name, CategoryType type, Instant createdAt) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getType(),
                category.getCreatedAt()
        );
    }
}
