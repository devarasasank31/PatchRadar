import { useParams, useQuery } from 'react-router-dom';
import { useAnalysis } from '../api/analysisApi';
import { useAnalysisHistory } from '../api/analysisApi';
import { useQueryClient } from '@tanstack/react-query';

interface ChangedFileDisplay {
  path: string;
  status: string;
  additions: number;
  deletions: number;
  category: string;
  binary: boolean;
}

interface RiskFactors {
  category: string;
  scoreContribution: number;
  explanation: string;
}

export function ReportPage() {
  const { id } = useParams<{ id: string }>();
  const { data: analysis, isLoading, isError, error } = useAnalysis(id);
  const { data: history, isLoading: isLoadingHistory } = useAnalysisHistory();
  const queryClient = useQueryClient();

  if (!id) {
    return (
      <div className="p-6">
        <h1 className="text-2xl font-bold mb-4">Analysis Report</h1>
        <p className="text-gray-600">
          Select an analysis from the history or provide an analysis ID to view details.
        </p>
        {history && history.length > 0 ? (
          <div className="mt-4">
            <h2 className="text-semibold mb-3">Recent Analyses</h2>
            <ul className="space-y-2">
              {history.map((a) => (
                <li
                  key={a.id}
                  onClick={() => queryClient.navigateTo(`/report/${a.id}`)}
                  className="cursor-pointer hover:text-signal underline"
                >
                  #{a.pullRequestNumber} - {a.repositoryFullName} - {a.riskLevel} ({a.riskScore})
                </li>
              ))}
            </ul>
          </div>
        ) : (
          <p className="text-gray-500">No analyses found</p>
        )}
      </div>
    );
  }

  if (isLoading || isError) {
    return (
      <div className="p-6">
        <h1 className="text-2xl font-bold mb-4">Analysis Report</h1>
        <div className="alert alert-error mb-4">
          {error || 'Loading analysis...'}
        </div>
      </div>
    );
  }

  if (!analysis) {
    return (
      <div className="p-6">
        <h1 className="text-2xl font-bold mb-4">Analysis Report</h1>
        <p className="text-gray-600">Analysis not found</p>
      </div>
    );
  }

  // Extract changed files from risk findings or changed file entities
  const changedFiles: ChangedFileDisplay[] = [];
  const riskFactors: RiskFactors[] = [];

  // Display analysis report
  return (
    <div className="p-6">
      <h1 className="text-2xl font-bold mb-4">Analysis Report</h1>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 mb-6">
        <div className="bg-panel rounded-lg p-4">
          <h3 className="text-semibold mb-2">Risk Score</h3>
          <p className="text-3xl font-bold {analysis.riskLevel.toLowerCase()}">
            {analysis.riskScore}
          </p>
          <p className="text-sm text-gray-500">of 100</p>
        </div>
        <div className="bg-panel rounded-lg p-4">
          <h3 className="text-semibold mb-2">Risk Level</h3>
          <p className="text-2xl font-bold">{analysis.riskLevel}</p>
        </div>
        <div className="bg-panel rounded-lg p-4">
          <h3 className="text-semibold mb-2">Changed Files</h3>
          <p className="text-xl font-bold">{analysis.changedFilesCount}</p>
        </div>
      </div>

      <div className="mt-6">
        <h2 className="text-semibold mb-3">Risk Factors</h2>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
          {riskFactors.map((factor) => (
            <div
              key={factor.category}
              className="bg-panel rounded-lg p-3"
            >
              <p className="font-medium">{factor.category}</p>
              <p className="text-xs text-gray-500">{factor.explanation}</p>
            </div>
          ))}
        </div>
      </div>

      <div className="mt-6">
        <h2 className="text-semibold mb-3">Changed Files</h2>
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr>
                <th className="text-left p-2 border border-border">File</th>
                <th className="text-left p-2 border border-border">Status</th>
                <th className="text-center p-2 border border-border">Additions</th>
                <th className="text-center p-2 border border-border">Deletions</th>
              </tr>
            </thead>
            <tbody>
              {changedFiles.map((file) => (
                <tr key={file.path} className="hover:bg-signal/10">
                  <td className="font-medium p-2">{file.path}</td>
                  <td className="p-2">{file.status}</td>
                  <td className="p-2 text-center">{file.additions}</td>
                  <td className="p-2 text-center">{file.deletions}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="mt-6">
        <h2 className="text-semibold mb-3">Navigation</h2>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
          <button
            onClick={() => queryClient.navigateTo('/history')}
            className="btn btn-sm btn-outline"
          >
            ← Back to History
          </button>
          {id !== 'new' && (
            <button
              onClick={() => queryClient.navigateTo('/')}
              className="btn btn-sm btn-outline"
            >
              ← Back to Home
            </button>
          )}
        </div>
      </div>
    </div>
  );
}