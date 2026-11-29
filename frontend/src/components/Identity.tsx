import { Link } from "react-router-dom"
import { Avatar, AvatarFallback } from "@/components/ui/avatar"
import { routes } from "@/app/paths"
import type { UserSummary } from "@/types/api"

const avatars = [
  "bg-[#efe8ff] text-[#6131bd]",
  "bg-[#dff5ed] text-[#267459]",
  "bg-[#fde9ed] text-[#a74163]",
  "bg-[#fff0d9] text-[#92551c]",
  "bg-[#e3eeff] text-[#365ca9]",
]

export function UserAvatar({ user, className = "size-11" }: { user: UserSummary; className?: string }) {
  const initials = user.displayName.trim().split(/\s+/).slice(0, 2)
    .map((word) => Array.from(word)[0]).join("").toLocaleUpperCase()
  return (
    <Avatar className={className} aria-hidden>
      <AvatarFallback className={avatars[user.id % avatars.length] + " font-semibold"}>{initials}</AvatarFallback>
    </Avatar>
  )
}

export function Identity({ user, detail = "@" + user.username }: { user: UserSummary; detail?: string }) {
  return (
    <Link className="group flex min-w-0 items-center gap-3" to={routes.user(user.id)}>
      <UserAvatar user={user} />
      <span className="min-w-0">
        <span className="block truncate font-semibold text-foreground group-hover:text-primary">{user.displayName}</span>
        <span className="block truncate text-sm text-muted-foreground">{detail}</span>
      </span>
    </Link>
  )
}
