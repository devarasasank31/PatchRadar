import { render, screen } from '@testing-library/react'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { MemoryRouter } from 'react-router-dom'
import { describe, expect, it } from 'vitest'
import { AppRoutes } from './routes'

function renderRoutes(initialPath = '/') {
  const client = new QueryClient({
    defaultOptions: { queries: { retry: false } },
  })
  return render(
    <QueryClientProvider client={client}>
      <MemoryRouter initialEntries={[initialPath]}>
        <AppRoutes />
      </MemoryRouter>
    </QueryClientProvider>,
  )
}

describe('application routes', () => {
  it('renders the landing page at the root path', () => {
    renderRoutes('/')
    expect(
      screen.getByRole('heading', { name: /know what a pull request will break/i }),
    ).toBeInTheDocument()
    expect(screen.getByRole('link', { name: /analyse a pull request/i })).toBeInTheDocument()
  })

  it('renders the dashboard route', () => {
    renderRoutes('/dashboard')
    expect(screen.getByRole('heading', { name: 'Dashboard' })).toBeInTheDocument()
  })

  it('falls back to the not found page for unknown routes', () => {
    renderRoutes('/does-not-exist')
    expect(
      screen.getByRole('heading', { name: /this route does not exist/i }),
    ).toBeInTheDocument()
  })
})
