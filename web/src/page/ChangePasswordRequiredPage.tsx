import { useState } from 'react'
import { changePassword } from '../api/AuthApi'
import { ApiError } from '../api/ApiClient'
import { LuKeyRound, LuCircleAlert } from 'react-icons/lu'
import type { LoginResponse } from '../api/AuthApi'

type ChangePasswordRequiredPageProps = {
  user: LoginResponse
  onPasswordChanged: (updatedUser: LoginResponse | null) => void
}

function ChangePasswordRequiredPage({
  onPasswordChanged,
}: ChangePasswordRequiredPageProps) {
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  const handleChangePassword = async () => {
    setError(null)

    if (!currentPassword) {
      setError('Enter your current password.')
      return
    }
    if (newPassword.length < 6) {
      setError('New password must be at least 6 characters.')
      return
    }
    if (newPassword !== confirmPassword) {
      setError('New passwords do not match.')
      return
    }

    setLoading(true)
    try {
      await changePassword(currentPassword, newPassword)
      // Session är bruten efter passwordchange, tvinga logout
      onPasswordChanged(null)
    } catch (err) {
      if (err instanceof ApiError && err.status === 400) {
        setError(
          'Current password is incorrect or the new password is invalid.'
        )
      } else {
        setError('Could not change your password. Please try again.')
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="flex flex-1 items-center justify-center p-4">
      <section className="card border-base-300 bg-base-100 w-full max-w-md border shadow-xl">
        <div className="card-body gap-4">
          <div className="flex items-center gap-3">
            <LuKeyRound className="text-warning h-6 w-6" />
            <div>
              <h1 className="card-title text-lg">Change Your Password</h1>
              <p className="text-base-content/70 text-sm">
                This is your first login. Please change your password before
                continuing. You will need to log in again after changing it.
              </p>
            </div>
          </div>

          <div className="divider my-2" />

          <label className="form-control w-full">
            <span className="label-text mb-2">Current Password</span>
            <input
              type="password"
              autoComplete="current-password"
              value={currentPassword}
              onChange={(e) => setCurrentPassword(e.target.value)}
              className="input input-bordered w-full"
              disabled={loading}
            />
          </label>

          <label className="form-control w-full">
            <span className="label-text mb-2">New Password</span>
            <input
              type="password"
              autoComplete="new-password"
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              className="input input-bordered w-full"
              disabled={loading}
            />
          </label>

          <label className="form-control w-full">
            <span className="label-text mb-2">Confirm New Password</span>
            <input
              type="password"
              autoComplete="new-password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              className="input input-bordered w-full"
              disabled={loading}
            />
          </label>

          {error && (
            <div className="alert alert-warning" role="alert">
              <LuCircleAlert className="h-5 w-5 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          <div className="modal-action">
            <button
              type="button"
              className="btn btn-accent w-full text-white"
              onClick={handleChangePassword}
              disabled={loading}
            >
              {loading && (
                <span className="loading loading-spinner loading-sm" />
              )}
              Change Password
            </button>
          </div>
        </div>
      </section>
    </main>
  )
}

export default ChangePasswordRequiredPage
