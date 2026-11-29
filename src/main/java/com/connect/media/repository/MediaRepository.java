package com.connect.media.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.connect.media.entity.Media;

public interface MediaRepository extends JpaRepository<Media, Long> {
}
