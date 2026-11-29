import { useState, type FormEvent } from "react"
import { Link, useNavigate } from "react-router-dom"
import { routes } from "@/app/paths"
import { useSession } from "@/app/session-context"
import { Notice, PageHeading } from "@/components/Feedback"
import { Button } from "@/components/ui/button"
import { Card } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Textarea } from "@/components/ui/textarea"
import { useUpdateProfile } from "@/hooks/useUsers"
import { getSession } from "@/lib/session"

export function EditProfileContainer() {
  const { session, updateUser } = useSession()
  const [displayName, setDisplayName] = useState(session?.user.displayName ?? "")
  const [bio, setBio] = useState(session?.user.bio ?? "")
  const update = useUpdateProfile()
  const navigate = useNavigate()
  if (!session) return null
  const accessToken = session.accessToken

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!displayName.trim()) return
    const result = await update.run({ displayName: displayName.trim(), bio: bio.trim() ? bio : null })
    if (result.ok && getSession()?.accessToken === accessToken) {
      updateUser(result.data)
      navigate(routes.user(result.data.id), { replace: true })
    }
  }

  return <EditProfileView userId={session.user.id} displayName={displayName} bio={bio} onName={setDisplayName}
    onBio={setBio} error={update.error} pending={update.pending} onSubmit={(event) => void submit(event)} />
}

function EditProfileView({ userId, displayName, bio, onName, onBio, pending, error, onSubmit }: {
  userId: number
  displayName: string
  bio: string
  onName: (value: string) => void
  onBio: (value: string) => void
  pending: boolean
  error: string | null
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}) {
  return <>
    <PageHeading title="Edit profile" />
    <Card className="rounded-[20px] p-5 shadow-none sm:p-6">
      <form onSubmit={onSubmit} className="grid gap-4">
        <label className="grid gap-2 text-sm font-medium">Display name
          <Input required maxLength={80} value={displayName} onChange={(event) => onName(event.target.value)} />
        </label>
        <label className="grid gap-2 text-sm font-medium">Bio
          <Textarea maxLength={160} value={bio} onChange={(event) => onBio(event.target.value)} />
          <span className="text-right text-xs text-muted-foreground">{bio.length}/160</span>
        </label>
        <Notice message={error} />
        <div className="flex justify-end gap-2">
          <Button asChild variant="outline"><Link to={routes.user(userId)}>Cancel</Link></Button>
          <Button type="submit" disabled={pending || !displayName.trim()}>{pending ? "Saving…" : "Save changes"}</Button>
        </div>
      </form>
    </Card>
  </>
}
