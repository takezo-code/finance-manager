package com.portfolio.finance.shared.exception;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Converts exceptions into ProblemDetail responses (RFC 9457, formerly 7807):
 * { "type", "title", "status", "detail", "instance", ...extra properties }
 *
 * Extending ResponseEntityExceptionHandler makes Spring MVC's own errors
 * (malformed JSON, unsupported method, etc.) use the same format.
 *
 * Every text comes from messages*.properties, in the language of the request
 * (Accept-Language, see LocaleConfig). This class is the ONLY place where an error
 * becomes words: services throw codes, this class translates them.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private final MessageSource messages;

    public GlobalExceptionHandler(MessageSource messages) {
        this.messages = messages;
        // Lets Spring translate its own errors too, through "problemDetail.<exception class>" keys.
        setMessageSource(messages);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "problem.not-found.title", translate(ex));
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail handleBusinessRule(BusinessRuleException ex) {
        return problem(HttpStatus.CONFLICT, "problem.business-rule.title", translate(ex));
    }

    /**
     * Safety net: the database refused the change (foreign key or unique index).
     * Normally the services check the rules first and give a clearer message; this only
     * happens in race conditions (two requests at the same time). The SQL details are
     * not exposed to the client.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        return problem(HttpStatus.CONFLICT, "problem.data-conflict.title", message("problem.data-conflict.detail"));
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ProblemDetail handleInvalidRequest(InvalidRequestException ex) {
        return problem(HttpStatus.BAD_REQUEST, "problem.invalid-request.title", translate(ex));
    }

    /**
     * Bean Validation errors (@NotBlank, @Size...): returns the error for each field.
     * The field messages arrive already translated: Spring Boot interpolates "{validation.required}"
     * from messages*.properties in the request's language.
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }

        ProblemDetail problem = ex.getBody();
        problem.setTitle(message("problem.invalid-data.title"));
        problem.setDetail(message("problem.invalid-data.detail"));
        problem.setProperty("errors", errors);

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    /**
     * Unreadable body: malformed JSON or a value that cannot be converted.
     * For enums, tells the client which values are accepted instead of a generic message.
     */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        ProblemDetail problem = ProblemDetail.forStatus(status);
        problem.setTitle(message("problem.invalid-data.title"));

        if (ex.getCause() instanceof InvalidFormatException invalid && invalid.getTargetType().isEnum()) {
            String field = fieldPath(invalid);
            String accepted = Arrays.stream(invalid.getTargetType().getEnumConstants())
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
            problem.setDetail(message("problem.invalid-data.detail"));
            problem.setProperty("errors", Map.of(field, message("problem.enum-values", accepted)));
        } else {
            problem.setDetail(message("problem.malformed-json.detail"));
        }

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    private ProblemDetail problem(HttpStatus status, String titleCode, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(message(titleCode));
        return problem;
    }

    /** The exception's code and arguments, in the request's language. */
    private String translate(LocalizedException ex) {
        return message(ex.getCode(), ex.getArgs());
    }

    /** LocaleContextHolder holds the language Spring resolved for the current request. */
    private String message(String code, Object... args) {
        return messages.getMessage(code, args, LocaleContextHolder.getLocale());
    }

    private static String fieldPath(JacksonException ex) {
        return ex.getPath().stream()
                .map(JacksonException.Reference::getPropertyName)
                .filter(Objects::nonNull)
                .collect(Collectors.joining("."));
    }
}
