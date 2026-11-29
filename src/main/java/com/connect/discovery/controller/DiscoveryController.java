package com.connect.discovery.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.connect.common.auth.CurrentUser;
import com.connect.common.dto.PageQuery;
import com.connect.common.response.PageResponse;
import com.connect.discovery.service.DiscoveryService;
import com.connect.post.dto.PostResponse;
import com.connect.post.service.PostService;
import com.connect.user.dto.response.UserSummaryResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1")
public class DiscoveryController {

    private final DiscoveryService discovery;
    private final PostService posts;

    public DiscoveryController(DiscoveryService discovery, PostService posts) {
        this.discovery = discovery;
        this.posts = posts;
    }

    @GetMapping("/feed/home")
    public PageResponse<PostResponse> home(@CurrentUser long userId, @Valid @ModelAttribute PageQuery page) {
        return discovery.home(userId, page.pageable());
    }

    @GetMapping("/users/{userId}/posts")
    public PageResponse<PostResponse> profilePosts(@PathVariable @Positive long userId,
            @Valid @ModelAttribute PageQuery page) {
        return discovery.profilePosts(userId, page.pageable());
    }

    @GetMapping("/feed/explore")
    public PageResponse<PostResponse> explore(@Valid @ModelAttribute PageQuery page) {
        return posts.list(page.pageable());
    }

    @GetMapping("/search/users")
    public PageResponse<UserSummaryResponse> searchUsers(@RequestParam(defaultValue = "") String q,
            @Valid @ModelAttribute PageQuery page) {
        return discovery.searchUsers(q, page.pageable());
    }

    @GetMapping("/search/posts")
    public PageResponse<PostResponse> searchPosts(@RequestParam(defaultValue = "") String q,
            @Valid @ModelAttribute PageQuery page) {
        return discovery.searchPosts(q, page.pageable());
    }
}
