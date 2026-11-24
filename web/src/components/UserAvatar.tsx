import { LuUser } from 'react-icons/lu'

export type AvatarSize = 'SMALL' | 'MEDIUM' | 'LARGE'

type UserAvatarProps = {
    firstName: string | null
    lastName: string | null
    size: AvatarSize
}

const sizeClasses: Record<AvatarSize, string> = {
  SMALL: 'h-8 w-8 text-sm',
  MEDIUM: 'h-12 w-12 text-base',
  LARGE: 'h-24 w-24 text-2xl',
}

const iconSizeClasses: Record<AvatarSize, string> = {
  SMALL: 'h-5 w-5',
  MEDIUM: 'h-6 w-6',
  LARGE: 'h-10 w-10',
}

function UserAvatar({firstName, lastName, size}: UserAvatarProps) {
    const initials = `${firstName?.trim().charAt(0) ?? ''}${lastName?.trim().charAt(0) ?? ''}`.toUpperCase()
    return (
        <span
          className={`inline-flex items-center justify-center rounded-full bg-accent font-semibold text-white ${sizeClasses[size]}`}
          role="img"
          aria-label={initials ? `User initials ${initials}` : 'User avatar'}
        >
          {initials || <LuUser className={iconSizeClasses[size]} aria-hidden="true" />}
        </span>
      )
}

export default UserAvatar