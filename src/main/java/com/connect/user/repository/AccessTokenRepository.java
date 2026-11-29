package com.connect.user.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import com.connect.user.entity.AccessToken;

public interface AccessTokenRepository extends JpaRepository<AccessToken, Long> {

    @Query("select token.user.id from AccessToken token where token.tokenDigest = :digest and token.expiresAt > :now")
    Optional<Long> findActiveUserId(String digest, Instant now);

    @Query("select token.id from AccessToken token where token.expiresAt <= :cutoff order by token.expiresAt")
    List<Long> findExpiredIds(Instant cutoff, Pageable pageable);

    /** Authenticates and revokes the supplied session in one atomic write. */
    @Transactional
    @Modifying
    @Query("delete from AccessToken token where token.tokenDigest = :digest and token.expiresAt > :now")
    int revokeActive(String digest, Instant now);

    /** Removes expired credential digests in indexed batches. */
    @Transactional
    @Modifying
    @Query("delete from AccessToken token where token.id in :ids")
    int deleteExpiredBatch(List<Long> ids);
}
