package com.connect.common.exception;

import com.connect.common.response.ErrorResponse.FieldError;

public class RequestValidationException extends RuntimeException {

    private final FieldError fieldError;

    public RequestValidationException(String field, String message) {
        super(message);
        fieldError = new FieldError(field, message);
    }

    public FieldError getFieldError() {
        return fieldError;
    }
}
