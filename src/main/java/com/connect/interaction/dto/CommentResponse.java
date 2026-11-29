package com.connect.interaction.dto;

import java.time.Instant;

import com.connect.interaction.entity.Comment;
import com.connect.user.dto.response.UserSummaryResponse;

public record CommentResponse(long id, long postId, UserSummaryResponse author, String content,
        Long parentCommentId, Instant createdAt) {

    public static CommentResponse from(Comment comment) {
        return new CommentResponse(comment.getId(), comment.getPost().getId(),
                UserSummaryResponse.from(comment.getAuthor()), comment.getContent(), comment.getParentCommentId(),
                comment.getCreatedAt());
    }
}
