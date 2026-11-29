import { api } from "@/api/client"
import { endpoints } from "@/api/endpoints"
import type { Page, PageParams, Post, UpdateProfileRequest, UserProfile } from "@/types/api"

export const userService = {
  get: (userId: number, signal: AbortSignal) =>
    api.get<UserProfile>(endpoints.users.profile(userId), { signal }).then(({ data }) => data),
  update: (body: UpdateProfileRequest) =>
    api.patch<UserProfile>(endpoints.users.me, body).then(({ data }) => data),
  posts: (userId: number, params: PageParams, signal: AbortSignal) =>
    api.get<Page<Post>>(endpoints.users.posts(userId), { params, signal }).then(({ data }) => data),
}
