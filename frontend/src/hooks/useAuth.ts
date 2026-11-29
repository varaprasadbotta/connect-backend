import { useApiMutation } from "@/hooks/useApi"
import { authService } from "@/services/auth"

export function useRegister() {
  return useApiMutation(authService.register)
}

export function useLogin() {
  return useApiMutation(authService.login)
}

export function useLogout() {
  return useApiMutation(authService.logout)
}
