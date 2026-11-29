package com.connect.discovery.service;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.connect.common.exception.RequestValidationException;
import com.connect.common.exception.ResourceNotFoundException;
import com.connect.common.response.PageResponse;
import com.connect.post.dto.PostResponse;
import com.connect.post.repository.PostRepository;
import com.connect.user.dto.response.UserSummaryResponse;
import com.connect.user.repository.UserRepository;

@Service
@Transactional(readOnly = true)
public class DiscoveryService {

    private final PostRepository posts;
    private final UserRepository users;

    public DiscoveryService(PostRepository posts, UserRepository users) {
        this.posts = posts;
        this.users = users;
    }

    public PageResponse<PostResponse> home(long userId, Pageable pageable) {
        return PageResponse.from(posts.findHomeFeed(userId, pageable).map(PostResponse::from));
    }

    public PageResponse<PostResponse> profilePosts(long userId, Pageable pageable) {
        if (!users.existsById(userId)) {
            throw new ResourceNotFoundException("User not found.");
        }
        return PageResponse.from(posts.findByAuthorIdOrderByCreatedAtDescIdDesc(userId, pageable)
                .map(PostResponse::from));
    }

    public PageResponse<UserSummaryResponse> searchUsers(String query, Pageable pageable) {
        String term = searchTerm(query);
        return PageResponse.from(users.findByUsernameContainingIgnoreCaseOrDisplayNameContainingIgnoreCaseOrderByUsernameAscIdAsc(
                term, term, pageable).map(UserSummaryResponse::from));
    }

    public PageResponse<PostResponse> searchPosts(String query, Pageable pageable) {
        return PageResponse.from(posts.findByContentContainingIgnoreCaseOrderByCreatedAtDescIdDesc(
                searchTerm(query), pageable).map(PostResponse::from));
    }

    private static String searchTerm(String query) {
        String term = query.strip();
        if (term.isEmpty() || term.length() > 100) {
            throw new RequestValidationException("q", "Enter a search query of 1 to 100 characters.");
        }
        return term;
    }
}
