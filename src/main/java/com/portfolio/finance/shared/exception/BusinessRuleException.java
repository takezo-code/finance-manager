package com.portfolio.finance.shared.exception;

/**
 * Thrown when an operation violates a business rule. Mapped to HTTP 409.
 *
 * Example: new BusinessRuleException("account.has-transactions", account.getName())
 */
public class BusinessRuleException extends LocalizedException {

    public BusinessRuleException(String code, Object... args) {
        super(code, args);
    }
}
