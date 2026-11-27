import { useState } from 'react'
import { LuTrash2 } from 'react-icons/lu'

type DeleteUserDialogProps = {
  open: boolean
  userName: string
  isLoading: boolean
  onConfirm: () => void
  onClose: () => void
}

function DeleteUserDialog({
  open,
  userName,
  isLoading,
  onConfirm,
  onClose,
}: DeleteUserDialogProps) {
  const [confirmed, setConfirmed] = useState(false)

  if (!open) return null

  const handleClose = () => {
    setConfirmed(false)
    onClose()
  }

  return (
    <div className="modal modal-open" role="dialog" aria-modal="true">
      <div className="modal-box max-w-sm">
        <h2 className="text-error flex items-center gap-2 text-lg font-bold">
          <LuTrash2 className="h-6 w-6" />
          Delete user?
        </h2>

        <p className="text-base-content/70 mt-4 text-sm">
          Are you sure you want to delete{' '}
          <span className="font-semibold">{userName}</span>? This cannot be
          undone.
        </p>

        <label className="mt-6 flex items-center gap-3">
          <input
            type="checkbox"
            checked={confirmed}
            onChange={(e) => setConfirmed(e.target.checked)}
            className="checkbox checkbox-sm"
            aria-label={`Confirm deletion of ${userName}`}
          />
          <span className="text-base-content/70 text-sm">
            I understand, delete {userName}
          </span>
        </label>

        <div className="modal-action mt-6">
          <button
            type="button"
            className="btn"
            onClick={handleClose}
            disabled={isLoading}
          >
            Cancel
          </button>
          <button
            type="button"
            className="btn btn-error text-white"
            onClick={onConfirm}
            disabled={!confirmed || isLoading}
          >
            {isLoading && (
              <span className="loading loading-spinner loading-sm" />
            )}
            Delete
          </button>
        </div>
      </div>
    </div>
  )
}

export default DeleteUserDialog
