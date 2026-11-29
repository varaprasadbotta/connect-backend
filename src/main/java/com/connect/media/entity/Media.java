package com.connect.media.entity;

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
@Table(name = "media")
public class Media {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploader_id", updatable = false)
    private User uploader;

    @Column(nullable = false, length = 20, updatable = false)
    private String contentType;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Media() {
    }

    public Media(User uploader, String contentType, Instant createdAt) {
        this.uploader = uploader;
        this.contentType = contentType;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public User getUploader() {
        return uploader;
    }

    public String getContentType() {
        return contentType;
    }
}
