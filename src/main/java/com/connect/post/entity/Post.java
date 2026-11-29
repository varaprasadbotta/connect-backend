package com.connect.post.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.hibernate.annotations.BatchSize;

import com.connect.hashtag.service.Hashtags;
import com.connect.media.entity.Media;

import com.connect.user.entity.User;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", updatable = false)
    private User author;

    @Column(nullable = false, length = 280)
    private String content;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant updatedAt;

    @ManyToMany
    @JoinTable(name = "post_media", joinColumns = @JoinColumn(name = "post_id"),
            inverseJoinColumns = @JoinColumn(name = "media_id"))
    @OrderColumn(name = "media_order")
    @BatchSize(size = 100)
    private List<Media> media = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "post_hashtags", joinColumns = @JoinColumn(name = "post_id"))
    @Column(name = "tag", nullable = false, length = 560)
    private Set<String> hashtags = new LinkedHashSet<>();

    protected Post() {
    }

    public Post(User author, String content, Instant createdAt, List<Media> media) {
        this.author = author;
        this.content = content;
        this.createdAt = createdAt;
        this.media.addAll(media);
        this.hashtags.addAll(Hashtags.extract(content));
    }

    public void edit(String content, Instant updatedAt) {
        this.content = content;
        this.updatedAt = updatedAt;
        hashtags.clear();
        hashtags.addAll(Hashtags.extract(content));
    }

    public Long getId() {
        return id;
    }

    public User getAuthor() {
        return author;
    }

    public String getContent() {
        return content;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<Media> getMedia() {
        return media;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
