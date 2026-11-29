package com.connect.hashtag.service;

import java.time.Clock;
import java.time.Duration;
import java.util.Locale;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.connect.common.exception.RequestValidationException;
import com.connect.common.response.PageResponse;
import com.connect.hashtag.dto.TrendingHashtagResponse;
import com.connect.post.dto.PostResponse;
import com.connect.post.repository.PostRepository;

@Service
@Transactional(readOnly = true)
public class HashtagService {

    private final PostRepository posts;
    private final Clock clock;

    public HashtagService(PostRepository posts, Clock clock) {
        this.posts = posts;
        this.clock = clock;
    }

    public PageResponse<PostResponse> posts(String tag, Pageable pageable) {
        if (!Hashtags.isValid(tag)) {
            throw new RequestValidationException("tag", "Enter a hashtag without the leading #.");
        }
        return PageResponse.from(posts.findHashtagPosts(tag.toLowerCase(Locale.ROOT), pageable).map(PostResponse::from));
    }

    public PageResponse<TrendingHashtagResponse> trending(Pageable pageable) {
        var now = clock.instant();
        return PageResponse.from(posts.findTrendingHashtags(now.minus(Duration.ofHours(24)), now, pageable));
    }
}
