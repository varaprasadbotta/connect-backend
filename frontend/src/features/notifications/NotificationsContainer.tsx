import { Bell, Check, Heart, MessageCircle, Reply, UserPlus } from "lucide-react"
import { Link } from "react-router-dom"
import { routes } from "@/app/paths"
import { useSession } from "@/app/session-context"
import { EmptyState, Notice, PagedPanel, PageHeading } from "@/components/Feedback"
import { Button } from "@/components/ui/button"
import { useMarkNotificationRead, useNotifications } from "@/hooks/useNotifications"
import { usePage } from "@/hooks/usePage"
import { fullDate, postTime } from "@/lib/format"
import type { Notification } from "@/types/api"

const notificationTypes = {
  FOLLOW: { action: "followed you", icon: UserPlus },
  LIKE: { action: "liked your post", icon: Heart },
  COMMENT: { action: "commented on your post", icon: MessageCircle },
  REPLY: { action: "replied to your comment", icon: Reply },
}

export function NotificationsContainer() {
  const { session } = useSession()
  const { page, size, setPage } = usePage("notifications")
  const notifications = useNotifications(session?.user.id, page, size)
  const markRead = useMarkNotificationRead()

  async function read(id: number) {
    const result = await markRead.run(id)
    if (result.ok) notifications.reload()
  }

  return <>
    <PageHeading title="Notifications" />
    {markRead.error && <div className="mb-4"><Notice message={markRead.error} /></div>}
    <PagedPanel query={notifications} onPage={setPage} empty={<EmptyState icon={Bell} title="You’re all caught up" description="New follows, likes, and replies will appear here." />}>
      {(items) => <NotificationList items={items} markRead={(id) => void read(id)} pending={markRead.pending} />}
    </PagedPanel>
  </>
}

function NotificationList({ items, markRead, pending }: {
  items: Notification[]
  markRead: (id: number) => void
  pending: boolean
}) {
  return (
    <div className="divide-y overflow-hidden rounded-2xl border bg-card">
      {items.map((notice) => {
        const { action, icon: Icon } = notificationTypes[notice.type]
        return (
          <article className={"flex items-start gap-3 p-4 " + (!notice.readAt ? "bg-[#fbf8ff]" : "")} key={notice.id}>
            <span className="grid size-9 shrink-0 place-items-center rounded-xl bg-[#f2edfe] text-primary"><Icon size={16} /></span>
            <div className="min-w-0 flex-1">
              <p className="text-sm"><Link className="font-semibold hover:text-primary" to={routes.user(notice.actor.id)}>{notice.actor.displayName}</Link> {action}.</p>
              <time className="text-xs text-muted-foreground" title={fullDate(notice.createdAt)} dateTime={notice.createdAt}>{postTime(notice.createdAt)}</time>
              {notice.postId && <Link className="ml-2 text-xs font-semibold text-primary" to={routes.post(notice.postId)}>View post</Link>}
            </div>
            {!notice.readAt && <Button variant="outline" size="sm" disabled={pending} onClick={() => markRead(notice.id)}><Check /> <span className="hidden sm:inline">Mark as read</span><span className="sr-only sm:hidden">Mark as read</span></Button>}
          </article>
        )
      })}
    </div>
  )
}
