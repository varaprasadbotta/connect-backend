package com.connect.user.dto.response;

/** Returns the issued bearer token, its lifetime in seconds, and the public profile. */
public record AuthResponse(String accessToken, String tokenType, long expiresIn, UserResponse user) {

    @Override
    public String toString() {
        return "AuthResponse[redacted]";
    }
}
