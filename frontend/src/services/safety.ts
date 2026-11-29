import { api } from "@/api/client"
import { endpoints } from "@/api/endpoints"
import type { CreateReportRequest, Report } from "@/types/api"

export const safetyService = {
  block: (id: number) => api.post<void>(endpoints.users.block(id)).then(({ data }) => data),
  unblock: (id: number) => api.delete<void>(endpoints.users.block(id)).then(({ data }) => data),
  report: (body: CreateReportRequest) => api.post<Report>(endpoints.reports, body).then(({ data }) => data),
}
