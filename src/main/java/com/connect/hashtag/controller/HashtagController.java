package com.connect.hashtag.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.connect.common.dto.PageQuery;
import com.connect.common.response.PageResponse;
import com.connect.hashtag.dto.TrendingHashtagResponse;
import com.connect.hashtag.service.HashtagService;
import com.connect.post.dto.PostResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class HashtagController {

    private final HashtagService hashtags;

    public HashtagController(HashtagService hashtags) {
        this.hashtags = hashtags;
    }

    @GetMapping("/hashtags/{tag}/posts")
    public PageResponse<PostResponse> posts(@PathVariable String tag, @Valid @ModelAttribute PageQuery page) {
        return hashtags.posts(tag, page.pageable());
    }

    @GetMapping("/trending/hashtags")
    public PageResponse<TrendingHashtagResponse> trending(@Valid @ModelAttribute PageQuery page) {
        return hashtags.trending(page.pageable());
    }
}
