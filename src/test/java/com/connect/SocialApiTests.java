package com.connect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class SocialApiTests {

    private static final String API = "/api/v1";
    private static final String PASSWORD = "Project-test-password-123";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private JdbcClient jdbc;

    @Test
    void postsUseAuthorOwnershipAndStablePagination() throws Exception {
        Account author = account("post_publisher");
        Account reader = account("post_reader");
        mvc.perform(post(API + "/posts").contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"test\"}"))
                .andExpect(status().isUnauthorized());
        authorized(author, post(API + "/posts"), Map.of("content", "   "))
                .andExpect(status().isBadRequest());

        authorized(author, post(API + "/posts"), Map.of("content", 42))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("content"));

        JsonNode first = createPost(author, "  first draft  ");
        JsonNode second = createPost(author, "second post");
        long firstId = first.get("id").asLong();
        long secondId = second.get("id").asLong();
        String url = postUrl(firstId);
        assertThat(first.get("content").asString()).isEqualTo("first draft");
        assertThat(first.get("updatedAt").isNull()).isTrue();
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(jsonPath("$.author.id").value(author.id()));
        mvc.perform(get(API + "/posts").param("size", "1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(secondId))
                .andExpect(jsonPath("$.hasNext").value(true));
        mvc.perform(get(API + "/posts").param("page", "1").param("size", "1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(firstId));
        mvc.perform(get(API + "/posts").param("size", "101")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        mvc.perform(get(API + "/posts").param("page", "invalid")).andExpect(status().isBadRequest());
        authorized(reader, patch(url), Map.of("content", "another author's edit")).andExpect(status().isForbidden());
        authorized(reader, delete(url)).andExpect(status().isForbidden());
        authorized(author, patch(url), Map.of("content", "  revised  ")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content").value("revised")).andExpect(jsonPath("$.updatedAt").isString());
        authorized(author, delete(url)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test
    void followsDriveHomeFeedAndDiscoveryMatchesLiteralText() throws Exception {
        Account reader = account("feed_reader");
        Account creator = account("feed_creator");
        Account other = account("feed_other");
        long followedPost = createPost(creator, "FeedFixture 50% off").get("id").asLong();
        long otherPost = createPost(other, "FeedFixture 500 off").get("id").asLong();
        String relationship = API + "/users/" + creator.id();
        authorized(reader, post(API + "/users/" + reader.id() + "/follow")).andExpect(status().isBadRequest());
        authorized(reader, post(relationship + "/follow")).andExpect(status().isNoContent());
        authorized(reader, post(relationship + "/follow")).andExpect(status().isNoContent());
        authorized(reader, get(relationship + "/follow-status")).andExpect(jsonPath("$.following").value(true));
        mvc.perform(get(relationship + "/followers")).andExpect(jsonPath("$.items[*].id").value(contains(Math.toIntExact(reader.id()))));
        mvc.perform(get(API + "/users/" + reader.id() + "/following")).andExpect(jsonPath("$.items[0].id").value(creator.id()));
        authorized(reader, get(API + "/feed/home")).andExpect(jsonPath("$.items[*].id").value(contains(Math.toIntExact(followedPost))));
        mvc.perform(get(relationship + "/posts")).andExpect(jsonPath("$.items[0].id").value(followedPost));
        mvc.perform(get(API + "/feed/explore").param("size", "1")).andExpect(jsonPath("$.items[0].id").value(otherPost));
        mvc.perform(get(API + "/search/posts").param("q", "  FIXTURE 50%  ")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains(Math.toIntExact(followedPost))));
        mvc.perform(get(API + "/search/users").param("q", "  feed_  ")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].username").value(contains("feed_creator", "feed_other", "feed_reader")));
        mvc.perform(get(API + "/search/posts")).andExpect(status().isBadRequest());
        mvc.perform(get(API + "/search/users").param("q", "no-account-abcdef"))
                .andExpect(jsonPath("$.items").isEmpty()).andExpect(jsonPath("$.hasNext").value(false));
        authorized(reader, delete(relationship + "/follow")).andExpect(status().isNoContent());
        authorized(reader, delete(relationship + "/follow")).andExpect(status().isNoContent());
        authorized(reader, get(API + "/feed/home")).andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void commentsRepliesAndBookmarksAreScopedToTheRightPostAndAccount() throws Exception {
        Account owner = account("interaction_owner");
        Account guest = account("interaction_guest");
        long postId = createPost(owner, "Discussion starter").get("id").asLong();
        long otherId = createPost(owner, "Separate discussion").get("id").asLong();
        String url = postUrl(postId);
        authorized(guest, post(url + "/likes")).andExpect(status().isNoContent());
        authorized(guest, post(url + "/likes")).andExpect(status().isNoContent());
        authorized(guest, delete(url + "/likes")).andExpect(status().isNoContent());
        authorized(guest, delete(url + "/likes")).andExpect(status().isNoContent());
        JsonNode comment = read(authorized(guest, post(url + "/comments"), Map.of("content", "  First reply  "))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.content").value("First reply")));
        long commentId = comment.get("id").asLong();
        authorized(owner, post(url + "/comments"), Map.of("content", "Nested reply", "parentCommentId", commentId))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.parentCommentId").value(commentId));
        authorized(guest, post(postUrl(otherId) + "/comments"), Map.of("content", "wrong post", "parentCommentId", commentId))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.fieldErrors[0].field").value("parentCommentId"));
        authorized(guest, post(url + "/comments"), Map.of("content", "unknown parent", "parentCommentId", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
        mvc.perform(get(url + "/comments").param("size", "1")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].parentCommentId").value(commentId))
                .andExpect(jsonPath("$.hasNext").value(true));

        authorized(guest, post(url + "/bookmarks")).andExpect(status().isNoContent());
        authorized(guest, post(url + "/bookmarks")).andExpect(status().isNoContent());
        authorized(guest, get(API + "/users/me/bookmarks")).andExpect(jsonPath("$.items[*].id").value(contains(Math.toIntExact(postId))));
        authorized(owner, get(API + "/users/me/bookmarks")).andExpect(jsonPath("$.items").isEmpty());
        authorized(guest, delete(url + "/bookmarks")).andExpect(status().isNoContent());
        authorized(guest, delete(url + "/bookmarks")).andExpect(status().isNoContent());
        authorized(guest, post(url + "/bookmarks")).andExpect(status().isNoContent());
        authorized(owner, delete(url)).andExpect(status().isNoContent());
        authorized(guest, get(API + "/users/me/bookmarks")).andExpect(jsonPath("$.items").isEmpty());
        mvc.perform(get(url + "/comments")).andExpect(status().isNotFound());
    }

    @Test
    void notificationsArePrivateAndBlockingIsReciprocalForInteractions() throws Exception {
        Account alice = account("safety_alice");
        Account bob = account("safety_bob");
        String aliceUrl = API + "/users/" + alice.id();
        String bobUrl = API + "/users/" + bob.id();
        String notices = API + "/notifications";
        String alicePost = postUrl(createPost(alice, "Alice's public post").get("id").asLong());
        String bobPost = postUrl(createPost(bob, "Bob's public post").get("id").asLong());
        authorized(bob, post(aliceUrl + "/follow")).andExpect(status().isNoContent());
        authorized(alice, post(bobUrl + "/follow")).andExpect(status().isNoContent());
        authorized(bob, post(alicePost + "/likes")).andExpect(status().isNoContent());
        authorized(bob, post(alicePost + "/likes")).andExpect(status().isNoContent());
        JsonNode comment = read(authorized(bob, post(alicePost + "/comments"), Map.of("content", "Comment"))
                .andExpect(status().isCreated()));
        authorized(alice, post(alicePost + "/comments"),
                Map.of("content", "Reply", "parentCommentId", comment.get("id").asLong())).andExpect(status().isCreated());

        JsonNode inbox = read(authorized(alice, get(notices)).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].type").value(contains("COMMENT", "LIKE", "FOLLOW"))));
        authorized(bob, get(notices)).andExpect(jsonPath("$.items[*].type").value(hasItem("REPLY")));
        String notice = notices + "/" + inbox.get("items").get(0).get("id").asLong();
        authorized(bob, patch(notice), Map.of("read", true)).andExpect(status().isNotFound());
        authorized(alice, patch(notice), Map.of("read", false)).andExpect(status().isBadRequest());
        String readAt = read(authorized(alice, patch(notice), Map.of("read", true)).andExpect(status().isOk()))
                .get("readAt").asString();
        authorized(alice, patch(notice), Map.of("read", true)).andExpect(jsonPath("$.readAt").value(readAt));

        authorized(alice, post(aliceUrl + "/block")).andExpect(status().isBadRequest());
        authorized(alice, post(bobUrl + "/block")).andExpect(status().isNoContent());
        authorized(alice, post(bobUrl + "/block")).andExpect(status().isNoContent());
        authorized(alice, get(bobUrl + "/follow-status")).andExpect(jsonPath("$.following").value(false));
        authorized(bob, get(aliceUrl + "/follow-status")).andExpect(jsonPath("$.following").value(false));
        authorized(bob, post(aliceUrl + "/follow")).andExpect(status().isForbidden());
        authorized(alice, post(bobPost + "/likes")).andExpect(status().isForbidden());
        authorized(bob, post(alicePost + "/comments"), Map.of("content", "blocked")).andExpect(status().isForbidden());
        authorized(bob, post(alicePost + "/reposts")).andExpect(status().isForbidden());
        authorized(alice, get(API + "/feed/home")).andExpect(jsonPath("$.items").isEmpty());
        authorized(bob, get(API + "/feed/home")).andExpect(jsonPath("$.items").isEmpty());
        mvc.perform(get(aliceUrl)).andExpect(status().isOk());
        mvc.perform(get(bobPost)).andExpect(status().isOk());

        authorized(alice, post(API + "/reports"), Map.of("targetType", "USER", "targetId", bob.id(), "reason", "Spam"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("SUBMITTED"));
        long bobPostId = Long.parseLong(bobPost.substring(bobPost.lastIndexOf('/') + 1));
        authorized(alice, post(API + "/reports"), Map.of("targetType", "POST", "targetId", bobPostId, "reason", "Post spam"))
                .andExpect(status().isCreated());
        authorized(alice, post(API + "/reports"), Map.of("targetType", "POST", "targetId", Long.MAX_VALUE, "reason", "Missing"))
                .andExpect(status().isNotFound());
        authorized(alice, delete(bobUrl + "/block")).andExpect(status().isNoContent());
        authorized(alice, delete(bobUrl + "/block")).andExpect(status().isNoContent());
        authorized(bob, post(aliceUrl + "/follow")).andExpect(status().isNoContent());
    }

    @Test
    void uploadsValidateImageBytesAndOnlyUploadersCanAttachThem() throws Exception {
        Account uploader = account("media_uploader");
        Account other = account("media_other");
        var image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        var png = new ByteArrayOutputStream();
        var jpeg = new ByteArrayOutputStream();
        ImageIO.write(image, "png", png);
        ImageIO.write(image, "jpeg", jpeg);
        byte[] webp = Base64.getDecoder().decode("UklGRiIAAABXRUJQVlA4IBYAAAAwAQCdASoBAAEADsD+JaQAA3AAAAAA");
        long pngId = upload(uploader, png.toByteArray(), "image/png");
        long jpegId = upload(uploader, jpeg.toByteArray(), "image/jpeg");
        upload(uploader, webp, "image/webp");

        authorized(other, post(API + "/posts"), Map.of("content", "Another image", "mediaIds", new long[] {pngId}))
                .andExpect(status().isForbidden());
        authorized(uploader, post(API + "/posts"),
                Map.of("content", "Duplicate image", "mediaIds", new long[] {pngId, pngId}))
                .andExpect(status().isBadRequest());
        JsonNode result = read(authorized(uploader, post(API + "/posts"),
                Map.of("content", "Two images", "mediaIds", new long[] {jpegId, pngId})).andExpect(status().isCreated()));
        long postId = result.get("id").asLong();
        mvc.perform(get(postUrl(postId))).andExpect(status().isOk())
                .andExpect(jsonPath("$.media[*].id").value(contains(Math.toIntExact(jpegId), Math.toIntExact(pngId))));
        mvc.perform(get(API + "/users/" + uploader.id() + "/posts")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].media[*].id").value(contains(Math.toIntExact(jpegId), Math.toIntExact(pngId))));
        authorized(uploader, patch(postUrl(postId)), Map.of("content", "Edited images post"))
                .andExpect(jsonPath("$.media[0].id").value(jpegId));

        authorized(uploader, multipart(API + "/media").file(new MockMultipartFile("file", "fake.png",
                "image/png", new byte[] {1, 2, 3}))).andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));
        authorized(uploader, multipart(API + "/media").file(new MockMultipartFile("file", "large.png",
                "image/png", new byte[5 * 1024 * 1024 + 1]))).andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.code").value("PAYLOAD_TOO_LARGE"));
        authorized(uploader, delete(postUrl(postId))).andExpect(status().isNoContent());
        mvc.perform(get(API + "/media/" + pngId)).andExpect(status().isOk());
    }

    @Test
    void hashtagsTrackEditsAndTrendByRecentPostCountWithRepostsLinkedToOriginals() throws Exception {
        Account writer = account("trending_writer");
        Account reader = account("trending_reader");
        long first = createPost(writer, "#ApiTrend #APITREND #AlphaTrend #BravoTrend").get("id").asLong();
        long second = createPost(writer, "#ApiTrend").get("id").asLong();
        long old = createPost(writer, "#ApiTrend #ArchiveTag").get("id").asLong();
        jdbc.sql("update posts set created_at = ? where id = ?")
                .params(LocalDateTime.of(2000, 1, 1, 0, 0), old).update();
        mvc.perform(get(API + "/hashtags/APITREND/posts")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].id").value(contains(Math.toIntExact(second), Math.toIntExact(first), Math.toIntExact(old))));
        mvc.perform(get(API + "/trending/hashtags")).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].tag").value(contains("apitrend", "alphatrend", "bravotrend")))
                .andExpect(jsonPath("$.items[0].postCount").value(2));
        authorized(writer, patch(postUrl(first)), Map.of("content", "Now using #EditedTag")).andExpect(status().isOk());
        mvc.perform(get(API + "/hashtags/alphatrend/posts")).andExpect(jsonPath("$.items").isEmpty());
        mvc.perform(get(API + "/hashtags/editedtag/posts")).andExpect(jsonPath("$.items[0].id").value(first));

        authorized(reader, post(postUrl(second) + "/reposts")).andExpect(status().isNoContent());
        authorized(reader, post(postUrl(second) + "/reposts")).andExpect(status().isNoContent());
        authorized(reader, post(postUrl(first) + "/reposts")).andExpect(status().isNoContent());
        String reposts = API + "/users/" + reader.id() + "/reposts";
        mvc.perform(get(reposts)).andExpect(jsonPath("$.items[*].id").value(contains(Math.toIntExact(first), Math.toIntExact(second))))
                .andExpect(jsonPath("$.items[0].author.id").value(writer.id()));
        authorized(reader, delete(postUrl(second) + "/reposts")).andExpect(status().isNoContent());
        authorized(reader, delete(postUrl(second) + "/reposts")).andExpect(status().isNoContent());
        authorized(writer, delete(postUrl(first))).andExpect(status().isNoContent());
        mvc.perform(get(reposts)).andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void concurrentLikesCreateOneNotificationAndBlockingWinsOverAnOverlappingFollow() throws Exception {
        Account owner = account("race_owner");
        Account actor = account("race_actor");
        String post = postUrl(createPost(owner, "Concurrent interactions").get("id").asLong());
        String ownerUrl = API + "/users/" + owner.id();

        Callable<Integer> like = () -> authorized(actor, post(post + "/likes")).andReturn().getResponse().getStatus();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var first = executor.submit(like);
            var second = executor.submit(like);
            assertThat(first.get()).isEqualTo(204);
            assertThat(second.get()).isEqualTo(204);

            var follow = executor.submit(() -> authorized(actor, post(ownerUrl + "/follow")).andReturn().getResponse().getStatus());
            var block = executor.submit(() -> authorized(owner, post(API + "/users/" + actor.id() + "/block"))
                    .andReturn().getResponse().getStatus());
            assertThat(follow.get()).isIn(204, 403);
            assertThat(block.get()).isEqualTo(204);
        }
        authorized(actor, get(ownerUrl + "/follow-status")).andExpect(jsonPath("$.following").value(false));
        int recordedLikes = jdbc.sql("select count(*) from notifications where recipient_id = ? and type = 'LIKE'")
                .param(owner.id()).query(Integer.class).single();
        assertThat(recordedLikes).isEqualTo(1);
    }

    private Account account(String username) throws Exception {
        String email = username + "@example.com";
        JsonNode registered = read(mvc.perform(post(API + "/auth/register").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("username", username, "email", email, "password", PASSWORD,
                        "displayName", username)))).andExpect(status().isCreated()));
        JsonNode loggedIn = read(mvc.perform(post(API + "/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("email", email, "password", PASSWORD)))).andExpect(status().isOk()));
        return new Account(registered.get("id").asLong(), loggedIn.get("accessToken").asString());
    }

    private JsonNode createPost(Account author, String content) throws Exception {
        var result = authorized(author, post(API + "/posts"), Map.of("content", content)).andExpect(status().isCreated());
        JsonNode body = read(result);
        result.andExpect(header().string(HttpHeaders.LOCATION, postUrl(body.get("id").asLong())));
        return body;
    }

    private long upload(Account uploader, byte[] bytes, String type) throws Exception {
        var result = authorized(uploader, multipart(API + "/media").file(new MockMultipartFile("file", bytes)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.contentType").value(type));
        JsonNode body = read(result);
        String url = body.get("url").asString();
        result.andExpect(header().string(HttpHeaders.LOCATION, url));
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(content().contentType(type))
                .andExpect(header().string("X-Content-Type-Options", "nosniff")).andExpect(content().bytes(bytes));
        return body.get("id").asLong();
    }

    private ResultActions authorized(Account account, AbstractMockHttpServletRequestBuilder<?> request) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, "Bearer " + account.token()));
    }

    private ResultActions authorized(Account account, MockHttpServletRequestBuilder request, Map<String, ?> body)
            throws Exception {
        return authorized(account, request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body)));
    }

    private JsonNode read(ResultActions result) throws Exception {
        return json.readTree(result.andReturn().getResponse().getContentAsString());
    }

    private static String postUrl(long id) {
        return API + "/posts/" + id;
    }

    private record Account(long id, String token) {
    }
}
