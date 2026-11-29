import { useEffect, useState } from "react"
import { ImageOff } from "lucide-react"
import { Link } from "react-router-dom"
import { routes } from "@/app/paths"
import { Skeleton } from "@/components/ui/skeleton"
import { useMediaContent } from "@/hooks/useMedia"
import type { Media } from "@/types/api"

export function PostText({ content }: { content: string }) {
  const tags = Array.from(content.matchAll(/(?<![\p{L}\p{M}\p{N}_#])#([\p{L}\p{N}_][\p{L}\p{M}\p{N}_]*)/gu))
  let offset = 0
  return (
    <p className="whitespace-pre-wrap [overflow-wrap:anywhere] text-[15px] leading-[1.65] text-foreground">
      {tags.map((match) => {
        const preceding = content.slice(offset, match.index)
        offset = match.index + match[0].length
        return (
          <span key={match.index}>
            {preceding}<Link className="font-medium text-primary hover:underline" to={routes.hashtag(match[1].toLowerCase())}>{match[0]}</Link>
          </span>
        )
      })}
      {content.slice(offset)}
    </p>
  )
}

export function PostMedia({ media }: { media: Media[] }) {
  if (!media.length) return null
  return (
    <div className={"mt-3 grid gap-2 " + (media.length > 1 ? "grid-cols-2" : "")}>
      {media.map((item) => <MediaImageContainer key={item.id} media={item} />)}
    </div>
  )
}

function MediaImageContainer({ media }: { media: Media }) {
  const { data, error } = useMediaContent(media.id)
  const [preview, setPreview] = useState<{ data: Blob; url: string } | null>(null)

  useEffect(() => {
    if (!data) return
    const url = URL.createObjectURL(data)
    setPreview({ data, url })
    return () => URL.revokeObjectURL(url)
  }, [data])

  if (preview && preview.data === data) {
    return <img alt="Image attached to post" loading="lazy" decoding="async"
      src={preview.url} className="max-h-[410px] w-full rounded-xl border bg-[#f6f3fb] object-contain" />
  }
  if (error) {
    return <div className="flex min-h-24 items-center justify-center gap-2 rounded-xl bg-muted text-sm text-muted-foreground"><ImageOff size={16} /> Image unavailable</div>
  }
  return <Skeleton aria-label="Loading attachment" className="h-32 w-full rounded-xl" />
}
