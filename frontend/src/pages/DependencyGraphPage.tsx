import { useParams, useQuery } from 'react-router-dom';
import { useAnalysis } from '../api/analysisApi';
import { useQueryClient } from '@tanstack/react-query';
import { useEffect, useState } from 'react';
import { ReactFlowElement, addEdge, Background, Marks, Node, Edge } from 'reactflow';

interface DependencyNode {
  id: string;
  label: string;
  type: 'source' | 'test' | 'config' | 'build' | 'other';
}

interface DependencyEdge {
  id: string;
  source: string;
  target: string;
  type: 'imports' | 'dependsOn' | 'other';
}

export function DependencyGraphPage() {
  const { id } = useParams<{ id: string }>();
  const { data: analysis, isLoading, isError, error } = useAnalysis(id);
  const queryClient = useQueryClient();

  if (!id) {
    return (
      <div className="p-6">
        <h1 className="text-2xl font-bold mb-4">Dependency Graph</h1>
        <p className="text-gray-600">
          Select an analysis from the history to view the dependency graph.
        </p>
      </div>
    );
  }

  if (isLoading || isError) {
    return (
      <div className="p-6">
        <h1 className="text-2xl font-bold mb-4">Dependency Graph</h1>
        <div className="alert alert-error mb-4">
          {error || 'Loading analysis...'}
        </div>
      </div>
    );
  }

  if (!analysis) {
    return (
      <div className="p-6">
        <h1 className="text-2xl font-bold mb-4">Dependency Graph</h1>
        <p className="text-gray-600">Analysis not found</p>
      </div>
    );
  }

  // Build nodes and edges from the analysis data
  const [nodes, setNodes] = useState<ReactFlowElement[]>([]);
  const [edges, setEdges] = useState<ReactFlowElement[]>([]);

  useEffect(() => {
    if (!analysis) return;

    const constructedNodes: ReactFlowElement[] = [];
    const constructedEdges: ReactFlowElement[] = [];

    // Add analysis root node
    constructedNodes.push({
      id: 'analysis-root',
      type: 'other',
      label: `PR #${analysis.pullRequestNumber}\n${analysis.repositoryFullName}`,
      position: { x: 250, y: 50 },
    });

    // Add changed file nodes
    // We'll create nodes based on risk findings and changed file categories
    const fileCategories: Map<string, string> = new Map();
    fileCategories.set('SOURCE', 'Source');
    fileCategories.set('CONFIG', 'Config');
    fileCategories.set('TEST', 'Test');
    fileCategories.set('MIGRATION', 'Migration');
    fileCategories.set('BUILD', 'Build');

    // In a real implementation, we'd use the actual changedFiles, codeSymbols,
    // and dependencyEntity data from the analysis. For now, we construct
    // a simplified graph based on what's available.

    // Since the analysis entity may not have direct changedFiles in the API response,
    // we'll create a basic structure
    constructedNodes.push({
      id: 'files',
      type: 'other',
      label: `Changed Files: ${analysis.changedFilesCount}`,
      position: { x: 250, y: 200 },
    });

    // Add risk level node
    constructedNodes.push({
      id: 'risk-node',
      type: 'other',
      label: `Risk: ${analysis.riskLevel} (Score: ${analysis.riskScore})`,
      position: { x: 250, y: 350 },
    });

    // Add test recommendations concept
    constructedNodes.push({
      id: 'tests',
      type: 'other',
      label: 'Test Recommendations',
      position: { x: 250, y: 500 },
    });

    // Add edges
    constructedEdges.push(
      { id: 'e1', source: 'analysis-root', target: 'files', type: 'dependsOn' },
      { id: 'e2', source: 'analysis-root', target: 'risk-node', type: 'dependsOn' },
      { id: 'e3', source: 'analysis-root', target: 'tests', type: 'dependsOn' }
    );

    setNodes(constructedNodes);
    setEdges(constructedEdges);
  }, [analysis]);

  return (
    <div className="p-6">
      <h1 className="text-2xl font-bold mb-4">Dependency Graph</h1>

      {isLoading || !analysis
        ? <div className="alert alert-error mb-4">Loading analysis...</div>
        : null}

      <div className="h-[600] w-full rounded-lg bg-panel overflow-hidden mt-4">
        <Background />
        <Nodes
          nodes={nodes}
          // @ts-ignore
          onConnect={([node1, node2]) => {
            const newEdge: ReactFlowElement = {
              id: `e-${node1.id}-${node2.id}`,
              source: node1.id,
              target: node2.id,
              type: 'other',
            };
            setEdges((prev) => [...prev, newEdge]);
          }}
        />
        <Edges edges={edges} />
        <Marks />
      </div>

      <div className="mt-6">
        <h2 className="text-semibold mb-3">Graph Summary</h2>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
          <div className="bg-panel rounded-lg p-3">
            <p className="font-medium">Nodes</p>
            <p className="text-2xl font-bold">{nodes.length}</p>
          </div>
          <div className="bg-panel rounded-lg p-3">
            <p className="font-medium">Edges</p>
            <p className="text-2xl font-bold">{edges.length}</p>
          </div>
        </div>

        <div className="mt-4">
          <button
            onClick={() => queryClient.navigateTo('/history')}
            className="btn btn-sm btn-outline"
          >
            ← Back to History
          </button>
          <button
            onClick={() => queryClient.navigateTo('/')}
            className="btn btn-sm btn-outline"
          >
            ← Back to Home
          </button>
        </div>
      </div>
    </div>
  );
}

// Types for ReactFlow components
type Nodes = ReactFlowElement[];
type Edges = ReactFlowElement[];