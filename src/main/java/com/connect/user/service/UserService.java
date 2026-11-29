package com.connect.user.service;

import com.connect.user.dto.request.CreateUserRequest;
import com.connect.user.dto.request.LoginRequest;
import com.connect.user.dto.request.UpdateUserRequest;
import com.connect.user.dto.response.AuthResponse;
import com.connect.user.dto.response.UserResponse;

public interface UserService {

    /** Registers an account and returns its public profile. */
    UserResponse register(CreateUserRequest request);

    /** Verifies credentials and starts a new session. */
    AuthResponse login(LoginRequest request);

    /** Revokes the supplied session. */
    void logout(String accessToken);

    /** Retrieves the public profile for an account. */
    UserResponse getProfile(long userId);

    UserResponse updateProfile(long userId, UpdateUserRequest request);
}
