import { useApiMutation } from "@/hooks/useApi"
import { safetyService } from "@/services/safety"

export function useBlockUser() {
  return useApiMutation(safetyService.block)
}

export function useUnblockUser() {
  return useApiMutation(safetyService.unblock)
}

export function useReport() {
  return useApiMutation(safetyService.report)
}
