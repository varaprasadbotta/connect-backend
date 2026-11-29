import { useCallback } from "react"
import { useApiQuery, useApiMutation } from "@/hooks/useApi"
import { socialService } from "@/services/social"

export function useFollowers(id: number | null, page: number, size: number) {
  const key = id === null ? null : ["followers", id, page, size].join(":")
  const load = useCallback((signal: AbortSignal) => socialService.followers(id!, { page, size }, signal), [id, page, size])
  return useApiQuery(key, load)
}

export function useFollowing(id: number | null, page: number, size: number) {
  const key = id === null ? null : ["following", id, page, size].join(":")
  const load = useCallback((signal: AbortSignal) => socialService.following(id!, { page, size }, signal), [id, page, size])
  return useApiQuery(key, load)
}

export function useFollowStatus(id: number | null, viewerId: number | undefined) {
  const key = id === null || viewerId === undefined ? null : ["follow-status", viewerId, id].join(":")
  const load = useCallback((signal: AbortSignal) => socialService.followStatus(id!, signal), [id])
  return useApiQuery(key, load)
}

export function useFollow() {
  return useApiMutation(socialService.follow)
}

export function useUnfollow() {
  return useApiMutation(socialService.unfollow)
}
