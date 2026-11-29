package com.connect.notification.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.connect.common.auth.CurrentUser;
import com.connect.common.dto.PageQuery;
import com.connect.common.response.PageResponse;
import com.connect.notification.dto.MarkNotificationReadRequest;
import com.connect.notification.dto.NotificationResponse;
import com.connect.notification.service.NotificationService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notifications;

    public NotificationController(NotificationService notifications) {
        this.notifications = notifications;
    }

    @GetMapping
    public PageResponse<NotificationResponse> list(@CurrentUser long userId, @Valid @ModelAttribute PageQuery page) {
        return notifications.list(userId, page.pageable());
    }

    @PatchMapping(path = "/{notificationId}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public NotificationResponse markRead(@CurrentUser long userId, @PathVariable @Positive long notificationId,
            @Valid @RequestBody MarkNotificationReadRequest request) {
        return notifications.markRead(userId, notificationId);
    }
}
