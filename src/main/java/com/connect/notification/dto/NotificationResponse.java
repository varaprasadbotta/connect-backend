package com.connect.notification.dto;

import java.time.Instant;

import com.connect.notification.entity.Notification;
import com.connect.notification.entity.NotificationType;
import com.connect.user.dto.response.UserSummaryResponse;

public record NotificationResponse(long id, NotificationType type, UserSummaryResponse actor, Long postId,
        Instant createdAt, Instant readAt) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(notification.getId(), notification.getType(),
                UserSummaryResponse.from(notification.getActor()), notification.getPostId(),
                notification.getCreatedAt(), notification.getReadAt());
    }
}
