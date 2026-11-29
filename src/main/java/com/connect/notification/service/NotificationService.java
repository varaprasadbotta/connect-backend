package com.connect.notification.service;

import java.time.Clock;
import java.time.temporal.ChronoUnit;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.connect.common.exception.ResourceNotFoundException;
import com.connect.common.response.PageResponse;
import com.connect.notification.dto.NotificationResponse;
import com.connect.notification.entity.Notification;
import com.connect.notification.entity.NotificationType;
import com.connect.notification.repository.NotificationRepository;
import com.connect.user.repository.UserRepository;

@Service
public class NotificationService {

    private final NotificationRepository notifications;
    private final UserRepository users;
    private final Clock clock;

    public NotificationService(NotificationRepository notifications, UserRepository users, Clock clock) {
        this.notifications = notifications;
        this.users = users;
        this.clock = clock;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void notifyUser(long recipientId, long actorId, NotificationType type, Long postId) {
        if (recipientId != actorId) {
            notifications.save(new Notification(users.getReferenceById(recipientId), users.getReferenceById(actorId),
                    type, postId, clock.instant().truncatedTo(ChronoUnit.MICROS)));
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> list(long recipientId, Pageable pageable) {
        return PageResponse.from(notifications.findByRecipientIdOrderByCreatedAtDescIdDesc(recipientId, pageable)
                .map(NotificationResponse::from));
    }

    @Transactional
    public NotificationResponse markRead(long recipientId, long notificationId) {
        Notification notification = notifications.lockOwned(notificationId, recipientId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        notification.markRead(clock.instant().truncatedTo(ChronoUnit.MICROS));
        return NotificationResponse.from(notification);
    }
}
