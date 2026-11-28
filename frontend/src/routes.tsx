import { Route, Routes } from 'react-router-dom'
import { LandingPage } from './pages/LandingPage'
import { DashboardPage } from './pages/DashboardPage'
import { NewAnalysisPage } from './pages/NewAnalysisPage'
import { HistoryPage } from './pages/HistoryPage'
import { SettingsPage } from './pages/SettingsPage'
import { NotFoundPage } from './pages/NotFoundPage'
import { ReportPage } from './pages/ReportPage'
import { DependencyGraphPage } from './pages/DependencyGraphPage'

/**
 * Central route table. Report, changed-file explorer and dependency graph
 * routes are registered together with their pages.
 */
export function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<LandingPage />} />
      <Route path="/dashboard" element={<DashboardPage />} />
      <Route path="/analyze" element={<NewAnalysisPage />} />
      <Route path="/history" element={<HistoryPage />} />
      <Route path="/settings" element={<SettingsPage />} />
      <Route path="/report/:id" element={<ReportPage />} />
      <Route path="/graph/:id" element={<DependencyGraphPage />} />
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  )
}
