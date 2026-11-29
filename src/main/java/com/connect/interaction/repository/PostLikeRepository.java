package com.connect.interaction.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.connect.interaction.entity.PostLike;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    boolean existsByUserIdAndPostId(long userId, long postId);

    @Modifying
    @Query("delete from PostLike entry where entry.user.id = :userId and entry.post.id = :postId")
    void remove(long userId, long postId);
}
