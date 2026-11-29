package com.connect.interaction.entity;

import java.time.Instant;

import com.connect.post.entity.Post;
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
@Table(name = "bookmarks")
public class Bookmark {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", updatable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "post_id", updatable = false)
    private Post post;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Bookmark() {
    }

    public Bookmark(User user, Post post, Instant createdAt) {
        this.user = user;
        this.post = post;
        this.createdAt = createdAt;
    }

    public Post getPost() {
        return post;
    }
}
