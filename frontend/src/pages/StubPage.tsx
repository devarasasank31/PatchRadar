import type { ReactNode } from 'react'

interface StubPageProps {
  kicker: string
  title: string
  description: string
  children?: ReactNode
}

/**
 * Scaffold placeholder used while the dedicated page implementations are
 * wired up. Replaced by the full page in the frontend phase.
 */
export function StubPage({ kicker, title, description, children }: StubPageProps) {
  return (
    <section className="mx-auto w-full max-w-7xl px-4 py-12 sm:px-6 lg:px-8">
      <p className="kicker">{kicker}</p>
      <h1 className="mt-2 text-3xl font-semibold tracking-tight text-ink">{title}</h1>
      <p className="mt-3 max-w-2xl text-sm leading-relaxed text-ink-muted">{description}</p>
      {children ? <div className="mt-8">{children}</div> : null}
    </section>
  )
}
