package com.connect;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.connect.user.service.AccessTokenService;

import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class ConnectBackendApplicationTests {

    private static final String AUTH = "/api/v1/auth";
    private static final String PASSWORD = " A-Separate-Test-Password! ";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Autowired
    private JdbcClient jdbc;

    @Autowired
    private AccessTokenService accessTokens;

    /** Exercises the whole HTTP contract and checks that persisted secrets are hashed. */
    @Test
    void registersLogsInAndRevokesOnlyThePresentedSession() throws Exception {
        var registration = register("Demo_User", " Demo@Example.com ", PASSWORD)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("demo_user"))
                .andExpect(jsonPath("$.displayName").value("Demo User"))
                .andExpect(jsonPath("$.email").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.passwordHash").doesNotHaveJsonPath())
                .andReturn().getResponse();
        String profileUrl = registration.getHeader(HttpHeaders.LOCATION);
        assertThat(profileUrl).matches("/api/v1/users/\\d+");
        mvc.perform(get(profileUrl)).andExpect(status().isOk())
                .andExpect(content().json(registration.getContentAsString()));

        String storedPassword = jdbc.sql("SELECT password_hash FROM users WHERE email = ?")
                .param("demo@example.com").query(String.class).single();
        assertThat(storedPassword).startsWith("$argon2id$").doesNotContain(PASSWORD);

        String firstToken = accessToken("DEMO@EXAMPLE.COM");
        String secondToken = accessToken("demo@example.com");
        assertThat(firstToken).matches("[A-Za-z0-9_-]{43}").isNotEqualTo(secondToken);
        assertThat(tokenExists(digest(firstToken))).isTrue();
        assertThat(tokenExists(firstToken)).isFalse();

        logout("bearer " + firstToken).andExpect(status().isNoContent()).andExpect(content().string(""));
        logout("Bearer " + firstToken).andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
        logout("Bearer " + secondToken).andExpect(status().isNoContent());
    }

    /** Checks case-insensitive uniqueness for each account identifier. */
    @Test
    void rejectsDuplicateUsernamesAndEmailsWithoutExposingTheConflictingValue() throws Exception {
        register("unique_name", "unique@example.com", PASSWORD).andExpect(status().isCreated());
        register("UNIQUE_NAME", "different@example.com", PASSWORD)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("USER_ALREADY_EXISTS"));
        register("different_name", "UNIQUE@example.com", PASSWORD)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("USER_ALREADY_EXISTS"));
    }

    /** Keeps validation details useful without repeating credentials back to the client. */
    @Test
    void rejectsInvalidRequestsAndResolvesProfileErrors() throws Exception {
        register("a!", "invalid", "short", "   ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors[*].field")
                        .value(hasItems("username", "email", "password", "displayName")));

        mvc.perform(post(AUTH + "/register").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
        mvc.perform(post(AUTH + "/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.createObjectNode().put("email", "demo@example.com").put("password", 12345678).toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("password"));
        mvc.perform(post(AUTH + "/login").contentType(MediaType.TEXT_PLAIN).content("invalid"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));

        mvc.perform(get("/api/v1/users/0")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("userId"));
        mvc.perform(get("/api/v1/users/abc")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        mvc.perform(get("/api/v1/users/999999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    /** Checks that clients receive the same error for unknown and incorrect credentials. */
    @Test
    void rejectsUnknownEmailsAndWrongPasswordsWithTheSameResponse() throws Exception {
        register("login_user", "login@example.com", PASSWORD).andExpect(status().isCreated());

        String wrongPassword = login("login@example.com", "incorrect-password")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                .andReturn().getResponse().getContentAsString();
        login("unknown@example.com", "incorrect-password")
                .andExpect(status().isUnauthorized())
                .andExpect(content().json(wrongPassword));
    }

    /** Exercises expiry independently of the scheduled cleanup interval. */
    @Test
    void rejectsAndCleansUpExpiredTokens() throws Exception {
        register("expiry_user", "expiry@example.com", PASSWORD).andExpect(status().isCreated());
        String expired = accessToken("expiry@example.com");
        String current = accessToken("expiry@example.com");
        String expiredDigest = digest(expired);
        jdbc.sql("UPDATE access_tokens SET expires_at = ? WHERE token_digest = ?")
                .params(LocalDateTime.of(2000, 1, 1, 0, 0), expiredDigest).update();

        mvc.perform(post(AUTH + "/logout")).andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"));
        logout("Basic " + current).andExpect(status().isUnauthorized());
        logout("Bearer " + expired).andExpect(status().isUnauthorized());
        accessTokens.purgeExpired();
        assertThat(tokenExists(expiredDigest)).isFalse();
        assertThat(tokenExists(digest(current))).isTrue();
    }

    /** Verifies that overlapping logout requests cannot both revoke the same session. */
    @Test
    void concurrentLogoutHasExactlyOneSuccess() throws Exception {
        register("race_user", "race@example.com", PASSWORD).andExpect(status().isCreated());
        String header = "Bearer " + accessToken("race@example.com");
        Callable<Integer> revoke = () -> logout(header).andReturn().getResponse().getStatus();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            var results = executor.invokeAll(List.of(revoke, revoke));
            assertThat(List.of(results.get(0).get(), results.get(1).get())).containsExactlyInAnyOrder(204, 401);
        }
    }

    @Test
    void updatesOnlyTheAuthenticatedProfileAndClearsBioExplicitly() throws Exception {
        String profile = register("edit_user", "edit@example.com", PASSWORD).andExpect(status().isCreated())
                .andReturn().getResponse().getHeader(HttpHeaders.LOCATION);
        String token = accessToken("edit@example.com");

        updateProfile(token, "{\"bio\":\"Developer\"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Demo User"))
                .andExpect(jsonPath("$.bio").value("Developer"));
        updateProfile(token, "{\"displayName\":\"  Updated  \",\"bio\":null}").andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Updated"))
                .andExpect(jsonPath("$.bio").isEmpty());
        updateProfile(token, "{}").andExpect(status().isBadRequest());
        updateProfile(token, "{\"displayName\":null}").andExpect(status().isBadRequest());
        mvc.perform(get(profile)).andExpect(jsonPath("$.displayName").value("Updated"));

        logout("Bearer " + token).andExpect(status().isNoContent());
        updateProfile(token, "{\"bio\":\"Unauthorized change\"}").andExpect(status().isUnauthorized());
    }

    private ResultActions updateProfile(String token, String request) throws Exception {
        return mvc.perform(patch("/api/v1/users/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(request));
    }

    private ResultActions register(String username, String email, String password) throws Exception {
        return register(username, email, password, "  Demo User  ");
    }

    private ResultActions register(String username, String email, String password, String displayName) throws Exception {
        return mvc.perform(post(AUTH + "/register").contentType(MediaType.APPLICATION_JSON)
                .content(json.createObjectNode().put("username", username).put("email", email)
                        .put("password", password).put("displayName", displayName).toString()));
    }

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post(AUTH + "/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.createObjectNode().put("email", email).put("password", password).toString()));
    }

    private String accessToken(String email) throws Exception {
        String response = login(email, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-store"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andExpect(jsonPath("$.user.email").doesNotHaveJsonPath())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("accessToken").asString();
    }

    private ResultActions logout(String authorization) throws Exception {
        return mvc.perform(post(AUTH + "/logout").header(HttpHeaders.AUTHORIZATION, authorization));
    }

    private boolean tokenExists(String digest) {
        return jdbc.sql("SELECT COUNT(*) FROM access_tokens WHERE token_digest = ?")
                .param(digest).query(Integer.class).single() == 1;
    }

    private static String digest(String token) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(token.getBytes(StandardCharsets.UTF_8)));
    }
}
