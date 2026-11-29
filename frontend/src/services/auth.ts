import { api } from "@/api/client"
import { endpoints } from "@/api/endpoints"
import type { AuthResponse, LoginRequest, RegisterRequest, UserProfile } from "@/types/api"

export const authService = {
  register: (body: RegisterRequest) => api.post<UserProfile>(endpoints.auth.register, body).then(({ data }) => data),
  login: (body: LoginRequest) => api.post<AuthResponse>(endpoints.auth.login, body).then(({ data }) => data),
  logout: () => api.post<void>(endpoints.auth.logout).then(({ data }) => data),
}
