package com.connect.repost.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.connect.repost.entity.Repost;

public interface RepostRepository extends JpaRepository<Repost, Long> {

    boolean existsByUserIdAndPostId(long userId, long postId);

    @Modifying
    @Query("delete from Repost repost where repost.user.id = :userId and repost.post.id = :postId")
    void remove(long userId, long postId);

    @EntityGraph(attributePaths = {"post", "post.author"})
    @Query("select repost from Repost repost where repost.user.id = :userId order by repost.createdAt desc, repost.post.id desc")
    Slice<Repost> findByUser(long userId, Pageable pageable);
}
