package com.qadam.exception;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;

/** One exception type for every "expected" error: the status and a machine code travel to the frontend. */
public class ApiException extends RuntimeException {

    public record FieldError(String field, String code, String message) {
    }

    private final HttpStatus status;
    private final String code;
    private final List<FieldError> fieldErrors;
    private final Map<String, Object> extra;

    public ApiException(HttpStatus status, String code, String message) {
        this(status, code, message, List.of(), Map.of());
    }

    private ApiException(HttpStatus status, String code, String message,
                         List<FieldError> fieldErrors, Map<String, Object> extra) {
        super(message);
        this.status = status;
        this.code = code;
        this.fieldErrors = fieldErrors;
        this.extra = extra;
    }

    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", message);
    }

    public static ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "BAD_REQUEST", message);
    }

    public static ApiException conflict(String code, String message) {
        return new ApiException(HttpStatus.CONFLICT, code, message);
    }

    public static ApiException forbidden(String code, String message) {
        return new ApiException(HttpStatus.FORBIDDEN, code, message);
    }

    public static ApiException unauthorized(String code, String message) {
        return new ApiException(HttpStatus.UNAUTHORIZED, code, message);
    }

    /** 400 with the name of the wrong field, so the form can show the message next to it. */
    public static ApiException invalidField(String field, String code, String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Validation failed",
                List.of(new FieldError(field, code, message)), Map.of());
    }

    /** 422: the test was submitted without answering every question. */
    public static ApiException incompleteAssessment(List<Long> missingQuestionIds) {
        return new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "INCOMPLETE_ASSESSMENT",
                "Please answer all questions", List.of(), Map.of("missingQuestionIds", missingQuestionIds));
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public List<FieldError> getFieldErrors() {
        return fieldErrors;
    }

    public Map<String, Object> getExtra() {
        return extra;
    }
}
