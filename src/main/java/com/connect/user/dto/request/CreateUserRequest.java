package com.connect.user.dto.request;

import java.util.Locale;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Validates registration input before the account and password hash are stored. */
public record CreateUserRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_]{3,30}") String username,
        @NotBlank @Email @Size(max = 254) String email,
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) @NotBlank @Size(min = 8, max = 64) String password,
        @NotBlank @Size(max = 80) String displayName) {

    /** Allows harmless surrounding whitespace on email and display name only. */
    public CreateUserRequest {
        email = email == null ? null : email.strip().toLowerCase(Locale.ROOT);
        displayName = displayName == null ? null : displayName.strip();
    }

    @Override
    public String toString() {
        return "CreateUserRequest[redacted]";
    }
}
