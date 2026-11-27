import { useEffect, useState } from 'react'
import { apiClient, ApiError } from '../api/ApiClient'
import {
  getCurrentUser,
  login,
  type LoginRequest,
  type LoginResponse,
} from '../api/AuthApi'
import LoginBox, { type AuthMode } from '../components/LoginBox'
import AuthStatusBox from '../components/AuthStatusBox'
import { LuCircleAlert } from 'react-icons/lu'

const MIN_LOADING_TIME_MS = 500

type LoginPageProps = {
  onLoginSuccess: (user: LoginResponse) => void
}

async function getAuthMode(): Promise<AuthMode> {
  const response = await apiClient.get<{ mode: AuthMode }>('/api/auth/config')
  return response.mode
}

async function getAuthModeWithRetries(): Promise<AuthMode> {
  let lastError: unknown

  for (let i = 0; i < 3; i++) {
    try {
      return await getAuthMode()
    } catch (error) {
      lastError = error
      if (i < 2) {
        await wait((i + 1) * 1500)
      }
    }
  }
  throw lastError
}

function wait(milliseconds: number): Promise<void> {
  return new Promise<void>((resolve) => {
    window.setTimeout(resolve, milliseconds)
  })
}

function LoginPage({ onLoginSuccess }: LoginPageProps) {
  const [mode, setMode] = useState<AuthMode | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState<boolean>(true)
  const [loginError, setLoginError] = useState<string | null>(null)
  const [isSubmitting, setIsSubmitting] = useState(false)

  async function handleLogin(credentials: LoginRequest) {
    const startedAt = Date.now()
    setLoginError(null)
    setIsSubmitting(true)
    try {
      await login(credentials)
      const currentUser = await getCurrentUser()
      onLoginSuccess(currentUser)
    } catch (error) {
      setLoginError(
        error instanceof ApiError && error.status === 401
          ? 'Invalid email or password.'
          : 'Unable to sign in right now. Please try again.'
      )
    } finally {
      const elapsed = Date.now() - startedAt
      await wait(Math.max(0, 500 - elapsed))
      setIsSubmitting(false)
    }
  }

  useEffect(() => {
    let cancelled = false
    const loadingStartedAt = Date.now()

    getAuthModeWithRetries()
      .then((mode) => {
        if (!cancelled) {
          setMode(mode)
        }
      })
      .catch((error) => {
        if (!cancelled) {
          setError(
            error instanceof Error
              ? error.message
              : 'Failed to load authentication mode. Please try again later.'
          )
        }
      })
      .finally(async () => {
        const elapsed = Date.now() - loadingStartedAt
        await wait(Math.max(0, MIN_LOADING_TIME_MS - elapsed))
        if (!cancelled) {
          setLoading(false)
        }
      })

    return () => {
      cancelled = true
    }
  }, [])

  return (
    <main className="flex flex-1 items-center justify-center p-4">
      {loading ? (
        <AuthStatusBox status="loading" />
      ) : error ? (
        <AuthStatusBox status="error" message={error} />
      ) : mode ? (
        <div className="flex flex-col items-center gap-3">
          <LoginBox
            mode={mode}
            onLogin={handleLogin}
            isSubmitting={isSubmitting}
          />
          {loginError && (
            <div className="alert alert-error w-full max-w-sm" role="alert">
              <LuCircleAlert className="h-5 w-5 shrink-0" />
              <span>{loginError}</span>
            </div>
          )}
        </div>
      ) : null}
    </main>
  )
}

export default LoginPage
