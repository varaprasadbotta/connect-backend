package com.connect.post.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdatePostRequest(@NotBlank @Size(max = 280) String content) {

    public UpdatePostRequest {
        content = content == null ? null : content.strip();
    }
}
