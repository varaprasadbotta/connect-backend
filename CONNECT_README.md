# Connect — Twitter-like Social Media Backend

## 1. Project Overview

**Connect** is a learning and development project for building a Twitter-like social media backend using Java, Spring Boot, and MySQL.

The application will allow users to register, create posts, follow other users, interact with posts, and view a personalized feed.

The purpose of this project is not only to build a working backend, but also to learn a repeatable backend engineering workflow:

1. Understand the feature requirements.
2. Design the API.
3. Design or update the database schema.
4. Implement the feature using a layered architecture.
5. Validate inputs and handle errors.
6. Test the API using Postman.
7. Review and maintain the code.

## 2. Technology Stack

- Java 21
- Spring Boot
- Maven
- Spring Web
- Spring Data JPA
- MySQL 8
- Bean Validation
- Spring Boot DevTools (development only)
- JUnit and Spring Boot testing
- Postman for API testing
- Docker for running MySQL locally
- Beekeeper Studio for database inspection

We will introduce additional technologies only when a feature requires them.

## 3. Core Features

### Phase 1 — Foundation
- Create the Spring Boot application
- Configure MySQL
- Establish a consistent project structure
- Verify application startup and database connectivity

### Phase 2 — Users and Authentication
- User registration
- User login and logout
- Password hashing
- User profile
- Update profile
- Basic authentication and authorization

### Phase 3 — Posts
- Create a post
- View a post
- Get posts with pagination
- Update own post
- Delete own post

### Phase 4 — Social Connections
- Follow a user
- Unfollow a user
- List followers
- List following
- Check follow status

### Phase 5 — Post Interactions
- Like and unlike a post
- Comment on a post
- Reply to a comment
- Bookmark and remove bookmark

### Phase 6 — Feed and Discovery
- Home feed from followed users
- User profile posts
- Explore feed
- Search users and posts

### Phase 7 — Notifications and Safety
- Notifications
- Mark notifications as read
- Block and unblock users
- Report posts or users

### Phase 8 — Enhancements
- Image and media uploads
- Hashtags
- Reposts
- Trending topics
- Performance and security improvements

## 4. Initial Database Entities

We will not create every table at the beginning. Each table will be designed when we implement its related feature.

Potential entities:

- User
- UserProfile (if a separate profile table is justified)
- Post
- Follow
- Like
- Comment
- Bookmark
- Notification
- RefreshToken (if refresh-token authentication is implemented)
- Media
- Block
- Report
- Hashtag
- PostHashtag

## 5. API Contract

Import [Connect.postman_collection.json](Connect.postman_collection.json) into Postman to try the routes below. Start with registration and login. Set the collection's target user ID to a second account for follows and blocks, and choose a local file for the image upload request.

### Common conventions

- The base path is `/api/v1`. All routes in the tables are relative to that path.
- JSON request bodies use `Content-Type: application/json`. Tell Postman to send `Accept: application/json` for JSON responses. Media upload uses `multipart/form-data`.
- Routes marked **Public** can be called without a token. Routes marked **Bearer** require `Authorization: Bearer <accessToken>`. The server gets the acting user from the token.
- IDs are positive integers. Timestamps are ISO 8601 strings in UTC, such as `2026-11-29T08:00:00Z`.
- List routes accept integer query parameters `page` (zero-based, default `0`) and `size` (default `20`, range `1–100`). The JSON response is `Page<T>` with `items: T[]`, `page: integer`, `size: integer`, and `hasNext: boolean`. An empty page has `items: []` and `hasNext: false`. Posts, comments, follows, bookmarks, and notifications are ordered by creation time descending, then by ID descending.
- Routes with a `201 Created` response include a `Location` header when the created resource has its own GET route. A `204 No Content` response has an empty body. A dash in the request column means the client sends no body.
- JSON fields are required unless marked optional. For PATCH requests, send at least one supported field. Omitted fields keep their existing values. Set `bio` to `null` to clear it.

### Phase 2 — Users and Authentication

| Method and path | Access | Request | Success | Common errors |
| --- | --- | --- | --- | --- |
| `POST /auth/register` | Public | `CreateUserRequest` | `201` `UserResponse` | `400`, `409` |
| `POST /auth/login` | Public | `LoginRequest` | `200` `AuthResponse` | `400`, `401` |
| `POST /auth/logout` | Bearer | — | `204` | `401` |
| `GET /users/{userId}` | Public | — | `200` `UserResponse` | `400`, `404` |
| `PATCH /users/me` | Bearer | `UpdateUserRequest` | `200` `UserResponse` | `400`, `401` |

| DTO | JSON fields and rules |
| --- | --- |
| `CreateUserRequest` | `username: string` (3–30 ASCII letters, digits, or underscores), `email: string` (valid address, up to 254 characters), `password: string` (8–64 characters, with at least one non-whitespace character), `displayName: string` (1–80 characters after trimming). Usernames and email addresses are stored in lowercase and are unique. Email input is trimmed. Password whitespace is preserved. |
| `LoginRequest` | `email: string` (valid address, up to 254 characters), `password: string` (non-blank, up to 64 characters). An unknown email and an incorrect password return the same `401 INVALID_CREDENTIALS` response. |
| `AuthResponse` | `accessToken: string`, `tokenType: string` (always `"Bearer"`), `expiresIn: integer` (seconds), `user: UserResponse`. Each login issues a separate session. Logout invalidates the token used for the request. |
| `UpdateUserRequest` | Optional `displayName: string` (1–80 characters after trimming) and `bio: string \| null` (up to 160 characters). |
| `UserResponse` | `id: integer`, `username: string`, `displayName: string`, `bio: string \| null`, `createdAt: string`. Return only public profile fields. |

**Registration example**

Send `POST /api/v1/auth/register` with a JSON body.

```json
{
  "username": "asha_dev",
  "email": "asha@example.com",
  "password": "ExamplePass123!",
  "displayName": "Asha"
}
```

Expect `201 Created` with `Location: /api/v1/users/42` and this JSON body.

```json
{
  "id": 42,
  "username": "asha_dev",
  "displayName": "Asha",
  "bio": null,
  "createdAt": "2026-11-29T08:00:00Z"
}
```

Send the same request again and expect `409 USER_ALREADY_EXISTS`. Submit malformed JSON or an invalid field and expect `400`.

**Login and logout in Postman**

1. Send `POST /api/v1/auth/login` with JSON containing the registration email and password. Expect `200 OK` with `accessToken`, `tokenType`, `expiresIn`, and `user`.
2. Send `POST /api/v1/auth/logout` with the returned token in Postman's Bearer Token authorization tab. Leave the body empty. Expect `204 No Content`.
3. Repeat logout with the same token and expect `401 UNAUTHENTICATED`.

### Phase 3 — Posts

| Method and path | Access | Request | Success |
| --- | --- | --- | --- |
| `POST /posts` | Bearer | `CreatePostRequest` | `201` `PostResponse` |
| `GET /posts/{postId}` | Public | — | `200` `PostResponse` |
| `GET /posts` | Public | Pagination query | `200` `Page<PostResponse>` |
| `PATCH /posts/{postId}` | Bearer | `UpdatePostRequest` | `200` `PostResponse` |
| `DELETE /posts/{postId}` | Bearer | — | `204` |

| DTO | JSON fields and rules |
| --- | --- |
| `CreatePostRequest` | `content: string` (1–280 characters after trimming). |
| `UpdatePostRequest` | `content: string` with the same validation as creation. |
| `PostResponse` | `id: integer`, `author: UserSummaryResponse`, `content: string`, `createdAt: string`, `updatedAt: string \| null` (`null` until the first edit). |
| `UserSummaryResponse` | `id: integer`, `username: string`, `displayName: string`. |

Only the author can update or delete a post. An authenticated user who tries to modify another user's post receives `403`. Requests for a missing post receive `404`.

### Phase 4 — Social Connections

| Method and path | Access | Request | Success |
| --- | --- | --- | --- |
| `POST /users/{userId}/follow` | Bearer | — | `204` |
| `DELETE /users/{userId}/follow` | Bearer | — | `204` |
| `GET /users/{userId}/followers` | Public | Pagination query | `200` `Page<UserSummaryResponse>` |
| `GET /users/{userId}/following` | Public | Pagination query | `200` `Page<UserSummaryResponse>` |
| `GET /users/{userId}/follow-status` | Bearer | — | `200` `FollowStatusResponse` |

`FollowStatusResponse` has `following: boolean`, which indicates whether the caller follows the target user. Following yourself returns `400`. A missing target user returns `404`.

### Phase 5 — Post Interactions

| Method and path | Access | Request | Success |
| --- | --- | --- | --- |
| `POST /posts/{postId}/likes` | Bearer | — | `204` |
| `DELETE /posts/{postId}/likes` | Bearer | — | `204` |
| `POST /posts/{postId}/comments` | Bearer | `CreateCommentRequest` | `201` `CommentResponse` |
| `GET /posts/{postId}/comments` | Public | Pagination query | `200` `Page<CommentResponse>` |
| `POST /posts/{postId}/bookmarks` | Bearer | — | `204` |
| `DELETE /posts/{postId}/bookmarks` | Bearer | — | `204` |
| `GET /users/me/bookmarks` | Bearer | Pagination query | `200` `Page<PostResponse>` |

| DTO | JSON fields and rules |
| --- | --- |
| `CreateCommentRequest` | `content: string` (1–280 characters after trimming), optional `parentCommentId: integer` for a reply. The parent must belong to the same post. A missing parent returns `404`. A parent on another post returns `400`. |
| `CommentResponse` | `id: integer`, `postId: integer`, `author: UserSummaryResponse`, `content: string`, `parentCommentId: integer \| null`, `createdAt: string`. Top-level comments use `null` for `parentCommentId`. |

The comments list returns a flat page of comments and replies. Follow, like, and bookmark operations return `204` on repeat requests when the requested state already exists and the target still exists.

### Phase 6 — Feed and Discovery

| Method and path | Access | Request | Success |
| --- | --- | --- | --- |
| `GET /feed/home` | Bearer | Pagination query | `200` `Page<PostResponse>` |
| `GET /users/{userId}/posts` | Public | Pagination query | `200` `Page<PostResponse>` |
| `GET /feed/explore` | Public | Pagination query | `200` `Page<PostResponse>` |
| `GET /search/users` | Public | `q` and pagination query | `200` `Page<UserSummaryResponse>` |
| `GET /search/posts` | Public | `q` and pagination query | `200` `Page<PostResponse>` |

The home feed contains posts from followed users. Explore starts with recent public posts. Search requires a trimmed `q` string of 1–100 characters and uses case-insensitive substring matches against usernames or display names for users, and against content for posts. Order user results by username ascending, then by ID ascending. A missing or blank query returns `400`. A search with no matches returns an empty page.

### Phase 7 — Notifications and Safety

| Method and path | Access | Request | Success |
| --- | --- | --- | --- |
| `GET /notifications` | Bearer | Pagination query | `200` `Page<NotificationResponse>` |
| `PATCH /notifications/{notificationId}` | Bearer | `MarkNotificationReadRequest` | `200` `NotificationResponse` |
| `POST /users/{userId}/block` | Bearer | — | `204` |
| `DELETE /users/{userId}/block` | Bearer | — | `204` |
| `POST /reports` | Bearer | `CreateReportRequest` | `201` `ReportResponse` |

| DTO | JSON fields and rules |
| --- | --- |
| `NotificationResponse` | `id: integer`, `type: "FOLLOW" \| "LIKE" \| "COMMENT" \| "REPLY"`, `actor: UserSummaryResponse`, `postId: integer \| null`, `createdAt: string`, `readAt: string \| null`. |
| `MarkNotificationReadRequest` | `read: boolean` (must be `true`). Preserve the original `readAt` on repeat requests. |
| `CreateReportRequest` | `targetType: "POST" \| "USER"`, `targetId: integer`, `reason: string` (1–500 characters after trimming). |
| `ReportResponse` | `id: integer`, `status: string` (initially `"SUBMITTED"`), `createdAt: string`. |

Users can only read and update their own notifications. A notification outside the caller's account returns `404`. Blocking yourself returns `400`. Repeated block and unblock requests return `204` when the requested state already exists and the target user still exists.

Blocking removes existing follows in both directions. While a block exists, either account receives `403` when trying to follow the other account or like, comment on, or repost the other account's posts. The home feed omits posts from blocked accounts. Public profiles and posts remain publicly accessible. Unblocking lets users follow each other again.

### Phase 8 — Enhancements

| Method and path | Access | Request | Success |
| --- | --- | --- | --- |
| `POST /media` | Bearer | Multipart `file` (JPEG, PNG, or WebP, up to 5 MiB) | `201` `MediaResponse` |
| `GET /media/{mediaId}` | Public | — | `200` Image bytes |
| `GET /hashtags/{tag}/posts` | Public | Pagination query | `200` `Page<PostResponse>` |
| `POST /posts/{postId}/reposts` | Bearer | — | `204` |
| `DELETE /posts/{postId}/reposts` | Bearer | — | `204` |
| `GET /users/{userId}/reposts` | Public | Pagination query | `200` `Page<PostResponse>` |
| `GET /trending/hashtags` | Public | Pagination query | `200` `Page<TrendingHashtagResponse>` |

| DTO | JSON fields and rules |
| --- | --- |
| `MediaResponse` | `id: integer`, `url: string`, `contentType: string`. |
| `TrendingHashtagResponse` | `tag: string` (without `#`), `postCount: integer` (posts containing the tag in the last 24 hours). Order by count descending and tag ascending for ties. |

`CreatePostRequest` accepts optional `mediaIds: integer[]`. Upload the images first, then pass their IDs in the desired display order. Each ID can appear once per post, and only the uploader can attach the image. `PostResponse` includes `media: MediaResponse[]`, which is empty when the post has no images. The media URL is relative to the API origin and serves the image directly. Pass the hashtag path parameter without the leading `#` and match tags case-insensitively. Reposts reference the original post, and the repost list is ordered by repost time descending, then by post ID descending. Repost operations return `204` on repeat requests when the requested state already exists and the post still exists.

### Error responses

Use an `ErrorResponse` JSON body with `code: string`, `message: string`, and `fieldErrors: FieldError[]`. Each `FieldError` has `field: string` and `message: string`. Use an empty array for errors that do not apply to a specific field. Clients can branch on `code` and display `message` or the individual field errors.

| HTTP status | Example code | When it applies |
| --- | --- | --- |
| `400 Bad Request` | `VALIDATION_FAILED` | A body field, path parameter, or query parameter is invalid. |
| `400 Bad Request` | `INVALID_REQUEST` | The JSON is malformed or the request body is missing. |
| `401 Unauthorized` | `UNAUTHENTICATED` | A protected route receives a missing, invalid, expired, or revoked token. |
| `401 Unauthorized` | `INVALID_CREDENTIALS` | Login credentials do not match. |
| `403 Forbidden` | `FORBIDDEN` | The caller lacks permission to perform the operation. |
| `404 Not Found` | `NOT_FOUND` | The requested resource is missing or the caller cannot access a private notification. |
| `409 Conflict` | `USER_ALREADY_EXISTS` | Registration uses an existing username or email. |
| `413 Content Too Large` | `PAYLOAD_TOO_LARGE` | An uploaded file exceeds the upload size limit. |
| `415 Unsupported Media Type` | `UNSUPPORTED_MEDIA_TYPE` | The request or uploaded file uses an unsupported media type. |

For example, a registration request with an invalid email returns `400 Bad Request`.

```json
{
  "code": "VALIDATION_FAILED",
  "message": "One or more fields are invalid.",
  "fieldErrors": [
    {
      "field": "email",
      "message": "Enter a valid email address."
    }
  ]
}
```

## 6. Application Architecture

We will use a simple layered architecture:

`Controller → Service → Repository → Database`

Responsibilities:

- **Controller:** Handles HTTP requests and responses.
- **Service:** Contains business rules and application logic.
- **Repository:** Handles database access through Spring Data JPA.
- **Entity:** Represents persisted database data.
- **DTO:** Defines API request and response structures.
- **Configuration:** Holds application and infrastructure configuration.

We will keep business logic out of controllers and avoid unnecessary abstractions.

## 7. Development Workflow

For every feature:

1. Write down the requirement and expected behavior.
2. Identify the data needed.
3. Design the database changes.
4. Design the endpoint, request, and response.
5. Implement the entity and repository if needed.
6. Implement the service.
7. Implement the controller.
8. Add validation and error handling.
9. Test successful and failure scenarios in Postman.
10. Update this README when the project roadmap or conventions change.

## 8. Local Setup

Install Java 21 and Docker Compose. The Maven Wrapper provides the project's Maven version. Set the database passwords in your shell and use an available port if something is already listening on 3306.

```bash
export CONNECT_DB_PASSWORD='your-local-database-password'
export CONNECT_DB_ROOT_PASSWORD='your-local-root-password'
docker compose up -d --wait
./mvnw spring-boot:run
```

The API listens on port 8080 by default. The application connects to `connect_db` as `connect` at `127.0.0.1:3306`. Set `CONNECT_DB_PORT` or override the JDBC URL with `CONNECT_DB_URL`. Use the same application username and password when connecting from Beekeeper Studio.

Run `./mvnw test` for the H2-backed suite. To run the suite against MySQL, point `CONNECT_TEST_DB_URL`, `CONNECT_TEST_DB_USERNAME`, and `CONNECT_TEST_DB_PASSWORD` at a dedicated empty test database.

The access token lifetime defaults to 3600 seconds. Set `CONNECT_AUTH_TOKEN_TTL_SECONDS` to a value from 1 to 86400 to change it. Passwords use Argon2id and the database stores SHA-256 digests of bearer tokens. Logout revokes the presented session. Expired sessions are deleted periodically.

Flyway creates the tables and Hibernate validates the schema on startup. Flyway can use separate migration credentials through `SPRING_FLYWAY_USER` and `SPRING_FLYWAY_PASSWORD`.

### Deploy on Vercel

Use the repository root as the Vercel project root and select the Services framework preset. The Services configuration serves the Vite frontend at `/` and the Java 21 container at `/api/v1/` on the same domain. Flyway creates the schema in a dedicated hosted MySQL 8 database.

Set these values in [Vercel project environment settings](https://vercel.com/docs/environment-variables) for each environment you deploy.

| Variable | Value |
| --- | --- |
| `CONNECT_DB_URL` | Hosted JDBC URL such as `jdbc:mysql://db.example.com:3306/connect_db?sslMode=VERIFY_IDENTITY` |
| `CONNECT_DB_USERNAME` | MySQL account for the application schema |
| `CONNECT_DB_PASSWORD` | Password for that MySQL account |

Use separate MySQL databases for production and preview when both environments are enabled. MySQL credentials stay in the Vercel project environment. The frontend uses the same-origin `/api/v1` base URL.

The Vercel container uses a 4 MiB image limit to leave room for multipart overhead within the platform request limit. Local development uses 5 MiB. [Vercel Services guide](https://vercel.com/kb/guide/vercel-services) · [Vercel Functions limits](https://vercel.com/docs/functions/limitations)

## 9. Important Development Principles

- Build features incrementally.
- Understand the design before writing code.
- Do not create all database tables in advance.
- Do not expose JPA entities directly from APIs.
- Use DTOs for requests and responses.
- Validate user input.
- Store passwords only as secure hashes, never as plain text.
- Keep credentials out of Git.
- Use Flyway migrations for schema changes.
- Write tests for important business rules.
- Prefer clear, maintainable code over unnecessary complexity.

## 10. Current Status

All eight phases are implemented. The module branches build on one another in this order.

| Phase | Branch |
| --- | --- |
| Foundation | `module/foundation` |
| Users and authentication | `module/users-auth` |
| Posts | `module/posts` |
| Social connections | `module/social-connections` |
| Post interactions | `module/post-interactions` |
| Feed and discovery | `module/feed-discovery` |
| Notifications and safety | `module/notifications-safety` |
| Enhancements | `module/enhancements` |

Check out `module/enhancements` for the complete backend. The integration suite covers the API, including authorization, concurrent interactions, image validation, and migration of existing hashtags. List queries fetch one page at a time and use indexes for the main relationship and chronological lookups. Post lists fetch media metadata in batches without reading image bytes.
