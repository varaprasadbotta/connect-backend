import axios from "axios"
import { API_BASE_URL } from "@/api/endpoints"
import { getSession, sessionExpiredEvent } from "@/lib/session"
import type { ApiError } from "@/types/api"

const timeout = Number(import.meta.env.VITE_API_TIMEOUT_MS)

export const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: Number.isFinite(timeout) && timeout > 0 ? timeout : 15_000,
  headers: { Accept: "application/json" },
})

api.interceptors.request.use((config) => {
  const session = getSession()
  if (session && session.expiresAt > Date.now()) {
    config.headers.set("Authorization", "Bearer " + session.accessToken)
  }
  return config
})

api.interceptors.response.use(undefined, (error: unknown) => {
  if (axios.isAxiosError<ApiError>(error) && error.response?.data?.code === "UNAUTHENTICATED") {
    const token = getSession()?.accessToken
    if (token && error.config?.headers.get("Authorization") === "Bearer " + token) {
      window.dispatchEvent(new Event(sessionExpiredEvent))
    }
  }
  return Promise.reject(error)
})

export function apiErrorMessage(error: unknown) {
  if (axios.isAxiosError<ApiError>(error)) {
    const response = error.response?.data
    if (Array.isArray(response?.fieldErrors) && response.fieldErrors.length) {
      return response.fieldErrors.map(({ field, message }) => field + " — " + message).join(" ")
    }
    if (typeof response?.message === "string") return response.message
    if (!error.response) return "Could not reach Connect. Check your connection and try again."
  }
  return "Something went wrong. Please try again."
}
