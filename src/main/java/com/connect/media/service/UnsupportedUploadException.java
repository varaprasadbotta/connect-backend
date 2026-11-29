package com.connect.media.service;

public class UnsupportedUploadException extends RuntimeException {

    public UnsupportedUploadException() {
        super("Upload a valid JPEG, PNG, or WebP image.");
    }
}
