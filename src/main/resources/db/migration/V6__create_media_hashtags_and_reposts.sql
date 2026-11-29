CREATE TABLE media (
    id BIGINT NOT NULL AUTO_INCREMENT,
    uploader_id BIGINT NOT NULL,
    content_type VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_media_uploader FOREIGN KEY (uploader_id) REFERENCES users (id)
);

CREATE TABLE media_contents (
    media_id BIGINT NOT NULL,
    content MEDIUMBLOB NOT NULL,
    PRIMARY KEY (media_id),
    CONSTRAINT fk_media_contents_media FOREIGN KEY (media_id) REFERENCES media (id) ON DELETE CASCADE
);

CREATE TABLE post_media (
    post_id BIGINT NOT NULL,
    media_id BIGINT NOT NULL,
    media_order INTEGER NOT NULL,
    PRIMARY KEY (post_id, media_order),
    CONSTRAINT uk_post_media_image UNIQUE (post_id, media_id),
    CONSTRAINT fk_post_media_post FOREIGN KEY (post_id) REFERENCES posts (id) ON DELETE CASCADE,
    CONSTRAINT fk_post_media_image FOREIGN KEY (media_id) REFERENCES media (id)
);

CREATE TABLE post_hashtags (
    post_id BIGINT NOT NULL,
    tag VARCHAR(560) NOT NULL,
    PRIMARY KEY (post_id, tag),
    CONSTRAINT fk_post_hashtags_post FOREIGN KEY (post_id) REFERENCES posts (id) ON DELETE CASCADE,
    INDEX ix_post_hashtags_tag (tag, post_id)
) /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_bin */;

CREATE TABLE reposts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    post_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_reposts_user_post UNIQUE (user_id, post_id),
    CONSTRAINT fk_reposts_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_reposts_post FOREIGN KEY (post_id) REFERENCES posts (id) ON DELETE CASCADE,
    INDEX ix_reposts_user_created (user_id, created_at, post_id)
);
