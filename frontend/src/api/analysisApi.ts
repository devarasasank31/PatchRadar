import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { AnalysisEntity } from '../pages/NewAnalysisPage';

const API_BASE = import.meta.env.VITE_API_BASE_URL || '';

export interface StartAnalysisParams {
  owner: string;
  repo: string;
  pullRequestNumber: number;
}

export interface AnalysisSummary {
  id: string;
  repositoryFullName: string;
  pullRequestNumber: number;
  title: string;
  authorLogin: string;
  baseRef: string;
  headRef: string;
  baseSha: string;
  headSha: string;
  status: string;
  riskScore: number;
  riskLevel: string;
  changedFilesCount: number;
  createdAt: string;
}

export const useStartAnalysis = (params: StartAnalysisParams) => {
  return useMutation({
    mutationFn: async () => {
      const response = await fetch(`/api/analysis/start?owner=${params.owner}&repo=${params.repo}&pullRequestNumber=${params.pullRequestNumber}`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
      });
      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.detail || 'Failed to start analysis');
      }
      return response.json();
    },
  });
};

export const useAnalysis = (id: string) => {
  return useQuery({
    queryKey: ['analysis', id],
    queryFn: async () => {
      const response = await fetch(`/api/analysis/get?id=${id}`);
      if (!response.ok) {
        throw new Error('Failed to fetch analysis');
      }
      return response.json();
    },
    staleTime: 30_000,
  });
};

export const useAnalysisHistory = () => {
  return useQuery({
    queryKey: ['analysis/history'],
    queryFn: async () => {
      const response = await fetch(`/api/analysis/history`);
      if (!response.ok) {
        throw new Error('Failed to fetch analysis history');
      }
      return response.json();
    },
    staleTime: 60_000,
  });
};