import { useState } from 'react'
import type { ReactNode } from 'react'
import {
  History,
  LayoutDashboard,
  Menu,
  PlusCircle,
  Radar,
  Settings2,
  X,
} from 'lucide-react'
import { NavLink, useLocation } from 'react-router-dom'

interface AppShellProps {
  children: ReactNode
}

interface NavItem {
  to: string
  label: string
  icon: typeof LayoutDashboard
}

const NAV_ITEMS: NavItem[] = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/analyze', label: 'New analysis', icon: PlusCircle },
  { to: '/history', label: 'History', icon: History },
  { to: '/settings', label: 'Settings', icon: Settings2 },
]

function navClassName({ isActive }: { isActive: boolean }) {
  return [
    'inline-flex items-center gap-2 rounded-lg px-3 py-2 text-sm font-medium transition-colors',
    isActive
      ? 'bg-signal/10 text-signal'
      : 'text-ink-muted hover:bg-white/5 hover:text-ink',
  ].join(' ')
}

/**
 * Shared application chrome: top navigation, routed content and footer.
 * The landing page renders inside the same shell so navigation stays
 * available while the product is introduced.
 */
export function AppShell({ children }: AppShellProps) {
  const [menuOpen, setMenuOpen] = useState(false)
  const location = useLocation()
  const isLanding = location.pathname === '/'

  return (
    <div className="flex min-h-screen flex-col">
      <header className="sticky top-0 z-40 border-b border-line bg-panel/85 backdrop-blur-md">
        <div className="mx-auto flex h-16 w-full max-w-7xl items-center justify-between gap-4 px-4 sm:px-6 lg:px-8">
          <NavLink to="/" className="group flex items-center gap-2.5" onClick={() => setMenuOpen(false)}>
            <span className="grid h-9 w-9 place-items-center rounded-xl bg-signal/12 text-signal ring-1 ring-signal/30">
              <Radar size={18} aria-hidden />
            </span>
            <span className="flex flex-col leading-tight">
              <span className="text-[15px] font-semibold tracking-tight text-ink">
                PatchRadar
              </span>
              <span className="mono text-[10px] uppercase tracking-[0.2em] text-ink-dim">
                pr risk analyzer
              </span>
            </span>
          </NavLink>

          {!isLanding && (
            <nav className="hidden items-center gap-1 md:flex" aria-label="Primary">
              {NAV_ITEMS.map((item) => (
                <NavLink key={item.to} to={item.to} className={navClassName}>
                  <item.icon size={16} aria-hidden />
                  {item.label}
                </NavLink>
              ))}
            </nav>
          )}

          <div className="flex items-center gap-2">
            {!isLanding && (
              <NavLink to="/analyze" className="btn btn-primary hidden sm:inline-flex">
                <PlusCircle size={16} aria-hidden />
                Analyse a PR
              </NavLink>
            )}
            {!isLanding && (
              <button
                type="button"
                className="btn btn-ghost md:hidden"
                aria-expanded={menuOpen}
                aria-label={menuOpen ? 'Close menu' : 'Open menu'}
                onClick={() => setMenuOpen((open) => !open)}
              >
                {menuOpen ? <X size={16} /> : <Menu size={16} />}
              </button>
            )}
          </div>
        </div>

        {!isLanding && menuOpen && (
          <nav
            className="border-t border-line bg-panel px-4 py-3 md:hidden"
            aria-label="Mobile"
          >
            <div className="flex flex-col gap-1">
              {NAV_ITEMS.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  className={navClassName}
                  onClick={() => setMenuOpen(false)}
                >
                  <item.icon size={16} aria-hidden />
                  {item.label}
                </NavLink>
              ))}
            </div>
          </nav>
        )}
      </header>

      <main className="flex-1">{children}</main>

      <footer className="border-t border-line bg-panel">
        <div className="mx-auto flex w-full max-w-7xl flex-col items-start justify-between gap-3 px-4 py-6 text-xs text-ink-dim sm:flex-row sm:items-center sm:px-6 lg:px-8">
          <p>
            PatchRadar — deterministic pull request risk analysis with optional
            AI-assisted summaries.
          </p>
          <p className="mono">evidence first · never executes repository code</p>
        </div>
      </footer>
    </div>
  )
}
