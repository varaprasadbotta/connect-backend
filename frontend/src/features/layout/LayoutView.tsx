import { ArrowRight, Bell, Bookmark, Compass, Hash, House, LogIn, LogOut, PenLine, Search, UserRound, type LucideIcon } from "lucide-react"
import type { ReactNode } from "react"
import { Link, NavLink } from "react-router-dom"
import { routes } from "@/app/paths"
import { UserAvatar } from "@/components/Identity"
import { Button } from "@/components/ui/button"
import type { UserProfile } from "@/types/api"

export function Brand({ compact = false }: { compact?: boolean }) {
  return (
    <Link to={routes.home} aria-label="Connect home" className="inline-flex items-center gap-2.5">
      <span className="brand-mark" aria-hidden><i /><i /><i /></span>
      {!compact && <span className="text-[26px] font-bold tracking-[-.075em]">connect<span className="text-[#a891ff]">.</span></span>}
    </Link>
  )
}

type Nav = { label: string; href: string; icon: LucideIcon; end?: boolean }

export function LayoutView({ user, children, sidebar, logout, loggingOut }: {
  user: UserProfile | undefined
  children: ReactNode
  sidebar: ReactNode
  logout: () => void
  loggingOut: boolean
}) {
  const nav: Nav[] = [
    { label: "Home", href: routes.home, icon: House, end: true },
    { label: "Explore", href: routes.explore, icon: Compass },
    { label: "Search", href: routes.search, icon: Search },
    { label: "Bookmarks", href: routes.bookmarks, icon: Bookmark },
    { label: "Notifications", href: routes.notifications, icon: Bell },
    { label: "Profile", href: user ? routes.user(user.id) : routes.editProfile, icon: UserRound },
  ]

  return (
    <div className="app-shell">
      <a href="#main" className="sr-only focus:not-sr-only focus:fixed focus:z-50 focus:bg-white focus:p-3">Skip to content</a>
      <aside className="desktop-nav">
        <div className="px-2 pt-1"><Brand /></div>
        <nav aria-label="Main navigation" className="mt-10 grid gap-1.5">
          {nav.map(({ label, href, icon: Icon, end }) => (
            <NavLink key={label} to={href} end={end} className={({ isActive }) => "sidebar-link" + (isActive ? " sidebar-link-active" : "")}>
              <Icon size={19} strokeWidth={1.9} aria-hidden /> {label}
            </NavLink>
          ))}
        </nav>
        <Button asChild className="mt-7 h-11 w-full gap-2 rounded-xl bg-[#8e69f4] font-semibold text-white shadow-none hover:bg-[#a083f7]">
          <Link to={routes.compose}><PenLine size={17} /> New post</Link>
        </Button>
        <div className="mt-auto pt-8">
          {user ? (
            <div className="flex items-center gap-2 rounded-2xl border border-white/10 bg-white/5 p-2.5">
              <Link to={routes.user(user.id)} className="flex min-w-0 flex-1 items-center gap-2.5">
                <UserAvatar user={user} className="size-9" />
                <span className="min-w-0">
                  <span className="block truncate text-sm font-semibold">{user.displayName}</span>
                  <span className="block truncate text-xs text-[#b2a9ca]">@{user.username}</span>
                </span>
              </Link>
              <Button variant="ghost" size="icon" aria-label="Sign out" disabled={loggingOut} onClick={logout} className="size-8 shrink-0 text-[#cfc7e4] hover:bg-white/10 hover:text-white"><LogOut size={16} /></Button>
            </div>
          ) : (
            <Link to={routes.signIn} className="sidebar-link border border-white/10">
              <LogIn size={18} /> Sign in <ArrowRight size={15} className="ml-auto" />
            </Link>
          )}
        </div>
      </aside>

      <header className="mobile-top">
        <Brand />
        {user ? (
          <div className="flex items-center gap-1.5">
            <Button variant="ghost" size="icon" aria-label="Sign out" disabled={loggingOut} onClick={logout}><LogOut size={17} /></Button>
            <Link to={routes.user(user.id)} aria-label="Your profile"><UserAvatar user={user} className="size-8" /></Link>
          </div>
        ) : <Button variant="outline" size="sm" asChild><Link to={routes.signIn}>Sign in</Link></Button>}
      </header>

      <main id="main" className="main-content" tabIndex={-1}>{children}</main>
      <aside className="discover-sidebar" aria-label="Discovery">{sidebar}</aside>
      <nav aria-label="Mobile navigation" className="mobile-nav">
        <NavLink end to={routes.home} aria-label="Home"><House /></NavLink>
        <NavLink to={routes.explore} aria-label="Explore"><Compass /></NavLink>
        <NavLink to={routes.compose} aria-label="New post" className="mobile-compose"><PenLine /></NavLink>
        <NavLink to={routes.notifications} aria-label="Notifications"><Bell /></NavLink>
        <NavLink to={routes.bookmarks} aria-label="Bookmarks"><Bookmark /></NavLink>
      </nav>
    </div>
  )
}

export function TrendingList({ tags }: { tags: { tag: string; postCount: number }[] }) {
  return (
    <div className="divide-y divide-border">
      {tags.map(({ tag, postCount }) => (
        <Link key={tag} className="flex items-center gap-3 py-3 first:pt-0 last:pb-0 hover:text-primary" to={routes.hashtag(tag)}>
          <span className="grid size-9 shrink-0 place-items-center rounded-xl bg-[#f2edfe] text-primary"><Hash size={16} /></span>
          <span className="min-w-0 flex-1">
            <span className="block truncate text-sm font-semibold">#{tag}</span>
            <span className="block text-xs text-muted-foreground">{postCount} {postCount === 1 ? "post" : "posts"} today</span>
          </span>
          <ArrowRight size={14} className="shrink-0 text-muted-foreground" />
        </Link>
      ))}
    </div>
  )
}
