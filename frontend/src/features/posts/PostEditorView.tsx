import { ArrowLeft, ImagePlus, X } from "lucide-react"
import type { ChangeEvent, FormEvent } from "react"
import { Link } from "react-router-dom"
import { Notice, PageHeading } from "@/components/Feedback"
import { UserAvatar } from "@/components/Identity"
import { Button } from "@/components/ui/button"
import { Card } from "@/components/ui/card"
import { Textarea } from "@/components/ui/textarea"
import { maxMediaMiB } from "@/lib/media"
import type { UserProfile } from "@/types/api"

export function PostEditorView({ user, editing, back, content, files, pending, error, onContent, onFiles, onRemoveFile, onSubmit }: {
  user: UserProfile
  editing: boolean
  back: string
  content: string
  files: File[]
  pending: boolean
  error: string | null
  onContent: (text: string) => void
  onFiles: (files: FileList) => void
  onRemoveFile: (index: number) => void
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}) {
  function selectFiles(event: ChangeEvent<HTMLInputElement>) {
    if (event.target.files?.length) onFiles(event.target.files)
    event.target.value = ""
  }

  return (
    <>
      <PageHeading title={editing ? "Edit post" : "New post"}
        action={<Button variant="ghost" asChild><Link to={back}><ArrowLeft /> Back</Link></Button>} />
      <Card className="rounded-[20px] p-5 shadow-none sm:p-6">
        <form className="grid gap-4" onSubmit={onSubmit}>
          <div className="flex items-center gap-3">
            <UserAvatar user={user} />
            <div><p className="text-sm font-semibold">{user.displayName}</p><p className="text-xs text-muted-foreground">@{user.username}</p></div>
          </div>
          <label className="grid gap-2 text-sm font-medium">
            Your post
            <Textarea className="min-h-36 resize-y rounded-xl p-3.5" required maxLength={280}
              value={content} onChange={(event) => onContent(event.target.value)} disabled={pending}
              placeholder="What’s on your mind?" />
          </label>
          {!editing && (
            <div className="grid gap-2.5">
              <div className="flex flex-wrap items-center gap-x-3 gap-y-1">
                <label className={"relative inline-flex w-fit items-center gap-2 rounded-lg border px-3 py-2 text-sm font-semibold text-primary focus-within:ring-2 focus-within:ring-ring " +
                  (pending ? "cursor-not-allowed opacity-60" : "cursor-pointer hover:bg-[#f4edff]")}>
                  <ImagePlus size={17} /> Add images
                  <input type="file" aria-label="Add images" multiple accept="image/jpeg,image/png,image/webp"
                    className="sr-only" onChange={selectFiles} disabled={pending} />
                </label>
                <span className="text-xs text-muted-foreground">JPEG, PNG, or WebP. Up to {maxMediaMiB} MiB each.</span>
              </div>
              {files.map((file, index) => (
                <div key={file.name + ":" + file.lastModified + ":" + file.size} className="flex items-center justify-between gap-2 rounded-lg bg-muted py-1 pl-3 pr-1">
                  <span className="truncate text-sm" title={file.name}>{file.name}</span>
                  <Button size="icon" variant="ghost" className="size-8" type="button" disabled={pending}
                    aria-label={"Remove " + file.name} onClick={() => onRemoveFile(index)}><X /></Button>
                </div>
              ))}
            </div>
          )}
          <Notice message={error} />
          <div className="flex items-center justify-between gap-3 border-t pt-4">
            <span className="text-xs tabular-nums text-muted-foreground">{content.length}/280</span>
            <Button type="submit" disabled={pending || !content.trim()}>{pending ? "Saving…" : editing ? "Save changes" : "Publish post"}</Button>
          </div>
        </form>
      </Card>
    </>
  )
}
