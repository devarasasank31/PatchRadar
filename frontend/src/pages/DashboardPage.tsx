import { useQuery } from '@tanstack/react-query';
import { useAnalysisHistory } from '../api/analysisApi';

export function DashboardPage() {
  const { data: history, isLoading, isError, error } = useAnalysisHistory();

  if (isLoading) {
    return (
      <div className="p-6">
        <h1 className="text-2xl font-bold mb-4">Dashboard</h1>
        <p className="text-gray-600">Loading analytics...</p>
      </div>
    );
  }

  if (isError) {
    return (
      <div className="p-6">
        <h1 className="text-2xl font-bold mb-4">Dashboard</h1>
        <div className="alert alert-error mb-4">
          {error || 'Failed to load dashboard data'}
        </div>
      </div>
    );
  }

  // Compute simple analytics from history
  const totalAnalyses = history?.length || 0;
  const riskCounts = history?.reduce(
    (acc, analysis) => {
      acc[analysis.riskLevel] = (acc[analysis.riskLevel] || 0) + 1;
      return acc;
    },
    {} as Record<string, number>
  ) || {};

  return (
    <div className="p-6">
      <h1 className="text-2xl font-bold mb-4">Dashboard</h1>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <div className="bg-panel rounded-lg p-6">
          <h3 className="text-semibold mb-2">Total Analyses</h3>
          <p className="text-3xl font-bold">{totalAnalyses}</p>
        </div>
        <div className="bg-panel rounded-lg p-6">
          <h3 className="text-semibold mb-2">Critical</h3>
          <p className="text-3xl font-bold {riskCounts.CRITICAL < 0 ? 'text-red-500' : 'text-signal'}">
            {riskCounts.CRITICAL || 0}
          </p>
        </div>
        <div className="bg-panel rounded-lg p-6">
          <h3 className="text-semibold mb-2">High</h3>
          <p className="text-3xl font-bold {riskCounts.HIGH < 0 ? 'text-red-500' : 'text-signal'}">
            {riskCounts.HIGH || 0}
          </p>
        </div>
        <div className="bg-panel rounded-lg p-6">
          <h3 className="text-semibold mb-2">Moderate</h3>
          <p className="text-3xl font-bold {riskCounts.MODERATE < 0 ? 'text-red-500' : 'text-signal'}">
            {riskCounts.MODERATE || 0}
          </p>
        </div>
      </div>

      {history && history.length > 0 ? (
        <div className="mt-6">
          <h2 className="text-semibold mb-3">Recent Analyses</h2>
          <ul className="space-y-3">
            {history.slice(0, 5).map((analysis) => (
              <li
                key={analysis.id}
                onClick={() => {}}
                className="cursor-pointer hover:text-signal underline text-sm"
              >
                #{analysis.pullRequestNumber} - {analysis.repositoryFullName} -
                {analysis.riskLevel} ({analysis.riskScore})
              </li>
            ))}
          </ul>
        </div>
      ) : (
        <p className="text-gray-500">
          No analyses yet. Start a new analysis using the {'/analyze'} route.
        </p>
      )}
    </div>
  );
}