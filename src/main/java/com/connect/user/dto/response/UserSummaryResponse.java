package com.connect.user.dto.response;

import com.connect.user.entity.User;

public record UserSummaryResponse(long id, String username, String displayName) {

    public static UserSummaryResponse from(User user) {
        return new UserSummaryResponse(user.getId(), user.getUsername(), user.getDisplayName());
    }
}
