export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "/api/v1"

export const endpoints = {
  auth: {
    register: "/auth/register",
    login: "/auth/login",
    logout: "/auth/logout",
  },
  users: {
    profile: (userId: number) => "/users/" + userId,
    me: "/users/me",
    follow: (userId: number) => "/users/" + userId + "/follow",
    followers: (userId: number) => "/users/" + userId + "/followers",
    following: (userId: number) => "/users/" + userId + "/following",
    followStatus: (userId: number) => "/users/" + userId + "/follow-status",
    posts: (userId: number) => "/users/" + userId + "/posts",
    reposts: (userId: number) => "/users/" + userId + "/reposts",
    block: (userId: number) => "/users/" + userId + "/block",
    bookmarks: "/users/me/bookmarks",
  },
  posts: {
    collection: "/posts",
    byId: (postId: number) => "/posts/" + postId,
    likes: (postId: number) => "/posts/" + postId + "/likes",
    comments: (postId: number) => "/posts/" + postId + "/comments",
    bookmarks: (postId: number) => "/posts/" + postId + "/bookmarks",
    reposts: (postId: number) => "/posts/" + postId + "/reposts",
  },
  feed: {
    home: "/feed/home",
    explore: "/feed/explore",
  },
  search: {
    users: "/search/users",
    posts: "/search/posts",
  },
  notifications: {
    collection: "/notifications",
    byId: (id: number) => "/notifications/" + id,
  },
  reports: "/reports",
  media: {
    collection: "/media",
    byId: (id: number) => "/media/" + id,
  },
  hashtags: {
    posts: (tag: string) => "/hashtags/" + encodeURIComponent(tag) + "/posts",
    trending: "/trending/hashtags",
  },
} as const
