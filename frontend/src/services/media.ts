import { api } from "@/api/client"
import { endpoints } from "@/api/endpoints"
import type { Media } from "@/types/api"

export const mediaService = {
  upload(file: File) {
    const body = new FormData()
    body.append("file", file)
    return api.post<Media>(endpoints.media.collection, body).then(({ data }) => data)
  },
  get: (id: number, signal: AbortSignal) =>
    api.get<Blob>(endpoints.media.byId(id), {
      signal, responseType: "blob", headers: { Accept: "image/*" },
    }).then(({ data }) => data),
}
