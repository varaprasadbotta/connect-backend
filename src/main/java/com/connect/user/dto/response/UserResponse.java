package com.connect.user.dto.response;

import java.time.Instant;

/** Exposes the public profile fields shared by registration, login, and profile lookup. */
public record UserResponse(Long id, String username, String displayName, String bio, Instant createdAt) {
}
