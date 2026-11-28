import { useParams, useQuery } from 'react-router-dom';
import { useAnalysisHistory } from '../api/analysisApi';
import { useQueryClient } from '@tanstack/react-query';

export function HistoryPage() {
  const { data: history, isLoading, isError, error } = useAnalysisHistory();
  const queryClient = useQueryClient();

  if (isLoading) {
    return (
      <div className="p-6">
        <h1 className="text-2xl font-bold mb-4">Analysis History</h1>
        <p className="text-gray-600">Loading analyses...</p>
      </div>
    );
  }

  if (isError) {
    return (
      <div className="p-6">
        <h1 className="text-2xl font-bold mb-4">Analysis History</h1>
        <div className="alert alert-error mb-4">
          {error || 'Failed to load history'}
        </div>
      </div>
    );
  }

  return (
    <div className="p-6">
      <h1 className="text-2xl font-bold mb-4">Analysis History</h1>

      {history && history.length > 0 ? (
        <div className="space-y-4">
          {history.map((analysis) => (
            <div
              key={analysis.id}
              onClick={() => queryClient.navigateTo(`/report/${analysis.id}`)}
              className="cursor-pointer hover:text-signal underline rounded-lg p-4 bg-panel transition-colors"
            >
              <div className="flex justify-between items-start">
                <div>
                  <h3 className="font-medium">
                    #{analysis.pullRequestNumber} - {analysis.repositoryFullName}
                  </h3>
                  <p className="text-sm text-gray-500">
                    Author: {analysis.authorLogin} • {'PR ' +
                      analysis.baseRef + ' → ' + analysis.headRef}
                  </p>
                </div>
                <div className="text-right">
                  <p className="text-xl font-bold {analysis.riskLevel.toLowerCase()}">
                    {analysis.riskLevel}
                  </p>
                  <p className="text-sm text-gray-500">Score: {analysis.riskScore}</p>
                </div>
              </div>
            </div>
          ))}
        </div>
      ) : (
        <p className="text-gray-500">
          No analyses found. Start a new analysis using the {'/analyze'} route.
        </p>
      )}
    </div>
  );
}