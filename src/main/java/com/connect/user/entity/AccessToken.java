package com.connect.user.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Persists an expiring session identified by a digest of its bearer token. */
@Entity
@Table(name = "access_tokens")
public class AccessToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @Column(nullable = false, length = 64, updatable = false)
    private String tokenDigest;

    @Column(nullable = false, updatable = false)
    private Instant expiresAt;

    protected AccessToken() {
    }

    /** Associates a credential digest and expiry with its account. */
    public AccessToken(User user, String tokenDigest, Instant expiresAt) {
        this.user = user;
        this.tokenDigest = tokenDigest;
        this.expiresAt = expiresAt;
    }
}
