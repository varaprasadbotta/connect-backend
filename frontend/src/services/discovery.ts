import { api } from "@/api/client"
import { endpoints } from "@/api/endpoints"
import type { Page, PageParams, Post, UserSummary } from "@/types/api"

export const discoveryService = {
  home: (params: PageParams, signal: AbortSignal) =>
    api.get<Page<Post>>(endpoints.feed.home, { params, signal }).then(({ data }) => data),
  explore: (params: PageParams, signal: AbortSignal) =>
    api.get<Page<Post>>(endpoints.feed.explore, { params, signal }).then(({ data }) => data),
  searchUsers: (q: string, params: PageParams, signal: AbortSignal) =>
    api.get<Page<UserSummary>>(endpoints.search.users, { params: { ...params, q }, signal }).then(({ data }) => data),
  searchPosts: (q: string, params: PageParams, signal: AbortSignal) =>
    api.get<Page<Post>>(endpoints.search.posts, { params: { ...params, q }, signal }).then(({ data }) => data),
}
