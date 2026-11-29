package com.connect.social.entity;

import java.time.Instant;

import com.connect.user.entity.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "follows")
public class Follow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "follower_id", updatable = false)
    private User follower;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "followed_id", updatable = false)
    private User followed;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Follow() {
    }

    public Follow(User follower, User followed, Instant createdAt) {
        this.follower = follower;
        this.followed = followed;
        this.createdAt = createdAt;
    }

    public User getFollower() {
        return follower;
    }

    public User getFollowed() {
        return followed;
    }
}
