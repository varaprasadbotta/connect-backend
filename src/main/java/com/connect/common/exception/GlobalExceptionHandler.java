package com.connect.common.exception;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.connect.common.response.ErrorResponse;
import com.connect.common.response.ErrorResponse.FieldError;
import com.connect.media.service.UnsupportedUploadException;

import tools.jackson.core.JacksonException;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.DatabindException;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /** Uses a generic message for credentials and advertises Bearer for protected resources. */
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException exception) {
        var response = ResponseEntity.status(HttpStatus.UNAUTHORIZED);
        if ("UNAUTHENTICATED".equals(exception.getCode())) {
            response.header(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        return response.body(new ErrorResponse(exception.getCode(), exception.getMessage()));
    }

    /** Reports account conflicts without exposing database constraint details. */
    @ExceptionHandler(DuplicateResourceException.class)
    ResponseEntity<ErrorResponse> handleDuplicate(DuplicateResourceException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("USER_ALREADY_EXISTS", exception.getMessage()));
    }

    @ExceptionHandler(RequestValidationException.class)
    ResponseEntity<ErrorResponse> handleInvalidInput(RequestValidationException exception) {
        return ResponseEntity.badRequest().body(validationError(List.of(exception.getFieldError())));
    }

    @ExceptionHandler(ForbiddenException.class)
    ResponseEntity<ErrorResponse> handleForbidden(ForbiddenException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse("FORBIDDEN", exception.getMessage()));
    }

    @ExceptionHandler(UnsupportedUploadException.class)
    ResponseEntity<ErrorResponse> handleUnsupportedUpload(UnsupportedUploadException exception) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(new ErrorResponse("UNSUPPORTED_MEDIA_TYPE", exception.getMessage()));
    }

    /** Converts a missing resource into a stable API error. */
    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("NOT_FOUND", exception.getMessage()));
    }

    /** Reports field names and validation messages without echoing submitted data. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<FieldError> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldError(error.getField(), error.getDefaultMessage()))
                .toList();
        return handleExceptionInternal(exception, validationError(errors), headers, status, request);
    }

    /** Reports invalid path and query values without returning the values themselves. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (exception.isForReturnValue()) {
            return super.handleHandlerMethodValidationException(exception, headers, status, request);
        }
        List<FieldError> errors = exception.getParameterValidationResults().stream()
                .flatMap(result -> {
                    if (result instanceof ParameterErrors parameterErrors && parameterErrors.hasFieldErrors()) {
                        return parameterErrors.getFieldErrors().stream()
                                .map(error -> new FieldError(error.getField(), error.getDefaultMessage()));
                    }
                    return result.getResolvableErrors().stream()
                            .map(error -> new FieldError(result.getMethodParameter().getParameterName(),
                                    error.getDefaultMessage()));
                })
                .toList();
        return handleExceptionInternal(exception, validationError(errors), headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (!exception.contains(StreamReadException.class)
                && exception.getCause() instanceof DatabindException mismatch) {
            var field = mismatch.getPath().stream().map(JacksonException.Reference::getPropertyName)
                    .filter(Objects::nonNull).findFirst();
            if (field.isPresent()) {
                var error = validationError(List.of(new FieldError(field.get(), "Value has an invalid type.")));
                return handleExceptionInternal(exception, error, headers, status, request);
            }
        }
        return super.handleHttpMessageNotReadable(exception, headers, status, request);
    }

    /** Treats a path or query value of the wrong type as a validation failure. */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException exception,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (exception instanceof MethodArgumentTypeMismatchException argument) {
            ErrorResponse body = validationError(List.of(new FieldError(argument.getName(), "Value has an invalid type.")));
            return handleExceptionInternal(exception, body, headers, status, request);
        }
        return super.handleTypeMismatch(exception, headers, status, request);
    }

    /** Gives MVC errors the same safe response shape while preserving their status and headers. */
    @Override
    protected ResponseEntity<Object> createResponseEntity(Object body, HttpHeaders headers, HttpStatusCode status,
            WebRequest request) {
        Object response = body instanceof ErrorResponse ? body : switch (status.value()) {
            case 400 -> new ErrorResponse("INVALID_REQUEST", "The request body is missing or invalid.");
            case 404 -> new ErrorResponse("NOT_FOUND", "Resource not found.");
            case 413 -> new ErrorResponse("PAYLOAD_TOO_LARGE", "The upload exceeds the allowed size.");
            case 415 -> new ErrorResponse("UNSUPPORTED_MEDIA_TYPE", "The request content type is unsupported.");
            default -> new ErrorResponse("HTTP_" + status.value(), "The request could not be completed.");
        };
        return super.createResponseEntity(response, headers, status, request);
    }

    private static ErrorResponse validationError(List<FieldError> errors) {
        return new ErrorResponse("VALIDATION_FAILED", "One or more fields are invalid.", errors);
    }
}
