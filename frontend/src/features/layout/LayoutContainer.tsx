import { ArrowUpRight, TrendingUp, UsersRound } from "lucide-react"
import { Link, Outlet, useLocation, useNavigate } from "react-router-dom"
import { routes } from "@/app/paths"
import { useSession } from "@/app/session-context"
import { Notice } from "@/components/Feedback"
import { Button } from "@/components/ui/button"
import { useLogout } from "@/hooks/useAuth"
import { useTrendingHashtags } from "@/hooks/useEnhancements"
import { LayoutView, TrendingList } from "@/features/layout/LayoutView"
import { SearchBox } from "@/features/layout/SearchBox"

export function LayoutContainer() {
  const { session, signOut } = useSession()
  const logout = useLogout()
  const navigate = useNavigate()
  const location = useLocation()
  const trending = useTrendingHashtags(0, 5)

  async function handleLogout() {
    await logout.run()
    signOut()
    navigate(routes.signIn, { replace: true })
  }

  const sidebar = (
    <div className="grid gap-4">
      <SearchBox key={location.search} initialQuery={new URLSearchParams(location.search).get("q") || ""} />
      <section className="rounded-2xl border bg-card p-4.5">
        <div className="mb-4 flex items-center gap-2.5">
          <TrendingUp size={18} className="text-primary" />
          <h2 className="text-[15px] font-semibold tracking-tight">Trending topics</h2>
        </div>
        <Notice message={trending.error} retry={trending.reload} />
        {trending.loading && !trending.data && <p className="text-sm text-muted-foreground">Loading trends…</p>}
        {trending.data && (trending.data.items.length
          ? <TrendingList tags={trending.data.items} />
          : <p className="text-sm leading-relaxed text-muted-foreground">Hashtags with recent posts will appear here.</p>)}
        {trending.data?.hasNext && (
          <Link className="mt-4 inline-flex items-center gap-1 text-sm font-semibold text-primary" to={routes.trending}>View all <ArrowUpRight size={14} /></Link>
        )}
      </section>
      {!session && (
        <section className="join-panel">
          <span className="mb-3 grid size-9 place-items-center rounded-xl bg-white/15"><UsersRound size={18} /></span>
          <h2 className="text-[18px] font-semibold tracking-tight">Join Connect</h2>
          <p className="mt-1 text-sm leading-relaxed text-[#efebff]">Follow people you care about and start sharing your own posts.</p>
          <Button asChild size="sm" className="mt-4 rounded-lg bg-white text-[#5832b8] hover:bg-[#f1ebff]">
            <Link to={routes.register}>Create account <ArrowUpRight size={14} /></Link>
          </Button>
        </section>
      )}
    </div>
  )

  return (
    <LayoutView user={session?.user} sidebar={sidebar} logout={() => void handleLogout()} loggingOut={logout.pending}>
      <Outlet />
    </LayoutView>
  )
}
