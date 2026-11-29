import { UsersRound } from "lucide-react"
import { useState } from "react"
import { useLocation, useNavigate, useParams } from "react-router-dom"
import { routeId, routes } from "@/app/paths"
import { useSession } from "@/app/session-context"
import { EmptyState, PagedPanel, QueryPanel } from "@/components/Feedback"
import { Identity } from "@/components/Identity"
import { PostList } from "@/features/posts/PostList"
import { ProfileView, type ProfileTab } from "@/features/profile/ProfileView"
import { ReportDialog } from "@/features/safety/ReportDialog"
import { useUserReposts } from "@/hooks/useEnhancements"
import { usePage } from "@/hooks/usePage"
import { useBlockUser, useUnblockUser } from "@/hooks/useSafety"
import { useFollow, useFollowers, useFollowing, useFollowStatus, useUnfollow } from "@/hooks/useSocial"
import { useUserPosts, useUserProfile } from "@/hooks/useUsers"
import type { UserProfile } from "@/types/api"

export function ProfileContainer() {
  const { userId, section = "posts" } = useParams()
  const id = routeId(userId)
  const query = useUserProfile(id)
  const tab = profileTab(section)
  if (id === null || tab === null) return <EmptyState title="Profile page not found" />
  return <QueryPanel query={query}>{(user) => <Profile key={id} user={user} tab={tab} />}</QueryPanel>
}

function profileTab(value: string): ProfileTab | null {
  if (value === "posts" || value === "reposts" || value === "followers" || value === "following") return value
  return null
}

type ProfileAction = "follow" | "unfollow" | "block" | "unblock"

function Profile({ user, tab }: { user: UserProfile; tab: ProfileTab }) {
  const { session } = useSession()
  const owner = session?.user.id === user.id
  const navigate = useNavigate()
  const location = useLocation()
  const follow = useFollowStatus(owner ? null : user.id, session?.user.id)
  const actions = { follow: useFollow(), unfollow: useUnfollow(), block: useBlockUser(), unblock: useUnblockUser() }
  const [reporting, setReporting] = useState(false)
  const [status, setStatus] = useState<string | null>(null)
  const [recentAction, setRecentAction] = useState<ProfileAction | null>(null)
  const [connectionsVersion, setConnectionsVersion] = useState(0)
  const pending = Object.values(actions).some((action) => action.pending)

  function requireSignIn() {
    if (session) return true
    navigate(routes.signIn, { state: { from: location.pathname } })
    return false
  }

  async function perform(action: ProfileAction) {
    if (pending || !requireSignIn()) return
    setRecentAction(action)
    setStatus(null)
    const result = await actions[action].run(user.id)
    if (!result.ok) return
    if (action === "block") setStatus("Account blocked.")
    if (action === "unblock") setStatus("Account unblocked.")
    follow.reload()
    setConnectionsVersion((previous) => previous + 1)
  }

  return (
    <>
      <ProfileView user={user} tab={tab} owner={owner} following={follow.data?.following}
        pending={pending || (Boolean(session) && !owner && follow.loading)}
        error={(recentAction && actions[recentAction].error) || follow.error} status={status}
        follow={() => void perform(follow.data?.following ? "unfollow" : "follow")}
        block={() => void perform("block")} unblock={() => void perform("unblock")}
        report={() => { if (requireSignIn()) setReporting(true) }}>
        <ProfileContent key={tab + ":" + connectionsVersion} id={user.id} tab={tab} owner={owner} />
      </ProfileView>
      {reporting && <ReportDialog targetId={user.id} targetType="USER" close={() => setReporting(false)}
        onReported={() => setStatus("Report submitted.")} />}
    </>
  )
}

function ProfileContent({ id, tab, owner }: { id: number; tab: ProfileTab; owner: boolean }) {
  const { page, size, setPage } = usePage(tab)
  const posts = useUserPosts(tab === "posts" ? id : null, page, size)
  const reposts = useUserReposts(tab === "reposts" ? id : null, page, size)
  const followers = useFollowers(tab === "followers" ? id : null, page, size)
  const following = useFollowing(tab === "following" ? id : null, page, size)
  if (tab === "posts" || tab === "reposts") {
    return <PostList query={tab === "posts" ? posts : reposts} onPage={setPage} reposted={owner && tab === "reposts"}
      empty={<EmptyState title={tab === "posts" ? "No posts yet" : "No reposts yet"} />} />
  }

  return (
    <PagedPanel query={tab === "followers" ? followers : following} onPage={setPage}
      empty={<EmptyState icon={UsersRound} title={tab === "followers" ? "No followers yet" : "This account follows nobody yet"} />}>
      {(people) => <div className="divide-y rounded-2xl border bg-card">
        {people.map((person) => <div key={person.id} className="p-4"><Identity user={person} /></div>)}
      </div>}
    </PagedPanel>
  )
}
