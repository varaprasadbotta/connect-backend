import { useCallback } from "react"
import { useApiQuery, useApiMutation } from "@/hooks/useApi"
import { notificationService } from "@/services/notifications"

export function useNotifications(viewerId: number | undefined, page: number, size: number) {
  const key = viewerId === undefined ? null : ["notifications", viewerId, page, size].join(":")
  const load = useCallback((signal: AbortSignal) => notificationService.list({ page, size }, signal), [page, size])
  return useApiQuery(key, load)
}

export function useMarkNotificationRead() {
  return useApiMutation(notificationService.markRead)
}
