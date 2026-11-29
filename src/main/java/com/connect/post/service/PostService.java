package com.connect.post.service;

import java.time.Clock;
import java.time.temporal.ChronoUnit;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.connect.common.exception.ForbiddenException;
import com.connect.common.exception.ResourceNotFoundException;
import com.connect.common.response.PageResponse;
import com.connect.media.service.MediaService;
import com.connect.post.dto.CreatePostRequest;
import com.connect.post.dto.PostResponse;
import com.connect.post.dto.UpdatePostRequest;
import com.connect.post.entity.Post;
import com.connect.post.repository.PostRepository;
import com.connect.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository posts;
    private final UserRepository users;
    private final MediaService media;
    private final Clock clock;

    public PostService(PostRepository posts, UserRepository users, MediaService media, Clock clock) {
        this.posts = posts;
        this.users = users;
        this.media = media;
        this.clock = clock;
    }

    @Transactional
    public PostResponse create(long authorId, CreatePostRequest request) {
        Post post = new Post(users.getReferenceById(authorId), request.content(),
                clock.instant().truncatedTo(ChronoUnit.MICROS), media.attachments(authorId, request.mediaIds()));
        return PostResponse.from(posts.save(post));
    }

    public PostResponse get(long postId) {
        return posts.findWithAuthorById(postId).map(PostResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found."));
    }

    public PageResponse<PostResponse> list(Pageable pageable) {
        return PageResponse.from(posts.findAllByOrderByCreatedAtDescIdDesc(pageable).map(PostResponse::from));
    }

    @Transactional
    public PostResponse update(long authorId, long postId, UpdatePostRequest request) {
        Post post = lockOwnedPost(authorId, postId);
        post.edit(request.content(), clock.instant().truncatedTo(ChronoUnit.MICROS));
        return PostResponse.from(post);
    }

    @Transactional
    public void delete(long authorId, long postId) {
        posts.delete(lockOwnedPost(authorId, postId));
    }

    private Post lockOwnedPost(long authorId, long postId) {
        Post post = posts.lockById(postId).orElseThrow(() -> new ResourceNotFoundException("Post not found."));
        if (post.getAuthor().getId() != authorId) {
            throw new ForbiddenException("Only the author can modify this post.");
        }
        return post;
    }
}
