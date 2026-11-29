package com.connect.media.dto;

import com.connect.media.entity.Media;

public record MediaResponse(long id, String url, String contentType) {

    public static MediaResponse from(Media media) {
        return new MediaResponse(media.getId(), "/api/v1/media/" + media.getId(), media.getContentType());
    }
}
