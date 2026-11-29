package com.connect.post.controller;

import java.net.URI;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.connect.common.auth.CurrentUser;
import com.connect.common.dto.PageQuery;
import com.connect.common.response.PageResponse;
import com.connect.post.dto.CreatePostRequest;
import com.connect.post.dto.PostResponse;
import com.connect.post.dto.UpdatePostRequest;
import com.connect.post.service.PostService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1/posts")
public class PostController {

    private final PostService posts;

    public PostController(PostService posts) {
        this.posts = posts;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PostResponse> create(@CurrentUser long authorId, @Valid @RequestBody CreatePostRequest request) {
        PostResponse post = posts.create(authorId, request);
        return ResponseEntity.created(URI.create("/api/v1/posts/" + post.id())).body(post);
    }

    @GetMapping("/{postId}")
    public PostResponse get(@PathVariable @Positive long postId) {
        return posts.get(postId);
    }

    @GetMapping
    public PageResponse<PostResponse> list(@Valid @ModelAttribute PageQuery page) {
        return posts.list(page.pageable());
    }

    @PatchMapping(path = "/{postId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public PostResponse update(@CurrentUser long authorId, @PathVariable @Positive long postId,
            @Valid @RequestBody UpdatePostRequest request) {
        return posts.update(authorId, postId, request);
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> delete(@CurrentUser long authorId, @PathVariable @Positive long postId) {
        posts.delete(authorId, postId);
        return ResponseEntity.noContent().build();
    }
}
