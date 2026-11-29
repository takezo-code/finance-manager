package com.portfolio.finance.shared.exception;

import java.util.Locale;

/**
 * Thrown when a requested resource does not exist. Mapped to HTTP 404.
 *
 * new ResourceNotFoundException("Account", 9) becomes, depending on the client's language:
 * "Account with id 9 not found" or "Conta com id 9 não encontrada".
 * The resource name is translated too, through the code "resource.account".
 */
public class ResourceNotFoundException extends LocalizedException {

    public ResourceNotFoundException(String resource, Long id) {
        // The id goes as text: MessageFormat would print 1234 as "1,234" in English and "1.234" in Portuguese.
        super("error.not-found", translatable("resource." + resource.toLowerCase(Locale.ROOT)), String.valueOf(id));
    }
}
