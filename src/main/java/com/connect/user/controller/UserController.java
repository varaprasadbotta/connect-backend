package com.connect.user.controller;

import java.net.URI;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.connect.common.auth.CurrentUser;
import com.connect.user.dto.request.CreateUserRequest;
import com.connect.user.dto.request.LoginRequest;
import com.connect.user.dto.request.UpdateUserRequest;
import com.connect.user.dto.response.AuthResponse;
import com.connect.user.dto.response.UserResponse;
import com.connect.user.service.AccessTokenService;
import com.connect.user.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1")
public class UserController {

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    /** Registers a user and points the client to the new public profile. */
    @PostMapping(path = "/auth/register", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<UserResponse> register(@Valid @RequestBody CreateUserRequest request) {
        UserResponse user = users.register(request);
        return ResponseEntity.created(URI.create("/api/v1/users/" + user.id())).body(user);
    }

    /** Returns a bearer credential and prevents HTTP caches from storing it. */
    @PostMapping(path = "/auth/login", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(users.login(request));
    }

    /** Ends the session identified by the bearer credential in the authorization header. */
    @PostMapping("/auth/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        users.logout(AccessTokenService.bearerToken(authorization));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping(path = "/users/me", consumes = MediaType.APPLICATION_JSON_VALUE)
    public UserResponse updateProfile(@CurrentUser long userId, @Valid @RequestBody UpdateUserRequest request) {
        return users.updateProfile(userId, request);
    }

    /** Returns the public profile linked from the registration response. */
    @GetMapping(path = "/users/{userId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public UserResponse getProfile(@PathVariable @Positive long userId) {
        return users.getProfile(userId);
    }
}
