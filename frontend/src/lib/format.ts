const dateFormatter = new Intl.DateTimeFormat(undefined, { month: "short", day: "numeric" })
const fullDateFormatter = new Intl.DateTimeFormat(undefined, { month: "long", day: "numeric", year: "numeric" })
const relative = new Intl.RelativeTimeFormat(undefined, { numeric: "auto", style: "short" })

export function postTime(timestamp: string) {
  const date = new Date(timestamp)
  if (Number.isNaN(date.valueOf())) return ""
  const minutes = Math.round((date.valueOf() - Date.now()) / 60_000)
  if (Math.abs(minutes) < 1) return "just now"
  if (Math.abs(minutes) < 60) return relative.format(minutes, "minute")
  const hours = Math.round(minutes / 60)
  if (Math.abs(hours) < 24) return relative.format(hours, "hour")
  return dateFormatter.format(date)
}

export function fullDate(timestamp: string) {
  const date = new Date(timestamp)
  return Number.isNaN(date.valueOf()) ? "" : fullDateFormatter.format(date)
}
