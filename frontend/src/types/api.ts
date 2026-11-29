export interface PageParams {
  page: number
  size: number
}

export interface Page<T> extends PageParams {
  items: T[]
  hasNext: boolean
}

export interface ApiError {
  code: string
  message: string
  fieldErrors: { field: string; message: string }[]
}

export interface UserSummary {
  id: number
  username: string
  displayName: string
}

export interface UserProfile extends UserSummary {
  bio: string | null
  createdAt: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest extends LoginRequest {
  username: string
  displayName: string
}

export interface AuthResponse {
  accessToken: string
  tokenType: "Bearer"
  expiresIn: number
  user: UserProfile
}

export interface UpdateProfileRequest {
  displayName?: string
  bio?: string | null
}

export interface Media {
  id: number
  url: string
  contentType: string
}

export interface Post {
  id: number
  author: UserSummary
  content: string
  createdAt: string
  updatedAt: string | null
  media: Media[]
}

export interface CreatePostRequest {
  content: string
  mediaIds?: number[]
}

export interface UpdatePostRequest {
  content: string
}

export interface FollowStatus {
  following: boolean
}

export interface CreateCommentRequest {
  content: string
  parentCommentId?: number
}

export interface Comment {
  id: number
  postId: number
  author: UserSummary
  content: string
  parentCommentId: number | null
  createdAt: string
}

export interface Notification {
  id: number
  type: "FOLLOW" | "LIKE" | "COMMENT" | "REPLY"
  actor: UserSummary
  postId: number | null
  createdAt: string
  readAt: string | null
}

export interface CreateReportRequest {
  targetType: "POST" | "USER"
  targetId: number
  reason: string
}

export interface Report {
  id: number
  status: string
  createdAt: string
}

export interface TrendingHashtag {
  tag: string
  postCount: number
}
