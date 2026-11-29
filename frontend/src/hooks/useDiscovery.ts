import { useCallback } from "react"
import { useApiQuery } from "@/hooks/useApi"
import { discoveryService } from "@/services/discovery"

export function useHomeFeed(viewerId: number | undefined, page: number, size: number) {
  const key = viewerId === undefined ? null : ["home", viewerId, page, size].join(":")
  const load = useCallback((signal: AbortSignal) => discoveryService.home({ page, size }, signal), [page, size])
  return useApiQuery(key, load)
}

export function useExploreFeed(page: number, size: number, enabled = true) {
  const key = enabled ? ["explore", page, size].join(":") : null
  const load = useCallback((signal: AbortSignal) => discoveryService.explore({ page, size }, signal), [page, size])
  return useApiQuery(key, load)
}

export function useSearchUsers(q: string, page: number, size: number) {
  const key = q ? ["search-users", q, page, size].join(":") : null
  const load = useCallback((signal: AbortSignal) => discoveryService.searchUsers(q, { page, size }, signal), [q, page, size])
  return useApiQuery(key, load)
}

export function useSearchPosts(q: string, page: number, size: number) {
  const key = q ? ["search-posts", q, page, size].join(":") : null
  const load = useCallback((signal: AbortSignal) => discoveryService.searchPosts(q, { page, size }, signal), [q, page, size])
  return useApiQuery(key, load)
}
