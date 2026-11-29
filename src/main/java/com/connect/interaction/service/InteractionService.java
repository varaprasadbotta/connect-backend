package com.connect.interaction.service;

import java.time.Clock;
import java.time.temporal.ChronoUnit;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.connect.common.exception.RequestValidationException;
import com.connect.common.exception.ResourceNotFoundException;
import com.connect.common.response.PageResponse;
import com.connect.interaction.dto.CommentResponse;
import com.connect.interaction.dto.CreateCommentRequest;
import com.connect.interaction.entity.Bookmark;
import com.connect.interaction.entity.Comment;
import com.connect.interaction.entity.PostLike;
import com.connect.interaction.repository.BookmarkRepository;
import com.connect.interaction.repository.CommentRepository;
import com.connect.interaction.repository.PostLikeRepository;
import com.connect.notification.entity.NotificationType;
import com.connect.notification.service.NotificationService;
import com.connect.post.dto.PostResponse;
import com.connect.post.entity.Post;
import com.connect.post.repository.PostRepository;
import com.connect.safety.service.BlockService;
import com.connect.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class InteractionService {

    private final PostRepository posts;
    private final UserRepository users;
    private final PostLikeRepository likes;
    private final BookmarkRepository bookmarks;
    private final CommentRepository comments;
    private final BlockService blocks;
    private final NotificationService notifications;
    private final Clock clock;

    public InteractionService(PostRepository posts, UserRepository users, PostLikeRepository likes,
            BookmarkRepository bookmarks, CommentRepository comments, BlockService blocks,
            NotificationService notifications, Clock clock) {
        this.posts = posts;
        this.users = users;
        this.likes = likes;
        this.bookmarks = bookmarks;
        this.comments = comments;
        this.blocks = blocks;
        this.notifications = notifications;
        this.clock = clock;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void like(long userId, long postId) {
        Post post = lockPost(postId);
        long authorId = post.getAuthor().getId();
        users.lockAccounts(userId, authorId);
        blocks.checkInteractionAllowed(userId, authorId);
        if (!likes.existsByUserIdAndPostId(userId, postId)) {
            likes.save(new PostLike(users.getReferenceById(userId), post, clock.instant()));
            notifications.notifyUser(authorId, userId, NotificationType.LIKE, postId);
        }
    }

    @Transactional
    public void unlike(long userId, long postId) {
        lockPost(postId);
        likes.remove(userId, postId);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void bookmark(long userId, long postId) {
        Post post = lockPost(postId);
        if (!bookmarks.existsByUserIdAndPostId(userId, postId)) {
            bookmarks.save(new Bookmark(users.getReferenceById(userId), post, clock.instant()));
        }
    }

    @Transactional
    public void removeBookmark(long userId, long postId) {
        lockPost(postId);
        bookmarks.remove(userId, postId);
    }

    public PageResponse<PostResponse> bookmarks(long userId, Pageable pageable) {
        return PageResponse.from(bookmarks.findByUserIdOrderByCreatedAtDescIdDesc(userId, pageable)
                .map(bookmark -> PostResponse.from(bookmark.getPost())));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CommentResponse comment(long userId, long postId, CreateCommentRequest request) {
        Post post = lockPost(postId);
        long authorId = post.getAuthor().getId();
        long recipientId = authorId;
        NotificationType type = NotificationType.COMMENT;
        if (request.parentCommentId() != null) {
            Comment parent = comments.findById(request.parentCommentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent comment not found."));
            if (parent.getPost().getId() != postId) {
                throw new RequestValidationException("parentCommentId", "Parent comment must belong to this post.");
            }
            recipientId = parent.getAuthor().getId();
            type = NotificationType.REPLY;
        }
        users.lockAccounts(userId, authorId, recipientId);
        blocks.checkInteractionAllowed(userId, authorId);
        Comment comment = new Comment(post, users.getReferenceById(userId), request.parentCommentId(),
                request.content(), clock.instant().truncatedTo(ChronoUnit.MICROS));
        CommentResponse result = CommentResponse.from(comments.save(comment));
        notifications.notifyUser(recipientId, userId, type, postId);
        return result;
    }

    public PageResponse<CommentResponse> comments(long postId, Pageable pageable) {
        if (!posts.existsById(postId)) {
            throw new ResourceNotFoundException("Post not found.");
        }
        return PageResponse.from(comments.findByPostIdOrderByCreatedAtDescIdDesc(postId, pageable)
                .map(CommentResponse::from));
    }

    private Post lockPost(long postId) {
        return posts.lockById(postId).orElseThrow(() -> new ResourceNotFoundException("Post not found."));
    }
}
