import type { LoginResponse } from '../api/AuthApi'
import UserAvatar from '../components/UserAvatar'
import { useState } from 'react'
import ProfileDialog, {
  type ProfileChange,
} from '../components/dialogs/ProfileDialog'
import {
  changePassword,
  deleteAccount,
  updateName,
  updateEmail,
} from '../api/AuthApi'
import { ApiError } from '../api/ApiClient'
import { LuKeyRound, LuPencil, LuTrash2 } from 'react-icons/lu'

type ProfilePageProps = {
  user: LoginResponse
  onUserUpdate: (user: LoginResponse | null) => void
  onToast: (message: string, type?: 'success' | 'error') => void
}

function ProfilePage({ user, onUserUpdate, onToast }: ProfilePageProps) {
  const [firstName, setFirstName] = useState(user.firstName ?? '')
  const [lastName, setLastName] = useState(user.lastName ?? '')
  const [email, setEmail] = useState(user.email)
  const [selectedChange, setSelectedChange] = useState<ProfileChange | null>(
    null
  )
  const [profileWarning, setProfileWarning] = useState<string | null>(null)
  const [currentPassword, setCurrentPassword] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [confirmPassword, setConfirmPassword] = useState('')
  const [deleteConfirmed, setDeleteConfirmed] = useState(false)

  const fullName = [user.firstName, user.lastName].filter(Boolean).join(' ')

  async function handleSaveProfile() {
    const newFirstName = firstName.trim()
    const newLastName = lastName.trim()
    const newEmail = email.trim()
    const originalFirstName = user.firstName ?? ''
    const originalLastName = user.lastName ?? ''

    if (
      newFirstName === originalFirstName &&
      newLastName === originalLastName &&
      newEmail === user.email
    ) {
      setProfileWarning('No changes made.')
      return
    }

    try {
      if (newEmail !== user.email) {
        await updateEmail(newEmail)
      }

      if (
        newFirstName !== originalFirstName ||
        newLastName !== originalLastName
      ) {
        await updateName(newFirstName, newLastName)
      }

      onUserUpdate({
        ...user,
        email: newEmail,
        firstName: newFirstName || null,
        lastName: newLastName || null,
      })
      onToast('Profile updated')
      setProfileWarning(null)
      setSelectedChange(null)
    } catch (error) {
      if (error instanceof ApiError && error.status === 409) {
        setProfileWarning('Email is already in use.')
      } else if (error instanceof ApiError && error.status === 400) {
        setProfileWarning('Enter a valid email address.')
      } else {
        setProfileWarning('Could not update your profile. Please try again.')
      }
    }
  }

  async function handleChangePassword() {
    setProfileWarning(null)

    if (!currentPassword) {
      setProfileWarning('Enter your current password.')
      return
    }
    if (newPassword.length < 6) {
      setProfileWarning('New password must be at least 6 characters.')
      return
    }
    if (newPassword !== confirmPassword) {
      setProfileWarning('New passwords do not match.')
      return
    }

    try {
      await changePassword(currentPassword, newPassword)
      onToast('Password changed')
      setCurrentPassword('')
      setNewPassword('')
      setConfirmPassword('')
      setProfileWarning(null)
      setSelectedChange(null)
    } catch (error) {
      if (error instanceof ApiError && error.status === 400) {
        setProfileWarning(
          'Current password is incorrect or the new password is invalid.'
        )
      } else {
        setProfileWarning('Could not change your password. Please try again.')
      }
    }
  }

  async function handleDeleteAccount() {
    setProfileWarning(null)

    if (!currentPassword) {
      setProfileWarning('Enter your current password.')
      return
    }
    if (!deleteConfirmed) {
      setProfileWarning('Confirm that you want to delete your account.')
      return
    }

    try {
      await deleteAccount(currentPassword)
      onUserUpdate(null)
      onToast('Account deleted')
      setSelectedChange(null)
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) {
        setProfileWarning('Current password is incorrect.')
      } else if (error instanceof ApiError && error.status === 409) {
        setProfileWarning('The last admin account cannot be deleted.')
      } else if (error instanceof ApiError && error.status === 400) {
        setProfileWarning('Enter your current password.')
      } else {
        setProfileWarning('Could not delete your account. Please try again.')
      }
    }
  }

  return (
    <main className="flex flex-1 items-center justify-center p-4">
      <section className="card border-base-300 bg-base-100 w-full max-w-md border shadow-xl">
        <div className="card-body items-center text-center">
          <UserAvatar
            firstName={user.firstName}
            lastName={user.lastName}
            size="LARGE"
          />
          <p className="text-base-content/50 max-w-full text-xs break-all">
            {user.id}
          </p>
          <h1 className="card-title">{fullName || 'Profile'}</h1>
          <p className="text-base-content/70 text-sm">{user.email}</p>

          <div className="rounded-box border-base-300 mt-2 border px-4 py-2 text-sm">
            <span className="font-semibold">{user.role}</span>
          </div>

          <div className="mt-4 flex w-full flex-col gap-2">
            <button
              type="button"
              className="btn border-base-300 bg-base-100 w-full"
              onClick={() => {
                setProfileWarning(null)
                setSelectedChange('name')
              }}
            >
              <LuPencil className="h-5 w-5" />
              Edit profile
            </button>
            <button
              type="button"
              className="btn border-base-300 bg-base-100 w-full"
              onClick={() => {
                setProfileWarning(null)
                setCurrentPassword('')
                setNewPassword('')
                setConfirmPassword('')
                setSelectedChange('password')
              }}
            >
              <LuKeyRound className="h-5 w-5" />
              Change password
            </button>
            <button
              type="button"
              className="btn border-error/60 bg-base-100 text-error w-full border"
              onClick={() => {
                setProfileWarning(null)
                setCurrentPassword('')
                setDeleteConfirmed(false)
                setSelectedChange('delete')
              }}
            >
              <LuTrash2 className="h-5 w-5" />
              Delete account
            </button>
          </div>
        </div>
      </section>
      {selectedChange && (
        <ProfileDialog
          change={selectedChange}
          firstName={firstName}
          lastName={lastName}
          email={email}
          warning={profileWarning}
          currentPassword={currentPassword}
          newPassword={newPassword}
          confirmPassword={confirmPassword}
          deleteConfirmed={deleteConfirmed}
          onFirstNameChange={setFirstName}
          onLastNameChange={setLastName}
          onEmailChange={setEmail}
          onCurrentPasswordChange={setCurrentPassword}
          onNewPasswordChange={setNewPassword}
          onConfirmPasswordChange={setConfirmPassword}
          onDeleteConfirmedChange={setDeleteConfirmed}
          onSave={
            selectedChange === 'password'
              ? handleChangePassword
              : selectedChange === 'delete'
                ? handleDeleteAccount
                : handleSaveProfile
          }
          onClose={() => setSelectedChange(null)}
        />
      )}
    </main>
  )
}

export default ProfilePage
