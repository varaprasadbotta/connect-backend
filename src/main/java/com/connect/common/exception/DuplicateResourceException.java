package com.connect.common.exception;

/** Signals a conflict with an existing resource. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
