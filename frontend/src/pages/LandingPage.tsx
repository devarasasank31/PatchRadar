import { ArrowRight, Radar, ShieldAlert, TestTube2 } from 'lucide-react'
import { Link } from 'react-router-dom'

const HIGHLIGHTS = [
  {
    icon: ShieldAlert,
    title: 'Deterministic risk scoring',
    body: 'Every point of the 0–100 score is explained with weights, factors and source evidence.',
  },
  {
    icon: Radar,
    title: 'Blast-radius mapping',
    body: 'A dependency graph built from real code shows what a single file change can break.',
  },
  {
    icon: TestTube2,
    title: 'Test recommendations',
    body: 'Suggested tests are derived from changed symbols, reverse dependencies and API surface.',
  },
]

/**
 * Marketing landing page: introduces the product, shows the value
 * proposition and routes developers into the analysis flow.
 */
export function LandingPage() {
  return (
    <div className="relative overflow-hidden">
      <div className="pointer-events-none absolute inset-x-0 top-0 h-[420px] glow-top" aria-hidden />
      <div className="pointer-events-none absolute inset-0 bg-grid" aria-hidden />

      <section className="relative mx-auto w-full max-w-7xl px-4 pb-20 pt-16 sm:px-6 sm:pt-24 lg:px-8">
        <div className="mx-auto max-w-3xl text-center">
          <p className="kicker fade-up">pull request intelligence</p>
          <h1 className="fade-up mt-4 text-4xl font-semibold leading-[1.05] tracking-tight text-balance sm:text-5xl lg:text-6xl">
            Know what a pull request will break <span className="text-gradient">before you merge it</span>.
          </h1>
          <p className="fade-up mx-auto mt-6 max-w-2xl text-base leading-relaxed text-ink-muted sm:text-lg">
            PatchRadar analyses real source code, diffs and dependencies to surface
            affected components, risky changes and the tests worth running — with
            evidence, not vibes.
          </p>
          <div className="fade-up mt-8 flex flex-col items-center justify-center gap-3 sm:flex-row">
            <Link to="/analyze" className="btn btn-primary px-6 py-3 text-base">
              Analyse a pull request
              <ArrowRight size={18} aria-hidden />
            </Link>
            <Link to="/dashboard" className="btn btn-ghost px-6 py-3 text-base">
              Open dashboard
            </Link>
          </div>
        </div>

        <div className="mx-auto mt-16 grid max-w-5xl gap-4 sm:grid-cols-3">
          {HIGHLIGHTS.map((item) => (
            <article key={item.title} className="card p-5">
              <span className="grid h-10 w-10 place-items-center rounded-lg bg-signal/10 text-signal ring-1 ring-signal/25">
                <item.icon size={18} aria-hidden />
              </span>
              <h2 className="mt-4 text-sm font-semibold text-ink">{item.title}</h2>
              <p className="mt-2 text-sm leading-relaxed text-ink-muted">{item.body}</p>
            </article>
          ))}
        </div>
      </section>
    </div>
  )
}
