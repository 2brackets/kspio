import { LuCircleAlert } from 'react-icons/lu'

type AuthStatusBoxProps =
  { status: 'loading' } | { status: 'error'; message?: string }

function AuthStatusBox(props: AuthStatusBoxProps) {
  if (props.status === 'loading') {
    return (
      <section
        className="card border-base-300 bg-base-100 w-full max-w-sm border shadow-xl"
        role="status"
        aria-live="polite"
      >
        <div className="card-body items-center text-center">
          <span className="loading loading-spinner loading-lg text-accent" />
          <p>Loading...</p>
        </div>
      </section>
    )
  }

  return (
    <section
      className="card border-error/50 bg-base-100 w-full max-w-sm border shadow-xl"
      role="alert"
    >
      <div className="card-body items-center text-center">
        <h2 className="card-title">
          <LuCircleAlert className="text-error h-6 w-6" />
          Couldn’t load sign-in options
        </h2>
        <p className="text-base-content/70">
          {props.message ??
            'Check your connection and try again. If the problem continues, contact support.'}
        </p>
      </div>
    </section>
  )
}

export default AuthStatusBox
