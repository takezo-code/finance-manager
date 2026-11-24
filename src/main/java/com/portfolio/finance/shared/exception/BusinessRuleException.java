package com.portfolio.finance.shared.exception;

/** Thrown when an operation violates a business rule. Mapped to HTTP 409. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
