import { api } from "@/api/client"
import { endpoints } from "@/api/endpoints"
import type { CreatePostRequest, Page, PageParams, Post, UpdatePostRequest } from "@/types/api"

export const postService = {
  list: (params: PageParams, signal: AbortSignal) =>
    api.get<Page<Post>>(endpoints.posts.collection, { params, signal }).then(({ data }) => data),
  get: (id: number, signal: AbortSignal) =>
    api.get<Post>(endpoints.posts.byId(id), { signal }).then(({ data }) => data),
  create: (body: CreatePostRequest) =>
    api.post<Post>(endpoints.posts.collection, body).then(({ data }) => data),
  update: (id: number, body: UpdatePostRequest) =>
    api.patch<Post>(endpoints.posts.byId(id), body).then(({ data }) => data),
  remove: (id: number) => api.delete<void>(endpoints.posts.byId(id)).then(({ data }) => data),
}
