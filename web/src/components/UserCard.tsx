import { useState } from 'react'
import { deleteUser, updateRole, type AdminUser } from '../api/AdminApi'
import { ApiError } from '../api/ApiClient'
import UserAvatar from './UserAvatar'
import DeleteUserDialog from './dialogs/DeleteUserDialog'
import { LuTrash2 } from 'react-icons/lu'

type UserCardProps = {
  user: AdminUser
  onRoleChanged?: (updatedUser: AdminUser) => void
  onUserDeleted?: (userId: string) => void
  onToast?: (message: string, type?: 'success' | 'error') => void
}

function UserCard({
  user,
  onRoleChanged,
  onUserDeleted,
  onToast,
}: UserCardProps) {
  const [isLoading, setIsLoading] = useState(false)
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false)

  const fullName =
    [user.firstName, user.lastName].filter(Boolean).join(' ') || 'Unnamed user'

  const formatDate = (value: string | null) =>
    value
      ? new Intl.DateTimeFormat(undefined, {
          dateStyle: 'medium',
          timeStyle: 'short',
        }).format(new Date(value))
      : 'Never'

  const handleRoleChange = async (e: React.ChangeEvent<HTMLSelectElement>) => {
    const newRole = e.target.value as 'ADMIN' | 'USER'
    setIsLoading(true)

    try {
      await updateRole(user.id, newRole)
      onRoleChanged?.({ ...user, role: newRole })
      onToast?.(`${fullName} role updated to ${newRole}`, 'success')
    } catch (err) {
      if (err instanceof ApiError && err.status === 409) {
        onToast?.('Cannot remove the last admin user', 'error')
      } else {
        onToast?.('Failed to update role', 'error')
      }
      e.target.value = user.role
    } finally {
      setIsLoading(false)
    }
  }

  const handleDelete = async () => {
    setIsLoading(true)

    try {
      await deleteUser(user.id)
      onUserDeleted?.(user.id)
      onToast?.(`${fullName} deleted`, 'success')
      setDeleteDialogOpen(false)
    } catch (err) {
      if (err instanceof ApiError && err.status === 409) {
        onToast?.('Cannot delete the last admin user', 'error')
      } else {
        onToast?.('Failed to delete user', 'error')
      }
    } finally {
      setIsLoading(false)
    }
  }

  return (
    <>
      <article className="card border-base-300 bg-base-100 w-full border shadow-md">
        <div className="card-body flex-row items-center gap-4 p-4">
          <UserAvatar
            firstName={user.firstName}
            lastName={user.lastName}
            size="MEDIUM"
          />

          <div className="min-w-0 flex-1">
            <h2 className="truncate font-semibold">{fullName}</h2>
            <p className="text-base-content/70 truncate text-sm">
              {user.email}
            </p>
            <p className="text-base-content/50 mt-1 max-w-full truncate text-xs">
              ID: {user.id}
            </p>
            <div className="text-base-content/60 mt-2 flex flex-wrap gap-x-4 gap-y-1 text-xs">
              <span>Created: {formatDate(user.createdAt)}</span>
              <span>Last login: {formatDate(user.lastLoginAt)}</span>
            </div>
          </div>

          <div className="flex flex-none items-center gap-2">
            <select
              className="select select-bordered select-sm"
              value={user.role}
              onChange={handleRoleChange}
              aria-label={`Role for ${fullName}`}
              disabled={isLoading}
            >
              <option value="USER">USER</option>
              <option value="ADMIN">ADMIN</option>
            </select>
            <button
              type="button"
              className="btn btn-ghost btn-square text-error"
              aria-label={`Delete ${fullName}`}
              disabled={isLoading}
              onClick={() => setDeleteDialogOpen(true)}
            >
              <LuTrash2 className="h-5 w-5" />
            </button>
          </div>
        </div>
      </article>
      <DeleteUserDialog
        open={deleteDialogOpen}
        userName={fullName}
        isLoading={isLoading}
        onConfirm={handleDelete}
        onClose={() => setDeleteDialogOpen(false)}
      />
    </>
  )
}
export default UserCard
