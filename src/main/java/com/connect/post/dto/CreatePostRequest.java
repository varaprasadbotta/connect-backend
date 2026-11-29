package com.connect.post.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreatePostRequest(@NotBlank @Size(max = 280) String content,
        List<@NotNull @Positive Long> mediaIds) {

    public CreatePostRequest {
        content = content == null ? null : content.strip();
        mediaIds = mediaIds == null ? List.of() : mediaIds;
    }
}
