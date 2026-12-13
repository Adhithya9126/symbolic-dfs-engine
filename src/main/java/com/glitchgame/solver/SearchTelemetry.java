package com.glitchgame.solver;

import com.glitchgame.core.grid.Direction;

import java.util.List;

/**
 * Shared telemetry and trace data structures for AI search algorithms (DFS, BFS, A*).
 */
public final class SearchTelemetry {
    private SearchTelemetry() {}

    public enum SearchAlgorithm {
        DFS("Depth-First Search (DFS)", "Explores as deep as possible before backtracking. Fast on lucky paths, not guaranteed shortest."),
        BFS("Breadth-First Search (BFS)", "Explores level-by-level (FIFO queue). Guarantees shortest optimal move path."),
        A_STAR("A* Search (Manhattan)", "Informed search f(n)=g(n)+h(n). Guides toward WIN targets while remaining optimal.");

        private final String displayName;
        private final String conceptSummary;

        SearchAlgorithm(String displayName, String conceptSummary) {
            this.displayName = displayName;
            this.conceptSummary = conceptSummary;
        }

        public String getDisplayName() {
            return displayName;
        }

        public String getConceptSummary() {
            return conceptSummary;
        }
    }

    public enum StepKind {
        EXPAND,
        PRUNE_CYCLE,
        PRUNE_DEFEAT,
        PRUNE_DEPTH,
        BACKTRACK,
        GOAL_FOUND
    }

    public record SearchStep(
            int stepIndex,
            int nodeId,
            int parentId,
            int depth,
            Direction moveFromParent,
            StepKind kind,
            String stateHash,
            int frontierSize
    ) {}

    public record SearchResult(
            SearchAlgorithm algorithm,
            boolean solvable,
            List<Direction> solution,
            int statesExplored,
            int cyclesPruned,
            int deadEndsPruned,
            int maxDepthReached,
            int maxFrontierSize,
            long elapsedMs,
            List<SearchStep> trace
    ) {
        public int solutionLength() {
            return solution == null ? 0 : solution.size();
        }
    }
}
