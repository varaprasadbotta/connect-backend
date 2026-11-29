import type { AuthResponse, UserProfile } from "@/types/api"

export interface Session {
  accessToken: string
  expiresAt: number
  user: UserProfile
}

const key = "connect.session"
export const sessionExpiredEvent = "connect:session-expired"

function restoreSession(): Session | null {
  try {
    const raw = sessionStorage.getItem(key)
    if (!raw) return null
    const saved = JSON.parse(raw) as Partial<Session> | null
    if (saved?.accessToken && saved.user && saved.expiresAt && saved.expiresAt > Date.now()) {
      return saved as Session
    }
    sessionStorage.removeItem(key)
  } catch {
    // The session can still live in memory when browser storage is unavailable.
  }
  return null
}

let currentSession = restoreSession()

export function getSession() {
  return currentSession
}

export function saveSession(session: Session | null) {
  currentSession = session
  try {
    if (session) sessionStorage.setItem(key, JSON.stringify(session))
    else sessionStorage.removeItem(key)
  } catch {
    // Keep in-memory authentication available.
  }
}

export function createSession(response: AuthResponse): Session {
  return {
    accessToken: response.accessToken,
    expiresAt: Date.now() + response.expiresIn * 1000,
    user: response.user,
  }
}
