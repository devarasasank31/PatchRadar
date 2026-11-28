import { Compass } from 'lucide-react'
import { Link } from 'react-router-dom'

export function NotFoundPage() {
  return (
    <section className="mx-auto flex w-full max-w-7xl flex-col items-center px-4 py-24 text-center sm:px-6">
      <span className="grid h-12 w-12 place-items-center rounded-2xl bg-signal/10 text-signal ring-1 ring-signal/25">
        <Compass size={22} aria-hidden />
      </span>
      <p className="kicker mt-6">404</p>
      <h1 className="mt-2 text-3xl font-semibold tracking-tight text-ink">
        This route does not exist
      </h1>
      <p className="mt-3 max-w-md text-sm text-ink-muted">
        The page you were looking for was moved or the link is stale.
      </p>
      <Link to="/" className="btn btn-primary mt-6">
        Back to PatchRadar
      </Link>
    </section>
  )
}
