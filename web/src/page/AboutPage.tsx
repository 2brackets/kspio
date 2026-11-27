import { LuGithub, LuPackage, LuServer, LuBox } from 'react-icons/lu'
import logo from '../assets/logo.png'

function AboutPage() {
  const appVersion = '1.0.0'
  const webVersion = '1.0.0'
  const coreVersion = '0.0.1-SNAPSHOT'
  const githubUrl = 'https://github.com/2brackets/kspio'

  return (
    <main className="flex flex-1 items-center justify-center p-4">
      <section className="card border-base-300 bg-base-100 w-full max-w-md border shadow-xl">
        <div className="card-body items-center gap-4 text-center">
          <img src={logo} alt="Kspio" className="h-16 w-auto" />

          <div className="divider my-2" />

          <div className="w-full space-y-4">
            <div className="bg-base-200 rounded-lg p-4 text-left">
              <div className="flex items-center gap-2">
                <LuBox className="text-warning h-4 w-4" />
                <p className="text-base-content/50 text-xs tracking-wider uppercase">
                  App Version
                </p>
              </div>
              <p className="font-mono text-sm font-semibold">{appVersion}</p>
            </div>

            <div className="bg-base-200 rounded-lg p-4 text-left">
              <div className="flex items-center gap-2">
                <LuPackage className="text-info h-4 w-4" />
                <p className="text-base-content/50 text-xs tracking-wider uppercase">
                  Web Version
                </p>
              </div>
              <p className="font-mono text-sm font-semibold">{webVersion}</p>
            </div>

            <div className="bg-base-200 rounded-lg p-4 text-left">
              <div className="flex items-center gap-2">
                <LuServer className="text-success h-4 w-4" />
                <p className="text-base-content/50 text-xs tracking-wider uppercase">
                  Core Version
                </p>
              </div>
              <p className="font-mono text-sm font-semibold">{coreVersion}</p>
            </div>
          </div>

          <div className="divider my-2" />

          <a
            href={githubUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="btn btn-outline w-full"
          >
            <LuGithub className="h-5 w-5" />
            View on GitHub
          </a>

          <p className="text-base-content/50 text-xs">
            © 2026 2brackets. All rights reserved.
          </p>
        </div>
      </section>
    </main>
  )
}

export default AboutPage
