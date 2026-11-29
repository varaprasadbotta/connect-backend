import { Bookmark, Ellipsis, Flag, Heart, MessageCircle, PenLine, Repeat2, Trash2 } from "lucide-react"
import { Link } from "react-router-dom"
import { routes } from "@/app/paths"
import { Notice } from "@/components/Feedback"
import { UserAvatar } from "@/components/Identity"
import { Button } from "@/components/ui/button"
import { Card } from "@/components/ui/card"
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuSeparator, DropdownMenuTrigger } from "@/components/ui/dropdown-menu"
import { PostMedia, PostText } from "@/features/posts/PostBody"
import { fullDate, postTime } from "@/lib/format"
import type { Post } from "@/types/api"

export type Reaction = "like" | "unlike" | "repost" | "removeRepost" | "bookmark" | "removeBookmark"

export function PostCardView({ post, owner, pending, liked, reposted, bookmarked, error, status, react, report, remove }: {
  post: Post
  owner: boolean
  pending: boolean
  liked: boolean
  reposted: boolean
  bookmarked: boolean
  error: string | null
  status: string | null
  react: (action: Reaction) => void
  report: () => void
  remove: () => void
}) {
  return (
    <Card className="gap-0 rounded-[18px] border-border p-4 shadow-none sm:p-[18px]">
      <div className="flex items-start gap-3">
        <Link to={routes.user(post.author.id)} aria-label={"Profile of " + post.author.displayName}>
          <UserAvatar user={post.author} />
        </Link>
        <div className="min-w-0 flex-1">
          <div className="flex flex-wrap items-center gap-x-2 gap-y-0.5 pt-0.5 text-[13px] text-muted-foreground">
            <Link to={routes.user(post.author.id)} className="max-w-full truncate text-[14px] font-semibold text-foreground hover:text-primary">{post.author.displayName}</Link>
            <span className="max-w-full truncate">@{post.author.username}</span>
            <span aria-hidden>·</span>
            <Link to={routes.post(post.id)} title={fullDate(post.createdAt)} className="hover:text-primary">
              <time dateTime={post.createdAt}>{postTime(post.createdAt)}</time>
            </Link>
            {post.updatedAt && <span className="text-xs">Edited</span>}
          </div>
          <div className="mt-1.5"><PostText content={post.content} /></div>
          <PostMedia media={post.media ?? []} />
          <div className="mt-3 flex max-w-[310px] items-center justify-between gap-2">
            <Button size="icon" variant="ghost" className="post-action" asChild>
              <Link to={routes.post(post.id)} aria-label="View comments" title="View comments"><MessageCircle /></Link>
            </Button>
            <Button size="icon" variant="ghost" className="post-action" aria-label={reposted ? "Undo repost" : "Repost"}
              title={reposted ? "Undo repost" : "Repost"} aria-pressed={reposted} disabled={pending}
              onClick={() => react(reposted ? "removeRepost" : "repost")}><Repeat2 /></Button>
            <Button size="icon" variant="ghost" className="post-action" aria-label={liked ? "Unlike post" : "Like post"}
              title={liked ? "Unlike post" : "Like post"} aria-pressed={liked} disabled={pending}
              onClick={() => react(liked ? "unlike" : "like")}><Heart className={liked ? "fill-current" : undefined} /></Button>
            <Button size="icon" variant="ghost" className="post-action" aria-label={bookmarked ? "Remove bookmark" : "Bookmark post"}
              title={bookmarked ? "Remove bookmark" : "Bookmark post"} aria-pressed={bookmarked} disabled={pending}
              onClick={() => react(bookmarked ? "removeBookmark" : "bookmark")}><Bookmark className={bookmarked ? "fill-current" : undefined} /></Button>
          </div>
          <Notice message={error} />
          {status && <p role="status" className="mt-1.5 text-xs font-medium text-primary">{status}</p>}
        </div>
        <DropdownMenu modal={false}>
          <DropdownMenuTrigger asChild>
            <Button size="icon" variant="ghost" className="size-8 shrink-0 text-muted-foreground" aria-label="More post actions"><Ellipsis /></Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end">
            <DropdownMenuItem disabled={pending} onSelect={() => react("unlike")}><Heart /> Unlike post</DropdownMenuItem>
            <DropdownMenuItem disabled={pending} onSelect={() => react("removeRepost")}><Repeat2 /> Undo repost</DropdownMenuItem>
            <DropdownMenuItem disabled={pending} onSelect={() => react("removeBookmark")}><Bookmark /> Remove bookmark</DropdownMenuItem>
            <DropdownMenuSeparator />
            {owner ? (
              <>
                <DropdownMenuItem asChild><Link to={routes.editPost(post.id)}><PenLine /> Edit post</Link></DropdownMenuItem>
                <DropdownMenuItem variant="destructive" onSelect={remove}><Trash2 /> Delete post</DropdownMenuItem>
              </>
            ) : <DropdownMenuItem onSelect={report}><Flag /> Report post</DropdownMenuItem>}
          </DropdownMenuContent>
        </DropdownMenu>
      </div>
    </Card>
  )
}
