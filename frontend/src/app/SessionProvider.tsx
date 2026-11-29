import { useCallback, useEffect, useState, type ReactNode } from "react"
import { SessionContext } from "@/app/session-context"
import { createSession, getSession, saveSession, sessionExpiredEvent, type Session } from "@/lib/session"
import type { AuthResponse, UserProfile } from "@/types/api"

export function SessionProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState(getSession)
  const changeSession = useCallback((next: Session | null) => {
    saveSession(next)
    setSession(next)
  }, [])
  const signOut = useCallback(() => changeSession(null), [changeSession])

  useEffect(() => {
    window.addEventListener(sessionExpiredEvent, signOut)
    const timer = session
      ? window.setTimeout(signOut, Math.max(0, session.expiresAt - Date.now()))
      : undefined
    return () => {
      window.removeEventListener(sessionExpiredEvent, signOut)
      window.clearTimeout(timer)
    }
  }, [session, signOut])

  function signIn(response: AuthResponse) {
    changeSession(createSession(response))
  }

  function updateUser(user: UserProfile) {
    const current = getSession()
    if (current?.user.id === user.id) changeSession({ ...current, user })
  }

  return <SessionContext.Provider value={{ session, signIn, signOut, updateUser }}>{children}</SessionContext.Provider>
}
