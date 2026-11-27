import { useEffect, useState } from 'react'
import Navbar from './components/Navbar'
import Footer from './components/Footer'
import LoginPage from './page/LoginPage'
import { Navigate, Routes, Route } from 'react-router-dom'
import DashboardPage from './page/DashboardPage'
import { getCurrentUser, logout, type LoginResponse } from './api/AuthApi'
import { ApiError } from './api/ApiClient'
import AuthStatusBox from './components/AuthStatusBox'
import ProfilePage from './page/ProfilePage'
import UserManagementPage from './page/UserManagementPage'
import AboutPage from './page/AboutPage'
import ChangePasswordRequiredPage from './page/ChangePasswordRequiredPage'
import { Toast } from './components/Toast'

function App() {
  const [user, setUser] = useState<LoginResponse | null>(null)
  const [checkingSession, setCheckingSession] = useState(true)
  const [sessionError, setSessionError] = useState<string | null>(null)
  const [logoutError, setLogoutError] = useState<string | null>(null)
  const [toast, setToast] = useState<{
    message: string
    type: 'success' | 'error'
  } | null>(null)

  useEffect(() => {
    if (!toast) return

    const timeout = window.setTimeout(() => {
      setToast(null)
    }, 4000)

    return () => window.clearTimeout(timeout)
  }, [toast])

  async function handleLogout() {
    setLogoutError(null)

    try {
      await logout()
      setUser(null)
      setToast({ message: 'Logged out', type: 'success' })
    } catch (error) {
      console.error('Failed to log out:', error)
      setLogoutError('Could not log out. Please try again.')
    }
  }

  useEffect(() => {
    let cancelled = false

    getCurrentUser()
      .then((currentUser) => {
        if (!cancelled) setUser(currentUser)
      })
      .catch((error: unknown) => {
        if (
          error instanceof ApiError &&
          (error.status === 401 || error.status === 403)
        ) {
          return
        }

        console.error('Failed to check the current session:', error)
        if (!cancelled) {
          setSessionError('Could not verify your session. Please try again.')
        }
      })
      .finally(() => {
        if (!cancelled) setCheckingSession(false)
      })

    return () => {
      cancelled = true
    }
  }, [])

  return (
    <div className="flex min-h-svh flex-col">
      <Navbar user={user} onLogout={handleLogout} logoutError={logoutError} />
      {checkingSession ? (
        <div className="flex flex-1 items-center justify-center p-4">
          <AuthStatusBox status="loading" />
        </div>
      ) : sessionError ? (
        <div className="flex flex-1 items-center justify-center p-4">
          <p role="alert" className="text-error">
            {sessionError}
          </p>
        </div>
      ) : (
        <Routes>
          <Route
            path="/"
            element={
              user ? (
                user.mustChangePassword ? (
                  <ChangePasswordRequiredPage
                    user={user}
                    onPasswordChanged={setUser}
                  />
                ) : (
                  <Navigate to="/dashboard" replace />
                )
              ) : (
                <LoginPage onLoginSuccess={setUser} />
              )
            }
          />
          <Route
            path="/dashboard"
            element={
              user && !user.mustChangePassword ? (
                <DashboardPage user={user} />
              ) : (
                <Navigate to="/" replace />
              )
            }
          />
          <Route
            path="/profile"
            element={
              user && !user.mustChangePassword ? (
                <ProfilePage
                  user={user}
                  onUserUpdate={setUser}
                  onToast={(message, type = 'success') =>
                    setToast({ message, type })
                  }
                />
              ) : (
                <Navigate to="/" replace />
              )
            }
          />
          <Route
            path="/admin/users"
            element={
              user?.role === 'ADMIN' && !user.mustChangePassword ? (
                <UserManagementPage
                  onToast={(message, type = 'success') =>
                    setToast({ message, type })
                  }
                />
              ) : (
                <Navigate to="/" replace />
              )
            }
          />
          <Route path="/about" element={<AboutPage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      )}

      <Footer />
      {toast && (
        <div className="toast toast-end toast-top z-50 mt-16">
          <Toast message={toast.message} type={toast.type} />
        </div>
      )}
    </div>
  )
}

export default App
