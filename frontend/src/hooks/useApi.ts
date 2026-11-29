import { useCallback, useEffect, useRef, useState } from "react"
import { apiErrorMessage } from "@/api/client"

export type Query<T> = {
  data: T | null
  loading: boolean
  error: string | null
  reload: () => void
}

export function useApiQuery<T>(key: string | null, load: (signal: AbortSignal) => Promise<T>): Query<T> {
  const [revision, setRevision] = useState(0)
  const [state, setState] = useState<Omit<Query<T>, "reload"> & { key: string } | null>(null)
  const reload = useCallback(() => setRevision((current) => current + 1), [])

  useEffect(() => {
    if (key === null) return
    const controller = new AbortController()
    setState((previous) => ({
      key, data: previous?.key === key ? previous.data : null, error: null, loading: true,
    }))
    void load(controller.signal).then(
      (data) => {
        if (!controller.signal.aborted) setState({ key, data, error: null, loading: false })
      },
      (error: unknown) => {
        if (!controller.signal.aborted) {
          setState((previous) => ({
            key, data: previous?.key === key ? previous.data : null, error: apiErrorMessage(error), loading: false,
          }))
        }
      },
    )
    return () => controller.abort()
  }, [key, load, revision])

  if (key !== null && state?.key === key) return { ...state, reload }
  return { data: null, loading: key !== null, error: null, reload }
}

type MutationResult<T> = { ok: true; data: T } | { ok: false }

export function useApiMutation<Args extends unknown[], T>(request: (...args: Args) => Promise<T>) {
  const [pending, setPending] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const running = useRef(false)

  async function run(...args: Args): Promise<MutationResult<T>> {
    if (running.current) return { ok: false }
    running.current = true
    setPending(true)
    setError(null)
    try {
      return { ok: true, data: await request(...args) }
    } catch (error) {
      setError(apiErrorMessage(error))
      return { ok: false }
    } finally {
      running.current = false
      setPending(false)
    }
  }

  return { run, pending, error }
}
