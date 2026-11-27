import { LuCircleAlert, LuCircleCheck } from 'react-icons/lu'

export type ToastProps = {
  message: string
  type?: 'success' | 'error'
}

export function Toast({ message, type = 'success' }: ToastProps) {
  const isSuccess = type === 'success'

  return (
    <div
      className={`alert ${isSuccess ? 'alert-success' : 'alert-error'} shadow-lg`}
      role={isSuccess ? 'status' : 'alert'}
    >
      {isSuccess ? (
        <LuCircleCheck className="h-5 w-5" aria-hidden="true" />
      ) : (
        <LuCircleAlert className="h-5 w-5" aria-hidden="true" />
      )}
      <span>{message}</span>
    </div>
  )
}
