package com.portfolio.finance.transaction;

import com.portfolio.finance.category.CategoryType;
import com.portfolio.finance.transaction.dto.TransactionFilter;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

/**
 * Builds the WHERE clause of the transaction list from the optional filters.
 *
 * A Specification is one piece of a WHERE condition. They are combined with and(),
 * so only the filters the client actually sent become part of the SQL:
 *
 *   no filters          → SELECT ... FROM transactions
 *   ?type=EXPENSE       → ... WHERE category.type = 'EXPENSE'
 *   ?accountId=1&from=… → ... WHERE account_id = 1 AND occurred_on >= ...
 *
 * The alternative would be one repository method per combination
 * (findByAccountIdAndTypeAndDateBetween...), which explodes quickly.
 */
final class TransactionSpecifications {

    private TransactionSpecifications() {
    }

    static Specification<Transaction> matching(TransactionFilter filter) {
        Specification<Transaction> spec = Specification.unrestricted();

        if (filter.accountId() != null) {
            spec = spec.and(hasAccount(filter.accountId()));
        }
        if (filter.categoryId() != null) {
            spec = spec.and(hasCategory(filter.categoryId()));
        }
        if (filter.type() != null) {
            spec = spec.and(hasType(filter.type()));
        }
        if (filter.from() != null) {
            spec = spec.and(onOrAfter(filter.from()));
        }
        if (filter.to() != null) {
            spec = spec.and(onOrBefore(filter.to()));
        }
        return spec;
    }

    private static Specification<Transaction> hasAccount(Long accountId) {
        return (root, query, cb) -> cb.equal(root.get("account").get("id"), accountId);
    }

    private static Specification<Transaction> hasCategory(Long categoryId) {
        return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
    }

    private static Specification<Transaction> hasType(CategoryType type) {
        return (root, query, cb) -> cb.equal(root.get("category").get("type"), type);
    }

    private static Specification<Transaction> onOrAfter(LocalDate from) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("date"), from);
    }

    private static Specification<Transaction> onOrBefore(LocalDate to) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("date"), to);
    }
}
