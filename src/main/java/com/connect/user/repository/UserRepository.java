package com.connect.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.connect.user.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    /** Looks up the account using its normalized email address. */
    Optional<User> findByEmail(String email);
}
