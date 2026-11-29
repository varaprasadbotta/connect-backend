import { Search } from "lucide-react"
import { useState, type FormEvent } from "react"
import { useNavigate } from "react-router-dom"
import { routes } from "@/app/paths"
import { Input } from "@/components/ui/input"

export function SearchBox({ initialQuery = "" }: { initialQuery?: string }) {
  const [query, setQuery] = useState(initialQuery)
  const navigate = useNavigate()

  function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const term = query.trim()
    if (term) navigate({ pathname: routes.search, search: new URLSearchParams({ q: term }).toString() })
  }

  return (
    <form role="search" onSubmit={submit} className="relative">
      <Search size={17} aria-hidden className="pointer-events-none absolute top-1/2 left-3.5 -translate-y-1/2 text-muted-foreground" />
      <Input aria-label="Search Connect" type="search" value={query} maxLength={100}
        onChange={(event) => setQuery(event.target.value)} placeholder="Search Connect"
        className="h-11 rounded-xl border-border bg-card pl-10 text-sm shadow-none" />
    </form>
  )
}
