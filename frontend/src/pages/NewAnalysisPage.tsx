import { StubPage } from './StubPage'

export function NewAnalysisPage() {
  return (
    <StubPage
      kicker="new analysis"
      title="Analyse a pull request"
      description="Submit a public GitHub pull request URL to fetch its diff, map affected components and score merge risk."
    />
  )
}
