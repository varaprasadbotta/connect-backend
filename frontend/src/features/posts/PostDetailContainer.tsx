import { ArrowLeft } from "lucide-react"
import { useState, type FormEvent } from "react"
import { Link, useNavigate, useParams } from "react-router-dom"
import { routeId, routes } from "@/app/paths"
import { useSession } from "@/app/session-context"
import { EmptyState, PageHeading, QueryPanel } from "@/components/Feedback"
import { Button } from "@/components/ui/button"
import { CommentsView } from "@/features/posts/CommentsView"
import { PostCardContainer } from "@/features/posts/PostCardContainer"
import { useComments, useCreateComment } from "@/hooks/useInteractions"
import { usePage } from "@/hooks/usePage"
import { usePost } from "@/hooks/usePosts"
import type { Comment } from "@/types/api"

export function PostDetailContainer() {
  const { postId } = useParams()
  const id = routeId(postId)
  const post = usePost(id)
  const navigate = useNavigate()
  if (id === null) return <EmptyState title="Post not found" />

  return (
    <>
      <PageHeading title="Post" action={<Button variant="ghost" asChild><Link to={routes.home}><ArrowLeft /> Home</Link></Button>} />
      <QueryPanel query={post}>
        {(data) => (
          <>
            <PostCardContainer key={data.id} post={data} onDelete={() => navigate(routes.home, { replace: true })} />
            <CommentsContainer key={data.id} postId={data.id} />
          </>
        )}
      </QueryPanel>
    </>
  )
}

function CommentsContainer({ postId }: { postId: number }) {
  const { session } = useSession()
  const navigate = useNavigate()
  const [content, setContent] = useState("")
  const [parent, setParent] = useState<Comment | null>(null)
  const { page, size, setPage } = usePage("comments:" + postId)
  const comments = useComments(postId, page, size)
  const create = useCreateComment()

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!content.trim()) return
    const result = await create.run(postId, { content: content.trim(), parentCommentId: parent?.id })
    if (result.ok) {
      setContent("")
      setParent(null)
      if (page === 0) comments.reload()
      else setPage(0)
    }
  }

  function reply(comment: Comment) {
    if (!session) {
      navigate(routes.signIn, { state: { from: routes.post(postId) } })
      return
    }
    setParent(comment)
    document.getElementById("comment-content")?.focus()
  }

  return <CommentsView query={comments} user={session?.user} postId={postId}
    content={content} parent={parent} pending={create.pending} error={create.error}
    onContent={setContent} onReply={reply} onClearReply={() => setParent(null)}
    onSubmit={(event) => void submit(event)} onPage={setPage} />
}
