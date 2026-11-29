package com.connect.interaction.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.connect.interaction.entity.Bookmark;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    boolean existsByUserIdAndPostId(long userId, long postId);

    @Modifying
    @Query("delete from Bookmark entry where entry.user.id = :userId and entry.post.id = :postId")
    void remove(long userId, long postId);

    @EntityGraph(attributePaths = {"post", "post.author"})
    Slice<Bookmark> findByUserIdOrderByCreatedAtDescIdDesc(long userId, Pageable pageable);
}
