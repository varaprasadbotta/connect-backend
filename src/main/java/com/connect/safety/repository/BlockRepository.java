package com.connect.safety.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import com.connect.safety.entity.Block;

public interface BlockRepository extends JpaRepository<Block, Long> {

    boolean existsByBlockerIdAndBlockedId(long blockerId, long blockedId);

    @Query("""
            select case when count(block) > 0 then true else false end from Block block
            where (block.blocker.id = :firstId and block.blocked.id = :secondId)
                or (block.blocker.id = :secondId and block.blocked.id = :firstId)
            """)
    boolean existsBetween(long firstId, long secondId);

    @Modifying
    @Query("delete from Block block where block.blocker.id = :blockerId and block.blocked.id = :blockedId")
    void remove(long blockerId, long blockedId);
}
