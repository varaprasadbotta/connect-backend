package com.connect.repost.service;

import java.time.Clock;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.connect.common.exception.ResourceNotFoundException;
import com.connect.common.response.PageResponse;
import com.connect.post.dto.PostResponse;
import com.connect.post.entity.Post;
import com.connect.post.repository.PostRepository;
import com.connect.repost.entity.Repost;
import com.connect.repost.repository.RepostRepository;
import com.connect.safety.service.BlockService;
import com.connect.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class RepostService {

    private final RepostRepository reposts;
    private final PostRepository posts;
    private final UserRepository users;
    private final BlockService blocks;
    private final Clock clock;

    public RepostService(RepostRepository reposts, PostRepository posts, UserRepository users, BlockService blocks,
            Clock clock) {
        this.reposts = reposts;
        this.posts = posts;
        this.users = users;
        this.blocks = blocks;
        this.clock = clock;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void repost(long userId, long postId) {
        Post post = lockPost(postId);
        long authorId = post.getAuthor().getId();
        users.lockAccounts(userId, authorId);
        blocks.checkInteractionAllowed(userId, authorId);
        if (!reposts.existsByUserIdAndPostId(userId, postId)) {
            reposts.save(new Repost(users.getReferenceById(userId), post, clock.instant()));
        }
    }

    @Transactional
    public void remove(long userId, long postId) {
        lockPost(postId);
        reposts.remove(userId, postId);
    }

    public PageResponse<PostResponse> list(long userId, Pageable pageable) {
        if (!users.existsById(userId)) {
            throw new ResourceNotFoundException("User not found.");
        }
        return PageResponse.from(reposts.findByUser(userId, pageable).map(repost -> PostResponse.from(repost.getPost())));
    }

    private Post lockPost(long postId) {
        return posts.lockById(postId).orElseThrow(() -> new ResourceNotFoundException("Post not found."));
    }
}
