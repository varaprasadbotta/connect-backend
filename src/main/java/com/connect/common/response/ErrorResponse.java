package com.connect.common.response;

import java.util.List;

/** Defines the JSON error shape without including rejected values or exception details. */
public record ErrorResponse(String code, String message, List<FieldError> fieldErrors) {

    public ErrorResponse(String code, String message) {
        this(code, message, List.of());
    }

    public record FieldError(String field, String message) {
    }
}
