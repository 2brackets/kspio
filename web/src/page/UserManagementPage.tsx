import { useEffect, useState } from 'react'
import { getUsers, type AdminUser } from '../api/AdminApi'
import AuthStatusBox from '../components/AuthStatusBox'
import UserCard from '../components/UserCard'
import CreateUserDialog from '../components/dialogs/CreateUserDialog'
import { LuUserPlus, LuUsers } from 'react-icons/lu'

type UserManagementPageProps = {
  onToast: (message: string, type?: 'success' | 'error') => void
}

function UserManagementPage({ onToast }: UserManagementPageProps) {
  const [users, setUsers] = useState<AdminUser[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [search, setSearch] = useState('')
  const [roleFilter, setRoleFilter] = useState<'ALL' | 'ADMIN' | 'USER'>('ALL')
  const [createDialogOpen, setCreateDialogOpen] = useState(false)

  useEffect(() => {
    let cancelled = false

    getUsers()
      .then((loadedUsers) => {
        if (!cancelled) setUsers(loadedUsers)
      })
      .catch(() => {
        if (!cancelled) setError('Could not load users.')
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [])

  const handleRoleChanged = (updatedUser: AdminUser) => {
    setUsers((currentUsers) =>
      currentUsers.map((user) =>
        user.id === updatedUser.id ? updatedUser : user
      )
    )
  }

  const handleUserDeleted = (userId: string) => {
    setUsers((currentUsers) =>
      currentUsers.filter((user) => user.id !== userId)
    )
  }

  const visibleUsers = users.filter((user) => {
    const matchesRole = roleFilter === 'ALL' || user.role === roleFilter
    const searchText = search.trim().toLowerCase()
    const fullName = [user.firstName, user.lastName]
      .filter(Boolean)
      .join(' ')
      .toLowerCase()

    const matchesSearch =
      searchText === '' ||
      fullName.includes(searchText) ||
      user.email.toLowerCase().includes(searchText)

    return matchesRole && matchesSearch
  })

  return (
    <main className="flex flex-1 p-4 md:p-8">
      <section className="mx-auto w-full max-w-4xl">
        <h1 className="mb-6 flex items-center gap-3 text-2xl font-bold">
          <LuUsers className="text-accent h-7 w-7" />
          User management
        </h1>

        <div className="mb-4 flex flex-col gap-2 sm:flex-row">
          <input
            type="search"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder="Search name or email"
            className="input input-bordered w-full"
            aria-label="Search users"
          />
          <select
            value={roleFilter}
            onChange={(event) =>
              setRoleFilter(event.target.value as 'ALL' | 'ADMIN' | 'USER')
            }
            className="select select-bordered w-full sm:w-40"
            aria-label="Filter users by role"
          >
            <option value="ALL">All roles</option>
            <option value="ADMIN">ADMIN</option>
            <option value="USER">USER</option>
          </select>
          <button
            type="button"
            className="btn btn-accent w-full text-white sm:w-auto"
            onClick={() => setCreateDialogOpen(true)}
          >
            <LuUserPlus className="h-5 w-5" />
            Add user
          </button>
        </div>

        {loading ? (
          <AuthStatusBox status="loading" />
        ) : error ? (
          <AuthStatusBox status="error" message={error} />
        ) : (
          <div className="flex flex-col gap-3">
            {visibleUsers.map((user) => (
              <UserCard
                key={user.id}
                user={user}
                onRoleChanged={handleRoleChanged}
                onUserDeleted={handleUserDeleted}
                onToast={onToast}
              />
            ))}
          </div>
        )}
      </section>
      <CreateUserDialog
        open={createDialogOpen}
        onClose={() => setCreateDialogOpen(false)}
        onCreated={(createdUser) =>
          setUsers((currentUsers) => [createdUser, ...currentUsers])
        }
      />
    </main>
  )
}

export default UserManagementPage
