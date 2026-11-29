package com.connect.repost.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.connect.common.auth.CurrentUser;
import com.connect.common.dto.PageQuery;
import com.connect.common.response.PageResponse;
import com.connect.post.dto.PostResponse;
import com.connect.repost.service.RepostService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1")
public class RepostController {

    private final RepostService reposts;

    public RepostController(RepostService reposts) {
        this.reposts = reposts;
    }

    @PostMapping("/posts/{postId}/reposts")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void repost(@CurrentUser long userId, @PathVariable @Positive long postId) {
        reposts.repost(userId, postId);
    }

    @DeleteMapping("/posts/{postId}/reposts")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@CurrentUser long userId, @PathVariable @Positive long postId) {
        reposts.remove(userId, postId);
    }

    @GetMapping("/users/{userId}/reposts")
    public PageResponse<PostResponse> list(@PathVariable @Positive long userId, @Valid @ModelAttribute PageQuery page) {
        return reposts.list(userId, page.pageable());
    }
}
