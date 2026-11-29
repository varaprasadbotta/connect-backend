package com.connect.common.exception;

/** Carries a stable API code and a message that is safe to return to callers. */
public class AuthenticationException extends RuntimeException {

    private final String code;

    private AuthenticationException(String code, String message) {
        super(message);
        this.code = code;
    }

    /** Uses a shared response for unknown accounts and password mismatches. */
    public static AuthenticationException invalidCredentials() {
        return new AuthenticationException("INVALID_CREDENTIALS", "Email or password is incorrect.");
    }

    /** Uses a shared response for missing, expired, revoked, and malformed tokens. */
    public static AuthenticationException unauthenticated() {
        return new AuthenticationException("UNAUTHENTICATED", "A valid bearer token is required.");
    }

    public String getCode() {
        return code;
    }
}
