import { api } from "@/api/client"
import { endpoints } from "@/api/endpoints"
import type { FollowStatus, Page, PageParams, UserSummary } from "@/types/api"

export const socialService = {
  follow: (id: number) => api.post<void>(endpoints.users.follow(id)).then(({ data }) => data),
  unfollow: (id: number) => api.delete<void>(endpoints.users.follow(id)).then(({ data }) => data),
  followers: (id: number, params: PageParams, signal: AbortSignal) =>
    api.get<Page<UserSummary>>(endpoints.users.followers(id), { params, signal }).then(({ data }) => data),
  following: (id: number, params: PageParams, signal: AbortSignal) =>
    api.get<Page<UserSummary>>(endpoints.users.following(id), { params, signal }).then(({ data }) => data),
  followStatus: (id: number, signal: AbortSignal) =>
    api.get<FollowStatus>(endpoints.users.followStatus(id), { signal }).then(({ data }) => data),
}
