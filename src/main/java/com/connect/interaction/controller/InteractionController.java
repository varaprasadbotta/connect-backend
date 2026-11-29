package com.connect.interaction.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.connect.common.auth.CurrentUser;
import com.connect.common.dto.PageQuery;
import com.connect.common.response.PageResponse;
import com.connect.interaction.dto.CommentResponse;
import com.connect.interaction.dto.CreateCommentRequest;
import com.connect.interaction.service.InteractionService;
import com.connect.post.dto.PostResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1")
public class InteractionController {

    private final InteractionService interactions;

    public InteractionController(InteractionService interactions) {
        this.interactions = interactions;
    }

    @PostMapping("/posts/{postId}/likes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void like(@CurrentUser long userId, @PathVariable @Positive long postId) {
        interactions.like(userId, postId);
    }

    @DeleteMapping("/posts/{postId}/likes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlike(@CurrentUser long userId, @PathVariable @Positive long postId) {
        interactions.unlike(userId, postId);
    }

    @PostMapping(path = "/posts/{postId}/comments", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse comment(@CurrentUser long userId, @PathVariable @Positive long postId,
            @Valid @RequestBody CreateCommentRequest request) {
        return interactions.comment(userId, postId, request);
    }

    @GetMapping("/posts/{postId}/comments")
    public PageResponse<CommentResponse> comments(@PathVariable @Positive long postId,
            @Valid @ModelAttribute PageQuery page) {
        return interactions.comments(postId, page.pageable());
    }

    @PostMapping("/posts/{postId}/bookmarks")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void bookmark(@CurrentUser long userId, @PathVariable @Positive long postId) {
        interactions.bookmark(userId, postId);
    }

    @DeleteMapping("/posts/{postId}/bookmarks")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeBookmark(@CurrentUser long userId, @PathVariable @Positive long postId) {
        interactions.removeBookmark(userId, postId);
    }

    @GetMapping("/users/me/bookmarks")
    public PageResponse<PostResponse> bookmarks(@CurrentUser long userId, @Valid @ModelAttribute PageQuery page) {
        return interactions.bookmarks(userId, page.pageable());
    }
}
