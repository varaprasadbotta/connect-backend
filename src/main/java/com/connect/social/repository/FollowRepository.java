package com.connect.social.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.connect.social.entity.Follow;

public interface FollowRepository extends JpaRepository<Follow, Long> {

    boolean existsByFollowerIdAndFollowedId(long followerId, long followedId);

    @Modifying
    @Query("delete from Follow follow where follow.follower.id = :followerId and follow.followed.id = :followedId")
    void remove(long followerId, long followedId);

    @EntityGraph(attributePaths = "follower")
    Slice<Follow> findByFollowedIdOrderByCreatedAtDescIdDesc(long followedId, Pageable pageable);

    @EntityGraph(attributePaths = "followed")
    Slice<Follow> findByFollowerIdOrderByCreatedAtDescIdDesc(long followerId, Pageable pageable);
}
