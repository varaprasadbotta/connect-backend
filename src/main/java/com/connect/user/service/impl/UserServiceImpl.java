package com.connect.user.service.impl;

import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.connect.common.exception.AuthenticationException;
import com.connect.common.exception.DuplicateResourceException;
import com.connect.common.exception.RequestValidationException;
import com.connect.common.exception.ResourceNotFoundException;
import com.connect.user.dto.request.CreateUserRequest;
import com.connect.user.dto.request.LoginRequest;
import com.connect.user.dto.request.UpdateUserRequest;
import com.connect.user.dto.response.AuthResponse;
import com.connect.user.dto.response.UserResponse;
import com.connect.user.entity.User;
import com.connect.user.mapper.UserMapper;
import com.connect.user.repository.UserRepository;
import com.connect.user.service.AccessTokenService;
import com.connect.user.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository users;
    private final AccessTokenService accessTokens;
    private final PasswordEncoder passwordEncoder;
    private final Clock clock;
    private final String dummyPasswordHash;

    public UserServiceImpl(UserRepository users, AccessTokenService accessTokens, PasswordEncoder passwordEncoder,
            Clock clock) {
        this.users = users;
        this.accessTokens = accessTokens;
        this.passwordEncoder = passwordEncoder;
        this.clock = clock;
        this.dummyPasswordHash = passwordEncoder.encode("dummy-password-for-unknown-accounts");
    }

    /** Hashes the password and lets the database arbitrate concurrent registrations. */
    @Override
    public UserResponse register(CreateUserRequest request) {
        User user = new User(request.username().toLowerCase(Locale.ROOT), request.email(),
                passwordEncoder.encode(request.password()), request.displayName(),
                clock.instant().truncatedTo(ChronoUnit.MICROS));
        try {
            return UserMapper.toResponse(users.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            if (isUniqueConstraintViolation(exception)) {
                throw new DuplicateResourceException("Username or email is already registered.");
            }
            throw exception;
        }
    }

    /** Performs equivalent password verification for unknown emails and known accounts. */
    @Override
    public AuthResponse login(LoginRequest request) {
        User user = users.findByEmail(request.email()).orElse(null);
        String storedHash = user == null ? dummyPasswordHash : user.getPasswordHash();
        if (!passwordEncoder.matches(request.password(), storedHash) || user == null) {
            throw AuthenticationException.invalidCredentials();
        }

        AccessTokenService.IssuedToken token = accessTokens.issue(user);
        return new AuthResponse(token.value(), "Bearer", token.expiresIn(), UserMapper.toResponse(user));
    }

    /** Ends the specific session presented by the caller. */
    @Override
    public void logout(String accessToken) {
        accessTokens.revoke(accessToken);
    }

    /** Resolves a public profile without exposing its email or password hash. */
    @Override
    public UserResponse getProfile(long userId) {
        return users.findById(userId)
                .map(UserMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    @Override
    @Transactional
    public UserResponse updateProfile(long userId, UpdateUserRequest request) {
        if (!request.hasDisplayName() && !request.hasBio()) {
            throw new RequestValidationException("body", "Provide a display name or bio to update.");
        }
        if (request.hasDisplayName() && request.displayName() == null) {
            throw new RequestValidationException("displayName", "Display name is required when provided.");
        }
        User user = users.findById(userId).orElseThrow(AuthenticationException::unauthenticated);
        if (request.hasDisplayName()) {
            user.changeDisplayName(request.displayName());
        }
        if (request.hasBio()) {
            user.changeBio(request.bio());
        }
        return UserMapper.toResponse(user);
    }

    /** Maps only unique-key conflicts to an account-already-exists response. */
    private static boolean isUniqueConstraintViolation(DataIntegrityViolationException exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation) {
                return violation.getKind() == ConstraintKind.UNIQUE;
            }
        }
        return false;
    }
}
