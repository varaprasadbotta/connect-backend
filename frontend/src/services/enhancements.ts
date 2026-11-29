import { api } from "@/api/client"
import { endpoints } from "@/api/endpoints"
import type { Page, PageParams, Post, TrendingHashtag } from "@/types/api"

export const enhancementService = {
  hashtagPosts: (tag: string, params: PageParams, signal: AbortSignal) =>
    api.get<Page<Post>>(endpoints.hashtags.posts(tag), { params, signal }).then(({ data }) => data),
  repost: (id: number) => api.post<void>(endpoints.posts.reposts(id)).then(({ data }) => data),
  removeRepost: (id: number) => api.delete<void>(endpoints.posts.reposts(id)).then(({ data }) => data),
  userReposts: (id: number, params: PageParams, signal: AbortSignal) =>
    api.get<Page<Post>>(endpoints.users.reposts(id), { params, signal }).then(({ data }) => data),
  trending: (params: PageParams, signal: AbortSignal) =>
    api.get<Page<TrendingHashtag>>(endpoints.hashtags.trending, { params, signal }).then(({ data }) => data),
}
