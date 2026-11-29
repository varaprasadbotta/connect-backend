import { useState } from "react"
import { useLocation, useNavigate } from "react-router-dom"
import { routes } from "@/app/paths"
import { useSession } from "@/app/session-context"
import { Notice } from "@/components/Feedback"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { PostCardView, type Reaction } from "@/features/posts/PostCardView"
import { ReportDialog } from "@/features/safety/ReportDialog"
import { useRemoveRepost, useRepost } from "@/hooks/useEnhancements"
import { useBookmarkPost, useLikePost, useRemoveBookmark, useUnlikePost } from "@/hooks/useInteractions"
import { useDeletePost } from "@/hooks/usePosts"
import type { Post } from "@/types/api"

const announcements: Record<Reaction, string> = {
  like: "Post liked.",
  unlike: "Like removed.",
  repost: "Post reposted.",
  removeRepost: "Repost removed.",
  bookmark: "Post bookmarked.",
  removeBookmark: "Bookmark removed.",
}

export function PostCardContainer({ post, bookmarked = false, reposted = false, onDelete, onRemoveBookmark, onRemoveRepost }: {
  post: Post
  bookmarked?: boolean
  reposted?: boolean
  onDelete?: () => void
  onRemoveBookmark?: () => void
  onRemoveRepost?: () => void
}) {
  const { session } = useSession()
  const navigate = useNavigate()
  const location = useLocation()
  const [liked, setLiked] = useState(false)
  const [hasReposted, setReposted] = useState(reposted)
  const [saved, setSaved] = useState(bookmarked)
  const [removed, setRemoved] = useState(false)
  const [dialog, setDialog] = useState<"report" | "delete" | null>(null)
  const [status, setStatus] = useState<string | null>(null)
  const [lastReaction, setLastReaction] = useState<Reaction | null>(null)
  const reactions = {
    like: useLikePost(), unlike: useUnlikePost(),
    repost: useRepost(), removeRepost: useRemoveRepost(),
    bookmark: useBookmarkPost(), removeBookmark: useRemoveBookmark(),
  }
  const deletion = useDeletePost()
  const pending = Object.values(reactions).some((action) => action.pending) || deletion.pending

  function requireSignIn() {
    if (session) return true
    navigate(routes.signIn, { state: { from: location.pathname + location.search } })
    return false
  }

  async function react(action: Reaction) {
    if (pending || !requireSignIn()) return
    setLastReaction(action)
    setStatus(null)
    const result = await reactions[action].run(post.id)
    if (!result.ok) return
    setStatus(announcements[action])
    if (action === "like" || action === "unlike") setLiked(action === "like")
    if (action === "repost" || action === "removeRepost") setReposted(action === "repost")
    if (action === "bookmark" || action === "removeBookmark") setSaved(action === "bookmark")
    if (action === "removeBookmark") onRemoveBookmark?.()
    if (action === "removeRepost") onRemoveRepost?.()
  }

  async function remove() {
    const result = await deletion.run(post.id)
    if (result.ok) {
      setDialog(null)
      setRemoved(true)
      onDelete?.()
    }
  }

  if (removed) return null

  return (
    <>
      <PostCardView post={post} owner={session?.user.id === post.author.id} pending={pending} liked={liked}
        reposted={hasReposted} bookmarked={saved} error={lastReaction ? reactions[lastReaction].error : null}
        status={status} react={(action) => void react(action)} remove={() => setDialog("delete")}
        report={() => { if (requireSignIn()) setDialog("report") }} />
      {dialog === "report" && <ReportDialog targetId={post.id} targetType="POST"
        close={() => setDialog(null)} onReported={() => setStatus("Report submitted.")} />}
      {dialog === "delete" && (
        <Dialog open onOpenChange={(open) => { if (!open && !deletion.pending) setDialog(null) }}>
          <DialogContent>
            <DialogHeader>
              <DialogTitle>Delete this post?</DialogTitle>
              <DialogDescription>The post and its comments will be removed.</DialogDescription>
            </DialogHeader>
            <Notice message={deletion.error} />
            <DialogFooter>
              <Button variant="outline" disabled={deletion.pending} onClick={() => setDialog(null)}>Cancel</Button>
              <Button variant="destructive" disabled={deletion.pending} onClick={() => void remove()}>{deletion.pending ? "Deleting…" : "Delete post"}</Button>
            </DialogFooter>
          </DialogContent>
        </Dialog>
      )}
    </>
  )
}
