import { useCallback } from "react"
import { useApiQuery, useApiMutation } from "@/hooks/useApi"
import { userService } from "@/services/users"

export function useUserProfile(id: number | null) {
  const key = id === null ? null : "profile:" + id
  const load = useCallback((signal: AbortSignal) => userService.get(id!, signal), [id])
  return useApiQuery(key, load)
}

export function useUserPosts(id: number | null, page: number, size: number) {
  const key = id === null ? null : ["user-posts", id, page, size].join(":")
  const load = useCallback((signal: AbortSignal) => userService.posts(id!, { page, size }, signal), [id, page, size])
  return useApiQuery(key, load)
}

export function useUpdateProfile() {
  return useApiMutation(userService.update)
}
