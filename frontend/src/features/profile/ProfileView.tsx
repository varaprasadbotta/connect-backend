import { CalendarDays, Ellipsis, Flag, Pencil, ShieldBan, ShieldCheck, UserPlus } from "lucide-react"
import type { ReactNode } from "react"
import { Link } from "react-router-dom"
import { routes } from "@/app/paths"
import { Notice } from "@/components/Feedback"
import { UserAvatar } from "@/components/Identity"
import { SectionTabs } from "@/components/SectionTabs"
import { Button } from "@/components/ui/button"
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuSeparator, DropdownMenuTrigger } from "@/components/ui/dropdown-menu"
import { fullDate } from "@/lib/format"
import type { UserProfile } from "@/types/api"

export type ProfileTab = "posts" | "reposts" | "followers" | "following"

export function ProfileView({ user, tab, owner, following, pending, error, status, follow, block, unblock, report, children }: {
  user: UserProfile
  tab: ProfileTab
  owner: boolean
  following: boolean | undefined
  pending: boolean
  error: string | null
  status: string | null
  follow: () => void
  block: () => void
  unblock: () => void
  report: () => void
  children: ReactNode
}) {
  return (
    <>
      <section className="mb-4 overflow-hidden rounded-[22px] border bg-card">
        <div className="profile-cover" aria-hidden />
        <div className="relative px-4 pb-5 sm:px-6">
          <div className="flex min-h-13 justify-end gap-2 pt-3">
            <div className="absolute -top-9 left-4 rounded-full border-4 border-card sm:left-6">
              <UserAvatar user={user} className="size-17 text-xl sm:size-19" />
            </div>
            {owner
              ? <Button asChild variant="outline" size="sm"><Link to={routes.editProfile}><Pencil /> Edit profile</Link></Button>
              : <>
                  <Button size="sm" variant={following ? "outline" : "default"} disabled={pending} onClick={follow}>
                    {!following && <UserPlus />} {following ? "Unfollow" : "Follow"}
                  </Button>
                  <DropdownMenu modal={false}>
                    <DropdownMenuTrigger asChild><Button variant="outline" size="icon" className="size-8" aria-label="More profile actions"><Ellipsis /></Button></DropdownMenuTrigger>
                    <DropdownMenuContent align="end">
                      <DropdownMenuItem disabled={pending} onSelect={block}><ShieldBan /> Block account</DropdownMenuItem>
                      <DropdownMenuItem disabled={pending} onSelect={unblock}><ShieldCheck /> Unblock account</DropdownMenuItem>
                      <DropdownMenuSeparator />
                      <DropdownMenuItem onSelect={report}><Flag /> Report account</DropdownMenuItem>
                    </DropdownMenuContent>
                  </DropdownMenu>
                </>}
          </div>
          <h1 className="break-words text-2xl font-bold tracking-tight sm:text-3xl">{user.displayName}</h1>
          <p className="text-sm text-muted-foreground">@{user.username}</p>
          {user.bio && <p className="mt-3 whitespace-pre-wrap break-words text-[15px]">{user.bio}</p>}
          <p className="mt-3 flex items-center gap-1.5 text-xs text-muted-foreground"><CalendarDays size={15} /> Joined {fullDate(user.createdAt)}</p>
          {status && <p role="status" className="mt-2 text-sm font-medium text-primary">{status}</p>}
          {error && <div className="mt-2"><Notice message={error} /></div>}
        </div>
      </section>
      <SectionTabs label="Profile" tabs={[
        { label: "Posts", to: routes.user(user.id), selected: tab === "posts" },
        { label: "Reposts", to: routes.user(user.id, "reposts"), selected: tab === "reposts" },
        { label: "Followers", to: routes.user(user.id, "followers"), selected: tab === "followers" },
        { label: "Following", to: routes.user(user.id, "following"), selected: tab === "following" },
      ]} />
      {children}
    </>
  )
}
