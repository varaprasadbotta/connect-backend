import { ArrowRight, LockKeyhole } from "lucide-react"
import type { FormEvent, ReactNode } from "react"
import { Link } from "react-router-dom"
import { routes } from "@/app/paths"
import { Notice } from "@/components/Feedback"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Brand } from "@/features/layout/LayoutView"
import type { RegisterRequest } from "@/types/api"

export function AuthView({ registration, fields, onChange, onSubmit, error, pending, registered, returnTo }: {
  registration: boolean
  fields: RegisterRequest
  onChange: (field: keyof RegisterRequest, value: string) => void
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
  error: string | null
  pending: boolean
  registered: boolean
  returnTo?: string
}) {
  return (
    <main className="auth-page">
      <div className="auth-brand"><Brand /></div>
      <section className="relative z-10 w-full max-w-[430px] rounded-[26px] border bg-card p-6 shadow-[0_18px_55px_#2b1f5b17] sm:p-8">
        <div className="mb-5 grid size-12 place-items-center rounded-2xl bg-[#f0ebff] text-primary"><LockKeyhole size={22} /></div>
        <h1 className="text-3xl font-bold tracking-tight">{registration ? "Create your account" : "Sign in to Connect"}</h1>
        {registered && <p role="status" className="mt-3 rounded-lg bg-emerald-50 p-2.5 text-sm text-emerald-800">Your account is ready. Sign in to continue.</p>}
        <form className="mt-5 grid gap-4" onSubmit={onSubmit}>
          {registration && (
            <>
              <Field name="displayName" label="Display name">
                <Input id="displayName" required maxLength={80} autoComplete="name" value={fields.displayName}
                  onChange={(event) => onChange("displayName", event.target.value)} />
              </Field>
              <Field name="username" label="Username">
                <Input id="username" required minLength={3} maxLength={30} pattern="[A-Za-z0-9_]{3,30}"
                  title="Use 3–30 letters, numbers, or underscores" autoComplete="username" value={fields.username}
                  onChange={(event) => onChange("username", event.target.value)} />
              </Field>
            </>
          )}
          <Field name="email" label="Email address">
            <Input id="email" type="email" required maxLength={254} autoComplete={registration ? "email" : "username"}
              value={fields.email} onChange={(event) => onChange("email", event.target.value)} />
          </Field>
          <Field name="password" label="Password">
            <Input id="password" type="password" required minLength={registration ? 8 : undefined} maxLength={64}
              aria-describedby={registration ? "password-hint" : undefined}
              autoComplete={registration ? "new-password" : "current-password"} value={fields.password}
              onChange={(event) => onChange("password", event.target.value)} />
            {registration && <span id="password-hint" className="text-xs text-muted-foreground">Use 8–64 characters.</span>}
          </Field>
          <Notice message={error} />
          <Button type="submit" className="h-11" disabled={pending}>
            {pending ? "Please wait…" : registration ? "Create account" : "Sign in"} <ArrowRight />
          </Button>
        </form>
        <p className="mt-5 text-center text-sm text-muted-foreground">
          {registration ? "Already have an account? " : "New to Connect? "}
          <Link className="font-semibold text-primary hover:underline" to={registration ? routes.signIn : routes.register} state={{ from: returnTo }}>
            {registration ? "Sign in" : "Create an account"}
          </Link>
        </p>
        <Link className="mt-3 block text-center text-sm text-muted-foreground hover:text-primary" to={routes.home}>Back to home</Link>
      </section>
    </main>
  )
}

function Field({ name, label, children }: { name: string; label: string; children: ReactNode }) {
  return (
    <div className="grid gap-1.5 text-sm font-medium">
      <label htmlFor={name}>{label}</label>
      {children}
    </div>
  )
}
