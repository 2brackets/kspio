import { apiClient } from "./ApiClient";

export type  LoginRequest= {
    email: string,
    password: string
}

export type LoginResponse = {
    id: string
    email: string,
    firstName: string | null,
    lastName: string | null,
    role: UserRole
    createdAt: string
    mustChangePassword: boolean
}

export type UserRole = 'ADMIN' | 'USER'

export function login(credentials: LoginRequest): Promise<LoginResponse> {
  return apiClient.post<LoginResponse>('/api/auth/login', credentials)
}

export function getCurrentUser(): Promise<LoginResponse> {
  return apiClient.get<LoginResponse>('/api/auth/me')
}

export function logout(): Promise<void> {
    return apiClient.post<void>('/api/auth/logout', {})
}

export function updateName(firstName: string, lastName: string): Promise<void>  {
    return apiClient.patch<void>('/api/users/me', {firstName: firstName, lastName: lastName})
}

export function updateEmail(newEmail: string): Promise<void> {
    return apiClient.patch<void>('/api/users/me/email', {newEmail})
}

export function changePassword(currentPassword: string, newPassword: string) {
    return apiClient.patch<void>('/api/users/me/password', {currentPassword, newPassword})
}

export function deleteAccount(currentPassword: string): Promise<void> {
    return apiClient.post<void>('/api/users/me/delete', {currentPassword})
}