import { useState, type SubmitEvent } from 'react'
import { LuCopy, LuUserPlus, LuCircleAlert } from 'react-icons/lu'
import {
  createUser,
  type CreateUserResponse,
  type AdminUserRole,
  type AdminUser,
} from '../../api/AdminApi'
import { ApiError } from '../../api/ApiClient'

type CreateUserDialogProps = {
  open: boolean
  onClose: () => void
  onCreated: (user: AdminUser) => void
}

function CreateUserDialog({ open, onClose, onCreated }: CreateUserDialogProps) {
  const [email, setEmail] = useState('')
  const [firstName, setFirstName] = useState('')
  const [lastName, setLastName] = useState('')
  const [role, setRole] = useState<AdminUserRole>('USER')
  const [error, setError] = useState<string | null>(null)
  const [saving, setSaving] = useState(false)
  const [created, setCreated] = useState<CreateUserResponse | null>(null)
  const [copied, setCopied] = useState(false)

  if (!open) return null

  function resetAndClose() {
    setEmail('')
    setFirstName('')
    setLastName('')
    setRole('USER')
    setError(null)
    setSaving(false)
    setCreated(null)
    setCopied(false)
    onClose()
  }

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)

    const trimmedEmail = email.trim()
    if (!trimmedEmail) {
      setError('Email is required.')
      return
    }

    setSaving(true)
    try {
      const response = await createUser({
        email: trimmedEmail,
        firstName: firstName.trim(),
        lastName: lastName.trim(),
        role,
      })
      onCreated(response.user)
      setCreated(response)
    } catch (submitError) {
      if (submitError instanceof ApiError && submitError.status === 409) {
        setError('A user with this email already exists.')
      } else if (
        submitError instanceof ApiError &&
        submitError.status === 400
      ) {
        setError('Check that all fields contain valid values.')
      } else {
        setError('Could not create the user. Please try again.')
      }
    } finally {
      setSaving(false)
    }
  }

  async function copyPassword() {
    if (!created) return

    await navigator.clipboard.writeText(created.temporaryPassword)
    setCopied(true)
  }

  return (
    <div className="modal modal-open" role="dialog" aria-modal="true">
      <div className="modal-box">
        {created ? (
          <>
            <h2 className="flex items-center gap-2 text-lg font-bold">
              <LuUserPlus className="text-accent h-6 w-6" />
              User created
            </h2>
            <p className="text-base-content/70 mt-3 text-sm">
              Copy this temporary password and send it to {created.user.email}.
              It is only returned once.
            </p>
            <label className="form-control mt-4 w-full">
              <span className="label-text mb-2">Temporary password</span>
              <div className="join w-full">
                <input
                  type="text"
                  readOnly
                  value={created.temporaryPassword}
                  className="input input-bordered join-item w-full font-mono"
                />
                <button
                  type="button"
                  className="btn btn-accent join-item text-white"
                  onClick={() => void copyPassword()}
                >
                  <LuCopy className="h-5 w-5" />
                  {copied ? 'Copied' : 'Copy'}
                </button>
              </div>
            </label>
            <div className="modal-action">
              <button type="button" className="btn" onClick={resetAndClose}>
                Close
              </button>
            </div>
          </>
        ) : (
          <>
            <h2 className="flex items-center gap-2 text-lg font-bold">
              <LuUserPlus className="text-accent h-6 w-6" />
              Add user
            </h2>
            <form className="mt-4 flex flex-col gap-4" onSubmit={handleSubmit}>
              <label className="form-control w-full">
                <span className="label-text mb-2">Email</span>
                <input
                  type="email"
                  autoComplete="email"
                  value={email}
                  onChange={(event) => setEmail(event.target.value)}
                  className="input input-bordered w-full"
                  required
                />
              </label>
              <label className="form-control w-full">
                <span className="label-text mb-2">First name</span>
                <input
                  type="text"
                  autoComplete="given-name"
                  value={firstName}
                  onChange={(event) => setFirstName(event.target.value)}
                  className="input input-bordered w-full"
                />
              </label>
              <label className="form-control w-full">
                <span className="label-text mb-2">Last name</span>
                <input
                  type="text"
                  autoComplete="family-name"
                  value={lastName}
                  onChange={(event) => setLastName(event.target.value)}
                  className="input input-bordered w-full"
                />
              </label>
              <label className="form-control w-full">
                <span className="label-text mb-2">Role</span>
                <select
                  value={role}
                  onChange={(event) =>
                    setRole(event.target.value as AdminUserRole)
                  }
                  className="select select-bordered w-full"
                >
                  <option value="USER">USER</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </label>

              {error && (
                <div className="alert alert-warning" role="status">
                  <LuCircleAlert className="h-5 w-5 shrink-0" />
                  <span>{error}</span>
                </div>
              )}

              <div className="modal-action">
                <button type="button" className="btn" onClick={resetAndClose}>
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn btn-accent text-white"
                  disabled={saving}
                >
                  {saving && (
                    <span className="loading loading-spinner loading-sm" />
                  )}
                  Create user
                </button>
              </div>
            </form>
          </>
        )}
      </div>
    </div>
  )
}

export default CreateUserDialog
