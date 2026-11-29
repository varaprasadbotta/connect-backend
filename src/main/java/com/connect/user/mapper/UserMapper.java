package com.connect.user.mapper;

import com.connect.user.dto.response.UserResponse;
import com.connect.user.entity.User;

public final class UserMapper {

    private UserMapper() {
    }

    /** Copies only the fields permitted in a public user response. */
    public static UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getDisplayName(), user.getBio(),
                user.getCreatedAt());
    }
}
