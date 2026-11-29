package com.connect.social.service;

import java.time.Clock;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.connect.common.exception.RequestValidationException;
import com.connect.common.exception.ResourceNotFoundException;
import com.connect.common.response.PageResponse;
import com.connect.notification.entity.NotificationType;
import com.connect.notification.service.NotificationService;
import com.connect.safety.service.BlockService;
import com.connect.social.dto.FollowStatusResponse;
import com.connect.social.entity.Follow;
import com.connect.social.repository.FollowRepository;
import com.connect.user.dto.response.UserSummaryResponse;
import com.connect.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class FollowService {

    private final FollowRepository follows;
    private final UserRepository users;
    private final BlockService blocks;
    private final NotificationService notifications;
    private final Clock clock;

    public FollowService(FollowRepository follows, UserRepository users, BlockService blocks,
            NotificationService notifications, Clock clock) {
        this.follows = follows;
        this.users = users;
        this.blocks = blocks;
        this.notifications = notifications;
        this.clock = clock;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void follow(long actorId, long targetId) {
        if (actorId == targetId) {
            throw new RequestValidationException("userId", "You cannot follow your own account.");
        }
        users.lockAccounts(actorId, targetId);
        blocks.checkInteractionAllowed(actorId, targetId);
        if (!follows.existsByFollowerIdAndFollowedId(actorId, targetId)) {
            follows.save(new Follow(users.getReferenceById(actorId), users.getReferenceById(targetId), clock.instant()));
            notifications.notifyUser(targetId, actorId, NotificationType.FOLLOW, null);
        }
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void unfollow(long actorId, long targetId) {
        users.lockAccounts(actorId, targetId);
        follows.remove(actorId, targetId);
    }

    public FollowStatusResponse status(long actorId, long targetId) {
        requireUser(targetId);
        return new FollowStatusResponse(follows.existsByFollowerIdAndFollowedId(actorId, targetId));
    }

    public PageResponse<UserSummaryResponse> followers(long userId, Pageable pageable) {
        requireUser(userId);
        return PageResponse.from(follows.findByFollowedIdOrderByCreatedAtDescIdDesc(userId, pageable)
                .map(follow -> UserSummaryResponse.from(follow.getFollower())));
    }

    public PageResponse<UserSummaryResponse> following(long userId, Pageable pageable) {
        requireUser(userId);
        return PageResponse.from(follows.findByFollowerIdOrderByCreatedAtDescIdDesc(userId, pageable)
                .map(follow -> UserSummaryResponse.from(follow.getFollowed())));
    }

    private void requireUser(long userId) {
        if (!users.existsById(userId)) {
            throw new ResourceNotFoundException("User not found.");
        }
    }
}
