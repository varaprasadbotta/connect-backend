import { ArrowLeft, ArrowRight, CircleAlert, MessageCircle, type LucideIcon } from "lucide-react"
import type { ReactNode } from "react"
import { Button } from "@/components/ui/button"
import { Skeleton } from "@/components/ui/skeleton"
import type { Query } from "@/hooks/useApi"
import type { Page } from "@/types/api"

export function PageHeading({ title, description, action }: { title: string; description?: string; action?: ReactNode }) {
  return (
    <header className="mb-6 flex items-end justify-between gap-4">
      <div className="min-w-0">
        <h1 className="break-words text-[clamp(1.85rem,4vw,2.45rem)] font-bold tracking-[-.055em]">{title}</h1>
        {description && <p className="mt-1 text-[14px] text-muted-foreground">{description}</p>}
      </div>
      {action}
    </header>
  )
}

export function Notice({ message, retry }: { message: string | null | undefined; retry?: () => void }) {
  if (!message) return null
  return (
    <div role="alert" className="flex items-start gap-2.5 rounded-xl border border-red-200 bg-red-50 px-3.5 py-3 text-sm text-red-800">
      <CircleAlert size={16} className="mt-0.5 shrink-0" />
      <div className="min-w-0 flex-1 break-words">{message}</div>
      {retry && <button type="button" className="shrink-0 font-semibold underline" onClick={retry}>Retry</button>}
    </div>
  )
}

export function EmptyState({ title, description, icon: Icon = MessageCircle, action }: {
  title: string; description?: string; icon?: LucideIcon; action?: ReactNode
}) {
  return (
    <section className="flex flex-col items-center rounded-[20px] border border-border bg-card px-6 py-12 text-center sm:py-15">
      <div className="mb-4 grid size-14 place-items-center rounded-2xl border border-[#e5dbfc] bg-[#f3edff] text-primary">
        <Icon size={25} strokeWidth={1.7} />
      </div>
      <h2 className="text-lg font-semibold tracking-tight">{title}</h2>
      {description && <p className="mt-1.5 max-w-xs text-sm leading-relaxed text-muted-foreground">{description}</p>}
      {action && <div className="mt-5">{action}</div>}
    </section>
  )
}

export function LoadingCards() {
  return (
    <div role="status" aria-label="Loading" className="grid gap-3">
      {[1, 2].map((index) => (
        <div key={index} className="rounded-2xl border bg-card p-5">
          <div className="flex items-center gap-3"><Skeleton className="size-10 rounded-full" /><Skeleton className="h-4 w-32" /></div>
          <Skeleton className="mt-4 h-4 w-3/4" />
          <Skeleton className="mt-2 h-4 w-1/2" />
        </div>
      ))}
    </div>
  )
}

export function QueryPanel<T>({ query, children }: { query: Query<T>; children: (item: T) => ReactNode }) {
  if (query.loading && query.data === null) return <LoadingCards />
  return (
    <div className="grid gap-3">
      <Notice message={query.error} retry={query.reload} />
      {query.data !== null && children(query.data)}
    </div>
  )
}

export function PagedPanel<T>({ query, onPage, empty, children }: {
  query: Query<Page<T>>
  onPage: (page: number) => void
  empty: ReactNode
  children: (items: T[]) => ReactNode
}) {
  return (
    <QueryPanel query={query}>
      {({ items, page, hasNext }) => (
        <>
          {items.length ? children(items) : empty}
          {(page > 0 || hasNext) && (
            <nav aria-label="Pagination" className="flex items-center justify-between gap-2 pt-2">
              <Button variant="outline" size="sm" disabled={page === 0 || query.loading} onClick={() => onPage(page - 1)}><ArrowLeft /> Previous</Button>
              <span className="text-xs text-muted-foreground">Page {page + 1}</span>
              <Button variant="outline" size="sm" disabled={!hasNext || query.loading} onClick={() => onPage(page + 1)}>Next <ArrowRight /></Button>
            </nav>
          )}
        </>
      )}
    </QueryPanel>
  )
}
