import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { StartAnalysisParams, useStartAnalysis, useAnalysis, useAnalysisHistory } from '../api/analysisApi';
import { StubPage } from './StubPage';

export function NewAnalysisPage() {
  const [owner, setOwner] = useState('');
  const [repo, setRepo] = useState('');
  const [prNumber, setPrNumber] = useState('');
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState(false);
  const [error, setError] = useState<string>('');
  const queryClient = useQueryClient();

  const mutation = useStartAnalysis({ owner, repo, prNumber: Number(prNumber) });

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setSuccess(false);

    try {
      await mutation.mutate();
      setSuccess(true);
      // Invalidate and refetch queries
      queryClient.invalidateQueries({ queryKey: ['analysis'] });
      queryClient.invalidateQueries({ queryKey: ['analysis/history'] });
    } catch (e: any) {
      setError(e.message || 'Failed to start analysis');
    } finally {
      setLoading(false);
    }
  };

  // Fetch previous analyses when component mounts
  useAnalysisHistory();

  return (
    <StubPage
      kicker="new analysis"
      title="Analyse a pull request"
      description="Submit a public GitHub pull request URL to fetch its diff, map affected components and score merge risk."
    >
      {success ? (
        <div className="flex min-h-screen flex-col items-center py-8">
          <h2 className="text-2xl font-bold mb-4">Analysis Started</h2>
          <p className="text-gray-600 mb-6">
            Pull request analysis has been initiated. Check the History page for results.
          </p>
          <button
            onClick={() => queryClient.navigateTo('/history')}
            className="btn btn-primary"
          >
            View History
          </button>
          <button
            onClick={() => queryClient.navigateTo(`/report/${mutation.data?.id}`)}
            className="btn btn-primary btn-secondary ms-2"
          >
            View Report
          </button>
        </div>
      ) : (
        <form onSubmit={handleSubmit} className="max-w-md w-full space-y-4 p-6 bg-panel rounded-lg">
          <div>
            <label className="block text-sm font-medium text-ink mb-1">
              GitHub Owner/Username
            </label>
            <input
              value={owner}
              onChange={(e) => setOwner(e.target.value)}
              type="text"
              placeholder="e.g., octocat"
              className="mt-1 block w-full rounded-md border-line bg-input p-2"
              required
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-ink mb-1">
              Repository Name
            </label>
            <input
              value={repo}
              onChange={(e) => setRepo(e.target.value)}
              type="text"
              placeholder="e.g., repo-name"
              className="mt-1 block w-full rounded-md border-line bg-input p-2"
              required
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-ink mb-1">
              Pull Request Number
            </label>
            <input
              value={prNumber}
              onChange={(e) => setPrNumber(e.target.value)}
              type="number"
              className="mt-1 block w-full rounded-md border-line bg-input p-2"
              required
            />
          </div>
          <button type="submit" disabled={loading} className="btn btn-primary w-full">
            {loading ? 'Analyzing...' : 'Start Analysis'}
          </button>
        </form>
      )}
    </StubPage>
  );
}