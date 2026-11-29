package com.connect.post.dto;

import java.time.Instant;

import com.connect.post.entity.Post;
import com.connect.user.dto.response.UserSummaryResponse;

public record PostResponse(long id, UserSummaryResponse author, String content, Instant createdAt, Instant updatedAt) {

    public static PostResponse from(Post post) {
        return new PostResponse(post.getId(), UserSummaryResponse.from(post.getAuthor()), post.getContent(),
                post.getCreatedAt(), post.getUpdatedAt());
    }
}
