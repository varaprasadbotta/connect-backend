package com.connect.interaction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(@NotBlank @Size(max = 280) String content, @Positive Long parentCommentId) {

    public CreateCommentRequest {
        content = content == null ? null : content.strip();
    }
}
