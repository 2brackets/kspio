import { LuLogIn, LuHandMetal, LuSend, LuKeyRound } from 'react-icons/lu'
import { type SubmitEvent } from 'react'
import type { LoginRequest } from '../api/AuthApi'

export type AuthMode = 'local' | 'keycloak' | 'open'

type LoginBoxProps = {
  mode: AuthMode
  onLogin: (credentials: LoginRequest) => void
  isSubmitting: boolean
}

type LoginFormProps = {
  submitLabel: string
  onLogin: (credentials: LoginRequest) => void
  isSubmitting: boolean
}

function LoginForm({ submitLabel, onLogin, isSubmitting }: LoginFormProps) {
  function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()

    const formData = new FormData(event.currentTarget)
    const email = formData.get('email')
    const password = formData.get('password')

    if (typeof email !== 'string' || typeof password !== 'string') return

    onLogin({ email, password })
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-4">
      <label className="form-control w-full">
        <span className="label-text mb-2">Email</span>
        <input
          type="email"
          name="email"
          autoComplete="email"
          placeholder="name@example.com"
          className="input input-bordered w-full"
          required
        />
      </label>
      <label className="form-control w-full">
        <span className="label-text mb-2">Password</span>
        <input
          type="password"
          name="password"
          autoComplete="current-password"
          placeholder="Password"
          className="input input-bordered w-full"
          required
        />
      </label>
      <button
        type="submit"
        disabled={isSubmitting}
        className="btn btn-accent disabled:bg-accent w-full text-white disabled:text-white"
      >
        {isSubmitting ? (
          <span
            className="loading loading-spinner loading-sm"
            aria-hidden="true"
          />
        ) : (
          <LuLogIn className="h-5 w-5" />
        )}
        {isSubmitting ? 'Signing in…' : submitLabel}
      </button>
    </form>
  )
}

function LoginBox({ mode, onLogin, isSubmitting }: LoginBoxProps) {
  const isOpenMode = mode === 'open'
  const isKeycloakMode = mode === 'keycloak'

  return (
    <section
      className="card border-base-300 bg-base-100 w-full max-w-sm border shadow-xl"
      data-auth-mode={mode}
    >
      <div className="card-body">
        <h2 className="card-title">
          <LuHandMetal className="text-accent h-6 w-6" />
          Welcome
        </h2>
        {isOpenMode ? (
          <div className="flex flex-col gap-3">
            <button type="button" className="btn btn-accent w-full text-white">
              <LuSend className="h-5 w-5" />
              Send a secret
            </button>
            <details className="collapse-arrow rounded-box bg-base-100 collapse duration-300 ease-in-out">
              <summary className="collapse-title min-h-0 px-4 py-3 font-medium">
                Sign in as admin
              </summary>
              <div className="collapse-content">
                <LoginForm
                  submitLabel="Sign in as admin"
                  onLogin={onLogin}
                  isSubmitting={isSubmitting}
                />
              </div>
            </details>
          </div>
        ) : isKeycloakMode ? (
          <button type="button" className="btn btn-accent w-full text-white">
            <LuKeyRound className="h-5 w-5" />
            Sign in with Keycloak
          </button>
        ) : (
          <LoginForm
            submitLabel="Sign in"
            onLogin={onLogin}
            isSubmitting={isSubmitting}
          />
        )}
      </div>
    </section>
  )
}

export default LoginBox
