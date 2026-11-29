import { createContext, useContext } from "react"
import type { Session } from "@/lib/session"
import type { AuthResponse, UserProfile } from "@/types/api"

export const SessionContext = createContext<{
  session: Session | null
  signIn: (response: AuthResponse) => void
  signOut: () => void
  updateUser: (user: UserProfile) => void
} | null>(null)

export function useSession() {
  const context = useContext(SessionContext)
  if (!context) throw new Error("SessionProvider is missing")
  return context
}
