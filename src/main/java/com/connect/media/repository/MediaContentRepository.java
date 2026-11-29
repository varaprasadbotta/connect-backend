package com.connect.media.repository;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class MediaContentRepository {

    private final JdbcClient jdbc;

    public MediaContentRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void save(long mediaId, byte[] data) {
        jdbc.sql("insert into media_contents (media_id, content) values (?, ?)")
                .param(mediaId).param(data).update();
    }

    public Optional<Download> find(long mediaId) {
        return jdbc.sql("""
                select media.content_type, contents.content
                from media join media_contents contents on contents.media_id = media.id
                where media.id = ?
                """)
                .param(mediaId)
                .query((row, index) -> new Download(row.getString("content_type"), row.getBytes("content")))
                .optional();
    }

    public record Download(String contentType, byte[] data) {
    }
}
