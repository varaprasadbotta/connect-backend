import { useState } from "react"

export function usePage(scope: string, size = 10) {
  const [selection, setSelection] = useState({ scope, page: 0 })
  const page = selection.scope === scope ? selection.page : 0
  return {
    page,
    size,
    setPage: (next: number) => setSelection({ scope, page: Math.max(next, 0) }),
  }
}
