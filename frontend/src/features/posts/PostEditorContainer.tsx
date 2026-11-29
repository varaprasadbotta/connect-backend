import { useState, type FormEvent } from "react"
import { useNavigate, useParams } from "react-router-dom"
import { routeId, routes } from "@/app/paths"
import { useSession } from "@/app/session-context"
import { EmptyState, QueryPanel } from "@/components/Feedback"
import { PostEditorView } from "@/features/posts/PostEditorView"
import { useUploadMedia } from "@/hooks/useMedia"
import { useCreatePost, usePost, useUpdatePost } from "@/hooks/usePosts"
import { maxMediaBytes, maxMediaMiB } from "@/lib/media"
import { getSession } from "@/lib/session"
import type { Post } from "@/types/api"

export function PostEditorContainer({ editing = false }: { editing?: boolean }) {
  const { postId } = useParams()
  const id = editing ? routeId(postId) : null
  const query = usePost(id)
  const { session } = useSession()
  if (!session) return null
  if (!editing) return <PostEditor />
  if (id === null) return <EmptyState title="Post not found" />
  return (
    <QueryPanel query={query}>
      {(post) => post.author.id === session.user.id ? <PostEditor key={post.id} post={post} /> :
        <EmptyState title="You can only edit your own posts" />}
    </QueryPanel>
  )
}

type Attachment = { file: File; uploadedId?: number }
const allowedTypes = new Set(["image/jpeg", "image/png", "image/webp"])

function PostEditor({ post }: { post?: Post }) {
  const [content, setContent] = useState(post?.content ?? "")
  const [attachments, setAttachments] = useState<Attachment[]>([])
  const [submitting, setSubmitting] = useState(false)
  const [fileError, setFileError] = useState<string | null>(null)
  const [uploadFailed, setUploadFailed] = useState(false)
  const upload = useUploadMedia()
  const create = useCreatePost()
  const update = useUpdatePost()
  const { session } = useSession()
  const navigate = useNavigate()
  if (!session) return null
  const accessToken = session.accessToken

  function chooseFiles(files: FileList) {
    const valid: Attachment[] = []
    const invalid: string[] = []
    for (const file of files) {
      if (!allowedTypes.has(file.type) || file.size === 0 || file.size > maxMediaBytes) invalid.push(file.name)
      else valid.push({ file })
    }
    setAttachments((previous) => {
      const selected = new Map(previous.map((entry) => [fileKey(entry.file), entry]))
      for (const entry of valid) if (!selected.has(fileKey(entry.file))) selected.set(fileKey(entry.file), entry)
      return [...selected.values()]
    })
    setUploadFailed(false)
    setFileError(invalid.length ? "Choose a JPEG, PNG, or WebP up to " + maxMediaMiB + " MiB for " + invalid.join(", ") + "." : null)
  }

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!content.trim() || submitting) return
    setSubmitting(true)
    setFileError(null)
    setUploadFailed(false)
    try {
      if (post) {
        const result = await update.run(post.id, { content: content.trim() })
        if (result.ok && getSession()?.accessToken === accessToken) navigate(routes.post(post.id), { replace: true })
        return
      }
      const mediaIds: number[] = []
      for (const attachment of attachments) {
        if (getSession()?.accessToken !== accessToken) return
        if (attachment.uploadedId) {
          mediaIds.push(attachment.uploadedId)
        } else {
          const result = await upload.run(attachment.file)
          if (!result.ok) {
            setUploadFailed(true)
            return
          }
          mediaIds.push(result.data.id)
          setAttachments((previous) => previous.map((entry) =>
            entry.file === attachment.file ? { ...entry, uploadedId: result.data.id } : entry))
        }
      }
      if (getSession()?.accessToken !== accessToken) return
      const result = await create.run({ content: content.trim(), mediaIds })
      if (result.ok && getSession()?.accessToken === accessToken) navigate(routes.post(result.data.id), { replace: true })
    } finally {
      setSubmitting(false)
    }
  }

  return <PostEditorView user={session.user} editing={Boolean(post)} back={post ? routes.post(post.id) : routes.home}
    content={content} files={attachments.map(({ file }) => file)} pending={submitting}
    error={fileError || (uploadFailed ? upload.error : null) || (post ? update.error : create.error)}
    onContent={setContent} onFiles={chooseFiles}
    onRemoveFile={(index) => {
      setAttachments((previous) => previous.filter((_, position) => index !== position))
      setUploadFailed(false)
    }}
    onSubmit={(event) => void submit(event)} />
}

function fileKey(file: File) {
  return JSON.stringify([file.name, file.size, file.lastModified])
}
