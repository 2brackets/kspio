import type { LoginResponse } from '../api/AuthApi'

type DashboardPageProps = {
  user: LoginResponse
}

function DashboardPage({ user }: DashboardPageProps) {
  return (
    <main className="flex flex-1 items-center justify-center p-4">
      <section className="card border-base-300 bg-base-100 w-full max-w-sm border shadow-xl">
        <div className="card-body">
          <h1 className="card-title">
            Welcome, {user.firstName} {user.lastName}
          </h1>
          <p>Signed in as {user.email}</p>
        </div>
      </section>
    </main>
  )
}

export default DashboardPage
