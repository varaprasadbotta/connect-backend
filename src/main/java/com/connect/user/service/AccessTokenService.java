package com.connect.user.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.connect.common.exception.AuthenticationException;
import com.connect.user.entity.AccessToken;
import com.connect.user.entity.User;
import com.connect.user.repository.AccessTokenRepository;

@Service
public class AccessTokenService {

    private static final Pattern BEARER_TOKEN = Pattern.compile("Bearer +([A-Za-z0-9_-]{43})",
            Pattern.CASE_INSENSITIVE);
    private static final int PURGE_BATCH_SIZE = 1_000;

    private final AccessTokenRepository accessTokens;
    private final Clock clock;
    private final long ttlSeconds;
    private final SecureRandom random = new SecureRandom();

    public AccessTokenService(AccessTokenRepository accessTokens, Clock clock,
            @Value("${connect.auth.token-ttl-seconds}") long ttlSeconds) {
        if (ttlSeconds < 1 || ttlSeconds > 86_400) {
            throw new IllegalArgumentException("connect.auth.token-ttl-seconds must be between 1 and 86400.");
        }
        this.accessTokens = accessTokens;
        this.clock = clock;
        this.ttlSeconds = ttlSeconds;
    }

    /** Issues a 256-bit credential and saves only its digest before returning it. */
    public IssuedToken issue(User user) {
        byte[] randomBytes = new byte[32];
        random.nextBytes(randomBytes);
        String value = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        accessTokens.save(new AccessToken(user, digest(value), clock.instant().plusSeconds(ttlSeconds)));
        return new IssuedToken(value, ttlSeconds);
    }

    public long authenticate(String authorization) {
        return accessTokens.findActiveUserId(digest(bearerToken(authorization)), clock.instant())
                .orElseThrow(AuthenticationException::unauthenticated);
    }

    public static String bearerToken(String authorization) {
        var matcher = BEARER_TOKEN.matcher(authorization == null ? "" : authorization);
        if (!matcher.matches()) {
            throw AuthenticationException.unauthenticated();
        }
        return matcher.group(1);
    }

    /** Deletes one active session and rejects invalid, expired, or already revoked credentials. */
    public void revoke(String token) {
        if (accessTokens.revokeActive(digest(token), clock.instant()) == 0) {
            throw AuthenticationException.unauthenticated();
        }
    }

    /** Reclaims old rows periodically while keeping each cleanup transaction bounded. */
    @Scheduled(fixedDelayString = "PT1M", initialDelayString = "PT1M")
    public void purgeExpired() {
        Instant cutoff = clock.instant();
        for (int batch = 0; batch < 10; batch++) {
            var ids = accessTokens.findExpiredIds(cutoff, PageRequest.ofSize(PURGE_BATCH_SIZE));
            if (!ids.isEmpty()) {
                accessTokens.deleteExpiredBatch(ids);
            }
            if (ids.size() < PURGE_BATCH_SIZE) {
                return;
            }
        }
    }

    /** Uses SHA-256 for lookup of uniformly random tokens. */
    private static String digest(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }

    public record IssuedToken(String value, long expiresIn) {

        @Override
        public String toString() {
            return "IssuedToken[redacted]";
        }
    }
}
