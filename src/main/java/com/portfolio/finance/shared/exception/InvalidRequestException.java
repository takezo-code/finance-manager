package com.portfolio.finance.shared.exception;

/**
 * Thrown when the request is well-formed but its values do not make sense together
 * (e.g. a date range where "from" is after "to"). Mapped to HTTP 400.
 */
public class InvalidRequestException extends LocalizedException {

    public InvalidRequestException(String code, Object... args) {
        super(code, args);
    }
}
