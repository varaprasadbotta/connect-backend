import { useCallback } from "react"
import { useApiQuery, useApiMutation } from "@/hooks/useApi"
import { postService } from "@/services/posts"

export function usePosts(page: number, size: number) {
  const key = ["posts", page, size].join(":")
  const load = useCallback((signal: AbortSignal) => postService.list({ page, size }, signal), [page, size])
  return useApiQuery(key, load)
}

export function usePost(id: number | null) {
  const key = id === null ? null : "post:" + id
  const load = useCallback((signal: AbortSignal) => postService.get(id!, signal), [id])
  return useApiQuery(key, load)
}

export function useCreatePost() {
  return useApiMutation(postService.create)
}

export function useUpdatePost() {
  return useApiMutation(postService.update)
}

export function useDeletePost() {
  return useApiMutation(postService.remove)
}
