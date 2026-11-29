import { useCallback } from "react"
import { useApiQuery, useApiMutation } from "@/hooks/useApi"
import { interactionService } from "@/services/interactions"

export function useComments(id: number | null, page: number, size: number) {
  const key = id === null ? null : ["comments", id, page, size].join(":")
  const load = useCallback((signal: AbortSignal) => interactionService.comments(id!, { page, size }, signal), [id, page, size])
  return useApiQuery(key, load)
}

export function useBookmarks(viewerId: number | undefined, page: number, size: number) {
  const key = viewerId === undefined ? null : ["bookmarks", viewerId, page, size].join(":")
  const load = useCallback((signal: AbortSignal) => interactionService.bookmarks({ page, size }, signal), [page, size])
  return useApiQuery(key, load)
}

export function useLikePost() {
  return useApiMutation(interactionService.like)
}

export function useUnlikePost() {
  return useApiMutation(interactionService.unlike)
}

export function useCreateComment() {
  return useApiMutation(interactionService.comment)
}

export function useBookmarkPost() {
  return useApiMutation(interactionService.bookmark)
}

export function useRemoveBookmark() {
  return useApiMutation(interactionService.removeBookmark)
}
