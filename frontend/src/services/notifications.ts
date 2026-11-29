import { api } from "@/api/client"
import { endpoints } from "@/api/endpoints"
import type { Notification, Page, PageParams } from "@/types/api"

export const notificationService = {
  list: (params: PageParams, signal: AbortSignal) =>
    api.get<Page<Notification>>(endpoints.notifications.collection, { params, signal }).then(({ data }) => data),
  markRead: (id: number) =>
    api.patch<Notification>(endpoints.notifications.byId(id), { read: true }).then(({ data }) => data),
}
