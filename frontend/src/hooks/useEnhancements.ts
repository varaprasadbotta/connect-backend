import { useCallback } from "react"
import { useApiQuery, useApiMutation } from "@/hooks/useApi"
import { enhancementService } from "@/services/enhancements"

export function useHashtagPosts(tag: string, page: number, size: number) {
  const key = tag ? ["hashtag", tag, page, size].join(":") : null
  const load = useCallback((signal: AbortSignal) => enhancementService.hashtagPosts(tag, { page, size }, signal), [tag, page, size])
  return useApiQuery(key, load)
}

export function useUserReposts(id: number | null, page: number, size: number) {
  const key = id === null ? null : ["reposts", id, page, size].join(":")
  const load = useCallback((signal: AbortSignal) => enhancementService.userReposts(id!, { page, size }, signal), [id, page, size])
  return useApiQuery(key, load)
}

export function useTrendingHashtags(page: number, size: number) {
  const key = ["trending", page, size].join(":")
  const load = useCallback((signal: AbortSignal) => enhancementService.trending({ page, size }, signal), [page, size])
  return useApiQuery(key, load)
}

export function useRepost() {
  return useApiMutation(enhancementService.repost)
}

export function useRemoveRepost() {
  return useApiMutation(enhancementService.removeRepost)
}
