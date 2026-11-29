package com.connect.social.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.connect.common.auth.CurrentUser;
import com.connect.common.dto.PageQuery;
import com.connect.common.response.PageResponse;
import com.connect.social.dto.FollowStatusResponse;
import com.connect.social.service.FollowService;
import com.connect.user.dto.response.UserSummaryResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1/users/{userId}")
public class FollowController {

    private final FollowService follows;

    public FollowController(FollowService follows) {
        this.follows = follows;
    }

    @PostMapping("/follow")
    public ResponseEntity<Void> follow(@CurrentUser long actorId, @PathVariable @Positive long userId) {
        follows.follow(actorId, userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/follow")
    public ResponseEntity<Void> unfollow(@CurrentUser long actorId, @PathVariable @Positive long userId) {
        follows.unfollow(actorId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/followers")
    public PageResponse<UserSummaryResponse> followers(@PathVariable @Positive long userId,
            @Valid @ModelAttribute PageQuery page) {
        return follows.followers(userId, page.pageable());
    }

    @GetMapping("/following")
    public PageResponse<UserSummaryResponse> following(@PathVariable @Positive long userId,
            @Valid @ModelAttribute PageQuery page) {
        return follows.following(userId, page.pageable());
    }

    @GetMapping("/follow-status")
    public FollowStatusResponse status(@CurrentUser long actorId, @PathVariable @Positive long userId) {
        return follows.status(actorId, userId);
    }
}
