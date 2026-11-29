CREATE TABLE follows (
    id BIGINT NOT NULL AUTO_INCREMENT,
    follower_id BIGINT NOT NULL,
    followed_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_follows_pair UNIQUE (follower_id, followed_id),
    CONSTRAINT ck_follows_distinct_users CHECK (follower_id <> followed_id),
    CONSTRAINT fk_follows_follower FOREIGN KEY (follower_id) REFERENCES users (id),
    CONSTRAINT fk_follows_followed FOREIGN KEY (followed_id) REFERENCES users (id),
    INDEX ix_follows_follower_created (follower_id, created_at, id),
    INDEX ix_follows_followed_created (followed_id, created_at, id)
);
