import { apiClient } from './ApiClient'

export type AdminUserRole = 'ADMIN' | 'USER'

export type AdminUser = {
  id: string
  email: string
  firstName: string | null
  lastName: string | null
  role: AdminUserRole
  createdAt: string
  lastLoginAt: string | null
}

export type CreateUserRequest = {
  email: string
  firstName: string
  lastName: string
  role: AdminUserRole
}

export type CreateUserResponse = {
  user: AdminUser
  temporaryPassword: string
}

export function getUsers(role?: AdminUserRole): Promise<AdminUser[]> {
  return apiClient.get<AdminUser[]>(
    '/api/admin/users',
    role ? { role } : undefined
  )
}

export function createUser(
  request: CreateUserRequest
): Promise<CreateUserResponse> {
  return apiClient.post<CreateUserResponse>('/api/admin/users', request)
}

export function updateRole(userId: string, role: AdminUserRole): Promise<void> {
  return apiClient.patch(`/api/admin/users/${userId}/role`, { role })
}

export function deleteUser(userId: string): Promise<void> {
  return apiClient.delete(`/api/admin/users/${userId}`)
}
