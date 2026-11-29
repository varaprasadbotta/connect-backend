import { MessageCircle, Reply, X } from "lucide-react"
import type { FormEvent } from "react"
import { Link } from "react-router-dom"
import { EmptyState, Notice, PagedPanel } from "@/components/Feedback"
import { UserAvatar } from "@/components/Identity"
import { Button } from "@/components/ui/button"
import { Card } from "@/components/ui/card"
import { Textarea } from "@/components/ui/textarea"
import { routes } from "@/app/paths"
import { PostText } from "@/features/posts/PostBody"
import type { Query } from "@/hooks/useApi"
import { fullDate, postTime } from "@/lib/format"
import type { Comment, Page, UserProfile } from "@/types/api"

export function CommentsView({ query, user, postId, content, parent, error, pending,
  onContent, onReply, onClearReply, onSubmit, onPage }: {
  query: Query<Page<Comment>>
  user?: UserProfile
  postId: number
  content: string
  parent: Comment | null
  error: string | null
  pending: boolean
  onContent: (text: string) => void
  onReply: (comment: Comment) => void
  onClearReply: () => void
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
  onPage: (page: number) => void
}) {
  return (
    <section className="mt-6 grid gap-3">
      <h2 className="text-lg font-semibold tracking-tight">Conversation</h2>
      <Card className="gap-3 rounded-[18px] p-4 shadow-none">
        {user ? (
          <form className="grid gap-3" onSubmit={onSubmit}>
            {parent && <div className="flex items-center justify-between text-sm text-muted-foreground">
              <span>Replying to @{parent.author.username}</span>
              <Button variant="ghost" size="icon" type="button" className="size-7" aria-label="Cancel reply" disabled={pending} onClick={onClearReply}><X /></Button>
            </div>}
            <Textarea id="comment-content" aria-label="Comment" value={content} required maxLength={280}
              placeholder={parent ? "Write a reply" : "Add to the conversation…"} disabled={pending}
              onChange={(event) => onContent(event.target.value)} />
            <Notice message={error} />
            <div className="flex items-center justify-between text-xs text-muted-foreground">
              {content.length}/280
              <Button size="sm" type="submit" disabled={pending || !content.trim()}>{pending ? "Sending…" : "Reply"}</Button>
            </div>
          </form>
        ) : (
          <p className="text-sm text-muted-foreground">
            <Link className="font-semibold text-primary hover:underline" to={routes.signIn} state={{ from: routes.post(postId) }}>Sign in</Link> to join the conversation.
          </p>
        )}
      </Card>
      <PagedPanel query={query} onPage={onPage}
        empty={<EmptyState icon={MessageCircle} title="No replies yet" description="Be the first to respond." />}>
        {(comments) => (
          <Card className="divide-y divide-border rounded-[18px] py-0 shadow-none">
            {comments.map((comment) => (
              <article key={comment.id} id={"comment-" + comment.id} className="flex items-start gap-3 p-4">
                <Link to={routes.user(comment.author.id)} aria-label={"Profile of " + comment.author.displayName}>
                  <UserAvatar user={comment.author} className="size-9" />
                </Link>
                <div className="min-w-0 flex-1">
                  <div className="flex flex-wrap gap-x-2 text-sm text-muted-foreground">
                    <Link to={routes.user(comment.author.id)} className="font-semibold text-foreground hover:text-primary">{comment.author.displayName}</Link>
                    <time dateTime={comment.createdAt} title={fullDate(comment.createdAt)}>{postTime(comment.createdAt)}</time>
                  </div>
                  {comment.parentCommentId && (
                    <a className="mb-0.5 inline-flex items-center gap-1 text-xs text-muted-foreground hover:text-primary"
                      href={"#comment-" + comment.parentCommentId}><Reply size={13} /> In reply to comment {comment.parentCommentId}</a>
                  )}
                  <PostText content={comment.content} />
                  <button type="button" onClick={() => onReply(comment)} className="mt-1.5 text-xs font-semibold text-primary hover:underline">Reply</button>
                </div>
              </article>
            ))}
          </Card>
        )}
      </PagedPanel>
    </section>
  )
}
