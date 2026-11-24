import { LuCircleAlert, LuKeyRound, LuTrash2, LuUser } from 'react-icons/lu'

export type ProfileChange = 'name' | 'password' | 'delete'

type ProfileDialogProps = {
  change: ProfileChange
  firstName: string
  lastName: string
  email: string
  warning?: string | null
  currentPassword: string
  newPassword: string
  confirmPassword: string
  deleteConfirmed: boolean
  onFirstNameChange: (value: string) => void
  onLastNameChange: (value: string) => void
  onEmailChange: (value: string) => void
  onCurrentPasswordChange: (value: string) => void
  onNewPasswordChange: (value: string) => void
  onConfirmPasswordChange: (value: string) => void
  onDeleteConfirmedChange: (value: boolean) => void
  onSave: () => void
  onClose: () => void
}

function ProfileDialog({
    change,
    firstName,
    lastName,
    email,
    warning,
    currentPassword,
    newPassword,
    confirmPassword,
    deleteConfirmed,
    onFirstNameChange,
    onLastNameChange,
    onEmailChange,
    onCurrentPasswordChange,
    onNewPasswordChange,
    onConfirmPasswordChange,
    onDeleteConfirmedChange,
    onSave,
    onClose,
}: ProfileDialogProps) {
    if (change === 'password') {
      return (
        <div className="modal modal-open" role="dialog" aria-modal="true">
          <div className="modal-box">
            <h2 className="flex items-center gap-2 text-lg font-bold">
              <LuKeyRound className="h-6 w-6 text-accent" />
              Change password
            </h2>

            <label className="form-control mt-4 w-full">
              <span className="label-text mb-2">Current password</span>
              <input
                type="password"
                autoComplete="current-password"
                value={currentPassword}
                onChange={(event) => onCurrentPasswordChange(event.target.value)}
                className="input input-bordered w-full"
              />
            </label>
            <label className="form-control mt-4 w-full">
              <span className="label-text mb-2">New password</span>
              <input
                type="password"
                autoComplete="new-password"
                value={newPassword}
                onChange={(event) => onNewPasswordChange(event.target.value)}
                className="input input-bordered w-full"
              />
            </label>
            <label className="form-control mt-4 w-full">
              <span className="label-text mb-2">Confirm new password</span>
              <input
                type="password"
                autoComplete="new-password"
                value={confirmPassword}
                onChange={(event) => onConfirmPasswordChange(event.target.value)}
                className="input input-bordered w-full"
              />
            </label>
            {warning && (
              <div className="alert alert-warning mt-4 w-full" role="status">
                <LuCircleAlert className="h-5 w-5 shrink-0" />
                <span>{warning}</span>
              </div>
            )}
            <div className="modal-action">
              <button type="button" className="btn" onClick={onClose}>
                Cancel
              </button>
              <button type="button" className="btn btn-accent text-white" onClick={onSave}>
                Change password
              </button>
            </div>
          </div>
        </div>
      )
    }

    if (change === 'delete') {
      return (
        <div className="modal modal-open" role="dialog" aria-modal="true">
          <div className="modal-box">
            <h2 className="flex items-center gap-2 text-lg font-bold text-error">
              <LuTrash2 className="h-6 w-6" />
              Delete account
            </h2>

            <p className="mt-4 text-sm text-base-content/70">
              This permanently removes your account and cannot be undone.
            </p>

            <label className="form-control mt-4 w-full">
              <span className="label-text mb-2">Current password</span>
              <input
                type="password"
                autoComplete="current-password"
                value={currentPassword}
                onChange={(event) => onCurrentPasswordChange(event.target.value)}
                className="input input-bordered w-full"
              />
            </label>

            <label className="label mt-4 cursor-pointer justify-start gap-3">
              <input
                type="checkbox"
                checked={deleteConfirmed}
                onChange={(event) => onDeleteConfirmedChange(event.target.checked)}
                className="checkbox checkbox-error"
              />
              <span className="label-text">I am sure I want to delete my account</span>
            </label>

            {warning && (
              <div className="alert alert-warning mt-4 w-full" role="status">
                <LuCircleAlert className="h-5 w-5 shrink-0" />
                <span>{warning}</span>
              </div>
            )}
            <div className="modal-action">
              <button type="button" className="btn" onClick={onClose}>
                Cancel
              </button>
              <button
                type="button"
                className="btn btn-error text-white"
                disabled={!currentPassword || !deleteConfirmed}
                onClick={onSave}
              >
                Delete account
              </button>
            </div>
          </div>
        </div>
      )
    }

    if (change !== 'name') return null

   return (
    <div className="modal modal-open" role="dialog" aria-modal="true">
      <div className="modal-box">
        <h2 className="flex items-center gap-2 text-lg font-bold">
          <LuUser className="h-6 w-6 text-accent" />
          Edit profile
        </h2>

        <label className="form-control mt-4 w-full">
          <span className="label-text mb-2">First name</span>
          <input
            type="text"
            value={firstName}
            onChange={(event) => onFirstNameChange(event.target.value)}
            className="input input-bordered w-full"
          />
        </label>
        <label className="form-control mt-4 w-full">
          <span className="label-text mb-2">Last name</span>
          <input
            type="text"
            value={lastName}
            onChange={(event) => onLastNameChange(event.target.value)}
            className="input input-bordered w-full"
          />
        </label>
        <label className="form-control mt-4 w-full">
          <span className="label-text mb-2">Email</span>
          <input
            type="email"
            value={email}
            onChange={(event) => onEmailChange(event.target.value)}
            className="input input-bordered w-full"
          />
        </label>
        {warning && (
          <div className="alert alert-warning mt-4 w-full" role="status">
            <LuCircleAlert className="h-5 w-5 shrink-0" />
            <span>{warning}</span>
          </div>
        )}
        <div className="modal-action">
          <button type="button" className="btn" onClick={onClose}>
            Cancel
          </button>
          <button type="button" className="btn btn-accent text-white" onClick={onSave}>
            Save
          </button>
        </div>
      </div>
    </div>
   ) 
}
export default ProfileDialog