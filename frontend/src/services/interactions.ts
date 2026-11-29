import { api } from "@/api/client"
import { endpoints } from "@/api/endpoints"
import type { Comment, CreateCommentRequest, Page, PageParams, Post } from "@/types/api"

export const interactionService = {
  like: (id: number) => api.post<void>(endpoints.posts.likes(id)).then(({ data }) => data),
  unlike: (id: number) => api.delete<void>(endpoints.posts.likes(id)).then(({ data }) => data),
  comment: (id: number, body: CreateCommentRequest) =>
    api.post<Comment>(endpoints.posts.comments(id), body).then(({ data }) => data),
  comments: (id: number, params: PageParams, signal: AbortSignal) =>
    api.get<Page<Comment>>(endpoints.posts.comments(id), { params, signal }).then(({ data }) => data),
  bookmark: (id: number) => api.post<void>(endpoints.posts.bookmarks(id)).then(({ data }) => data),
  removeBookmark: (id: number) => api.delete<void>(endpoints.posts.bookmarks(id)).then(({ data }) => data),
  bookmarks: (params: PageParams, signal: AbortSignal) =>
    api.get<Page<Post>>(endpoints.users.bookmarks, { params, signal }).then(({ data }) => data),
}
