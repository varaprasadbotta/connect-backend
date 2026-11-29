import { useState, type FormEvent } from "react"
import { Navigate, useLocation, useNavigate } from "react-router-dom"
import { routes } from "@/app/paths"
import { useSession } from "@/app/session-context"
import { AuthView } from "@/features/auth/AuthView"
import { useLogin, useRegister } from "@/hooks/useAuth"
import type { RegisterRequest } from "@/types/api"

export function AuthContainer({ registration = false }: { registration?: boolean }) {
  const { session, signIn } = useSession()
  const location = useLocation()
  const navigate = useNavigate()
  const state = location.state as { from?: string; email?: string; registered?: boolean } | null
  const from = typeof state?.from === "string" && /^\/(?![\\/])/.test(state.from) ? state.from : undefined
  const [fields, setFields] = useState<RegisterRequest>({
    username: "", displayName: "", email: state?.email ?? "", password: "",
  })
  const login = useLogin()
  const register = useRegister()

  if (session) return <Navigate replace to={from ?? routes.home} />

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (registration) {
      const result = await register.run(fields)
      if (result.ok) navigate(routes.signIn, { replace: true, state: { from, registered: true, email: fields.email } })
    } else {
      const result = await login.run({ email: fields.email, password: fields.password })
      if (result.ok) {
        signIn(result.data)
        navigate(from ?? routes.home, { replace: true })
      }
    }
  }

  return (
    <AuthView registration={registration} fields={fields} pending={(registration ? register : login).pending}
      error={(registration ? register : login).error} registered={state?.registered === true} returnTo={from}
      onChange={(field, value) => setFields((previous) => ({ ...previous, [field]: value }))}
      onSubmit={(event) => void submit(event)} />
  )
}
