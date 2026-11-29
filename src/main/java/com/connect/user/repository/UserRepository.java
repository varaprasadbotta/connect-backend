package com.connect.user.repository;

import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import com.connect.common.exception.ResourceNotFoundException;

import com.connect.user.entity.User;

import jakarta.persistence.LockModeType;

public interface UserRepository extends JpaRepository<User, Long> {

    /** Looks up the account using its normalized email address. */
    Optional<User> findByEmail(String email);

    Slice<User> findByUsernameContainingIgnoreCaseOrDisplayNameContainingIgnoreCaseOrderByUsernameAscIdAsc(
            String username, String displayName, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select user from User user where user.id = :userId")
    Optional<User> lockById(long userId);

    /** Acquires account locks in ID order to serialize relationship changes. */
    default void lockPair(long firstId, long secondId) {
        lockById(Math.min(firstId, secondId))
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (firstId != secondId) {
            lockById(Math.max(firstId, secondId))
                    .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        }
    }
}
