import { useCallback } from "react"
import { useApiQuery, useApiMutation } from "@/hooks/useApi"
import { mediaService } from "@/services/media"

export function useMediaContent(id: number) {
  const key = "media:" + id
  const load = useCallback((signal: AbortSignal) => mediaService.get(id, signal), [id])
  return useApiQuery(key, load)
}

export function useUploadMedia() {
  return useApiMutation(mediaService.upload)
}
