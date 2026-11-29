package com.connect.safety.service;

import java.time.Clock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.connect.common.exception.ForbiddenException;
import com.connect.common.exception.RequestValidationException;
import com.connect.safety.entity.Block;
import com.connect.safety.repository.BlockRepository;
import com.connect.social.repository.FollowRepository;
import com.connect.user.repository.UserRepository;

@Service
public class BlockService {

    private final BlockRepository blocks;
    private final FollowRepository follows;
    private final UserRepository users;
    private final Clock clock;

    public BlockService(BlockRepository blocks, FollowRepository follows, UserRepository users, Clock clock) {
        this.blocks = blocks;
        this.follows = follows;
        this.users = users;
        this.clock = clock;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void block(long actorId, long targetId) {
        if (actorId == targetId) {
            throw new RequestValidationException("userId", "You cannot block your own account.");
        }
        users.lockAccounts(actorId, targetId);
        if (!blocks.existsByBlockerIdAndBlockedId(actorId, targetId)) {
            blocks.save(new Block(users.getReferenceById(actorId), users.getReferenceById(targetId), clock.instant()));
            follows.remove(actorId, targetId);
            follows.remove(targetId, actorId);
        }
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void unblock(long actorId, long targetId) {
        users.lockAccounts(actorId, targetId);
        blocks.remove(actorId, targetId);
    }

    /** Call after locking the accounts so a block cannot race with a new interaction. */
    public void checkInteractionAllowed(long actorId, long targetId) {
        if (actorId != targetId && blocks.existsBetween(actorId, targetId)) {
            throw new ForbiddenException("This interaction is unavailable between the two accounts.");
        }
    }
}
