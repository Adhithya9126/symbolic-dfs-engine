package com.glitchgame.solver;

import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.solver.SearchTelemetry.SearchAlgorithm;
import com.glitchgame.solver.SearchTelemetry.SearchStep;
import com.glitchgame.solver.SearchTelemetry.StepKind;

import java.util.*;

/**
 * Breadth-First Search (BFS) solver for finding shortest path to victory.
 * Guarantees optimal move length via level-order FIFO expansion.
 */
public class BFSSolver {
    private static final int DEFAULT_MAX_STATES = 60000;
    private static final int DEFAULT_MAX_DEPTH = 100;
    private static final int MAX_TRACE_STEPS = 500;

    /**
     * Backward-compatible summary result of a BFS search.
     */
    public record SearchResult(boolean solvable, List<Direction> solution, int statesExplored) {}

    /**
     * Finds the shortest path to victory using BFS.
     */
    public SearchResult findSolution(Grid initialGrid) {
        SearchTelemetry.SearchResult detailed = findSolutionDetailed(initialGrid);
        return new SearchResult(detailed.solvable(), detailed.solution(), detailed.statesExplored());
    }

    /**
     * Finds the shortest path to victory using BFS with full telemetry and trace.
     */
    public SearchTelemetry.SearchResult findSolutionDetailed(Grid initialGrid) {
        return findSolutionDetailed(initialGrid, DEFAULT_MAX_DEPTH, DEFAULT_MAX_STATES);
    }

    public SearchTelemetry.SearchResult findSolutionDetailed(Grid initialGrid, int maxDepth, int maxStates) {
        long startNs = System.nanoTime();
        Queue<SearchNode> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        List<SearchStep> trace = new ArrayList<>();

        Grid startCopy = initialGrid.deepCopy();
        String startHash = startCopy.generateHash();
        visited.add(startHash);
        queue.add(new SearchNode(0, -1, null, startCopy, Collections.emptyList(), startHash));

        int statesExplored = 0;
        int cyclesPruned = 0;
        int deadEndsPruned = 0;
        int maxDepthReached = 0;
        int maxFrontierSize = 1;
        int nextNodeId = 1;

        while (!queue.isEmpty() && statesExplored < maxStates) {
            maxFrontierSize = Math.max(maxFrontierSize, queue.size());
            SearchNode current = queue.poll();
            statesExplored++;
            int depth = current.path.size();
            maxDepthReached = Math.max(maxDepthReached, depth);

            if (current.grid.isVictoryConditionMet()) {
                recordStep(trace, current.nodeId, current.parentId, depth, current.moveFromParent,
                        StepKind.GOAL_FOUND, current.hash, queue.size());
                long elapsedMs = Math.max(1, (System.nanoTime() - startNs) / 1_000_000L);
                return new SearchTelemetry.SearchResult(
                        SearchAlgorithm.BFS, true, current.path, statesExplored,
                        cyclesPruned, deadEndsPruned, maxDepthReached, maxFrontierSize, elapsedMs, List.copyOf(trace));
            }

            if (depth >= maxDepth) {
                recordStep(trace, current.nodeId, current.parentId, depth, current.moveFromParent,
                        StepKind.PRUNE_DEPTH, current.hash, queue.size());
                continue;
            }

            recordStep(trace, current.nodeId, current.parentId, depth, current.moveFromParent,
                    StepKind.EXPAND, current.hash, queue.size());

            for (Direction dir : Direction.values()) {
                Grid nextGrid = current.grid.deepCopy();
                if (!nextGrid.tryMove(dir)) {
                    continue;
                }

                String nextHash = nextGrid.generateHash();
                int childId = nextNodeId++;

                if (!visited.add(nextHash)) {
                    cyclesPruned++;
                    recordStep(trace, childId, current.nodeId, depth + 1, dir,
                            StepKind.PRUNE_CYCLE, nextHash, queue.size());
                    continue;
                }

                if (!nextGrid.isVictoryConditionMet()
                        && (nextGrid.isDefeatConditionMet() || !nextGrid.hasControllableEntities())) {
                    deadEndsPruned++;
                    recordStep(trace, childId, current.nodeId, depth + 1, dir,
                            StepKind.PRUNE_DEFEAT, nextHash, queue.size());
                    continue;
                }

                List<Direction> newPath = new ArrayList<>(current.path.size() + 1);
                newPath.addAll(current.path);
                newPath.add(dir);
                queue.add(new SearchNode(childId, current.nodeId, dir, nextGrid, newPath, nextHash));
            }
        }

        long elapsedMs = Math.max(1, (System.nanoTime() - startNs) / 1_000_000L);
        return new SearchTelemetry.SearchResult(
                SearchAlgorithm.BFS, false, Collections.emptyList(), statesExplored,
                cyclesPruned, deadEndsPruned, maxDepthReached, maxFrontierSize, elapsedMs, List.copyOf(trace));
    }

    private void recordStep(List<SearchStep> trace, int nodeId, int parentId, int depth,
                            Direction move, StepKind kind, String hash, int frontierSize) {
        if (trace.size() < MAX_TRACE_STEPS) {
            trace.add(new SearchStep(trace.size(), nodeId, parentId, depth, move, kind, hash, frontierSize));
        }
    }

    public boolean isSolvable(Grid grid) {
        return findSolution(grid).solvable();
    }

    public Direction getNextHint(Grid grid) {
        SearchResult result = findSolution(grid);
        if (result.solvable() && !result.solution().isEmpty()) {
            return result.solution().get(0);
        }
        return null;
    }

    private record SearchNode(int nodeId, int parentId, Direction moveFromParent,
                              Grid grid, List<Direction> path, String hash) {}
}
