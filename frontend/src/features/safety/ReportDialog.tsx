import { useState, type FormEvent } from "react"
import { Notice } from "@/components/Feedback"
import { Button } from "@/components/ui/button"
import { Dialog, DialogContent, DialogDescription, DialogFooter, DialogHeader, DialogTitle } from "@/components/ui/dialog"
import { Textarea } from "@/components/ui/textarea"
import { useReport } from "@/hooks/useSafety"
import type { CreateReportRequest } from "@/types/api"

type ReportDialogProps = {
  targetId: number
  targetType: CreateReportRequest["targetType"]
  close: () => void
  onReported: () => void
}

export function ReportDialog({ targetId, targetType, close, onReported }: ReportDialogProps) {
  const [reason, setReason] = useState("")
  const report = useReport()
  const target = targetType === "POST" ? "post" : "account"

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const result = await report.run({ targetId, targetType, reason: reason.trim() })
    if (result.ok) {
      onReported()
      close()
    }
  }

  return <ReportView target={target} reason={reason} onChange={setReason} pending={report.pending}
    error={report.error} onSubmit={(event) => void submit(event)} close={close} />
}

function ReportView({ target, reason, onChange, pending, error, onSubmit, close }: {
  target: string
  reason: string
  onChange: (value: string) => void
  pending: boolean
  error: string | null
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
  close: () => void
}) {
  return (
    <Dialog open onOpenChange={(open) => { if (!open && !pending) close() }}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Report {target}</DialogTitle>
          <DialogDescription>Describe why you’re reporting this {target}.</DialogDescription>
        </DialogHeader>
        <form className="grid gap-3" onSubmit={onSubmit}>
          <Textarea aria-label="Reason" required maxLength={500} value={reason}
            placeholder="Reason for reporting" disabled={pending} onChange={(event) => onChange(event.target.value)} />
          <Notice message={error} />
          <DialogFooter>
            <Button variant="outline" type="button" onClick={close} disabled={pending}>Cancel</Button>
            <Button type="submit" disabled={pending || !reason.trim()}>{pending ? "Submitting…" : "Submit report"}</Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
