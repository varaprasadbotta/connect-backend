package com.connect.post.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.connect.hashtag.dto.TrendingHashtagResponse;
import com.connect.post.entity.Post;

import jakarta.persistence.LockModeType;

public interface PostRepository extends JpaRepository<Post, Long> {

    @EntityGraph(attributePaths = "author")
    Optional<Post> findWithAuthorById(long postId);

    @EntityGraph(attributePaths = "author")
    Slice<Post> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);

    @EntityGraph(attributePaths = "author")
    Slice<Post> findByAuthorIdOrderByCreatedAtDescIdDesc(long authorId, Pageable pageable);

    @EntityGraph(attributePaths = "author")
    Slice<Post> findByContentContainingIgnoreCaseOrderByCreatedAtDescIdDesc(String content, Pageable pageable);

    @EntityGraph(attributePaths = "author")
    @Query("""
            select post from Post post
            where exists (select 1 from Follow follow
                where follow.follower.id = :userId and follow.followed.id = post.author.id)
            and not exists (select 1 from Block block
                where (block.blocker.id = :userId and block.blocked.id = post.author.id)
                   or (block.blocked.id = :userId and block.blocker.id = post.author.id))
            order by post.createdAt desc, post.id desc
            """)
    Slice<Post> findHomeFeed(long userId, Pageable pageable);

    @EntityGraph(attributePaths = "author")
    @Query("""
            select post from Post post join post.hashtags tag
            where tag = :tag
            order by post.createdAt desc, post.id desc
            """)
    Slice<Post> findHashtagPosts(String tag, Pageable pageable);

    @Query("""
            select new com.connect.hashtag.dto.TrendingHashtagResponse(tag, count(post))
            from Post post join post.hashtags tag
            where post.createdAt between :cutoff and :now
            group by tag
            order by count(post) desc, tag asc
            """)
    Slice<TrendingHashtagResponse> findTrendingHashtags(Instant cutoff, Instant now, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select post from Post post where post.id = :postId")
    Optional<Post> lockById(long postId);
}
