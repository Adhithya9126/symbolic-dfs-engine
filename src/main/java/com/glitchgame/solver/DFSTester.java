package com.glitchgame.solver;

import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.solver.SearchTelemetry.SearchAlgorithm;
import com.glitchgame.solver.SearchTelemetry.SearchResult;
import com.glitchgame.solver.SearchTelemetry.SearchStep;
import com.glitchgame.solver.SearchTelemetry.StepKind;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Depth-First Search (DFS / Iterative-Deepening DFS) solver and level validator.
 * Uses stack-based recursive DFS with depth-aware state hashing to prune cycles,
 * prune defeat dead-ends, and avoid getting trapped in infinite deep branches.
 */
public class DFSTester {
    private static final int DEFAULT_MAX_DEPTH = 64;
    private static final int DEFAULT_MAX_STATES = 80000;
    private static final int MAX_TRACE_STEPS = 500;

    private int statesExplored;

    public boolean isSolvable(Grid initialGrid) {
        return findSolutionWithTrace(initialGrid).solvable();
    }

    public SearchResult findSolutionWithTrace(Grid initialGrid) {
        return findSolutionWithTrace(initialGrid, DEFAULT_MAX_DEPTH, DEFAULT_MAX_STATES);
    }

    public SearchResult findSolutionWithTrace(Grid initialGrid, int maxDepth, int maxStates) {
        long startNs = System.nanoTime();
        int totalStatesExplored = 0;
        int totalCyclesPruned = 0;
        int totalDeadEndsPruned = 0;
        int overallMaxDepth = 0;
        int overallMaxStack = 1;

        int[] depthSchedule = buildDepthSchedule(maxDepth);
        List<SearchStep> lastTrace = Collections.emptyList();

        for (int depthLimit : depthSchedule) {
            if (totalStatesExplored >= maxStates) {
                break;
            }
            Map<String, Integer> bestDepthVisited = new HashMap<>();
            List<SearchStep> trace = new ArrayList<>();
            List<Direction> solutionPath = new ArrayList<>();

            int remainingBudget = maxStates - totalStatesExplored;
            DfsContext ctx = new DfsContext(bestDepthVisited, trace, solutionPath, depthLimit, remainingBudget);

            Grid rootCopy = initialGrid.deepCopy();
            String rootHash = rootCopy.generateHash();
            bestDepthVisited.put(rootHash, 0);

            boolean solved = dfs(rootCopy, 0, 0, -1, null, ctx);

            totalStatesExplored += ctx.statesExplored;
            totalCyclesPruned += ctx.cyclesPruned;
            totalDeadEndsPruned += ctx.deadEndsPruned;
            overallMaxDepth = Math.max(overallMaxDepth, ctx.maxDepthReached);
            overallMaxStack = Math.max(overallMaxStack, ctx.maxStackDepth);
            lastTrace = trace;

            if (solved) {
                long elapsedMs = Math.max(1, (System.nanoTime() - startNs) / 1_000_000L);
                this.statesExplored = totalStatesExplored;
                return new SearchResult(
                        SearchAlgorithm.DFS,
                        true,
                        List.copyOf(ctx.solutionPath),
                        totalStatesExplored,
                        totalCyclesPruned,
                        totalDeadEndsPruned,
                        overallMaxDepth,
                        overallMaxStack,
                        elapsedMs,
                        List.copyOf(trace)
                );
            }
        }

        long elapsedMs = Math.max(1, (System.nanoTime() - startNs) / 1_000_000L);
        this.statesExplored = totalStatesExplored;
        return new SearchResult(
                SearchAlgorithm.DFS,
                false,
                Collections.emptyList(),
                totalStatesExplored,
                totalCyclesPruned,
                totalDeadEndsPruned,
                overallMaxDepth,
                overallMaxStack,
                elapsedMs,
                List.copyOf(lastTrace)
        );
    }

    private int[] buildDepthSchedule(int maxDepth) {
        List<Integer> limits = new ArrayList<>();
        int[] presets = {12, 18, 26, 36, 50, maxDepth};
        for (int p : presets) {
            if (p <= maxDepth && (limits.isEmpty() || limits.get(limits.size() - 1) < p)) {
                limits.add(p);
            }
        }
        if (limits.isEmpty()) {
            limits.add(maxDepth);
        }
        return limits.stream().mapToInt(Integer::intValue).toArray();
    }

    private boolean dfs(Grid grid, int depth, int nodeId, int parentId, Direction moveFromParent, DfsContext ctx) {
        if (ctx.statesExplored >= ctx.maxStates) {
            return false;
        }

        ctx.statesExplored++;
        ctx.maxDepthReached = Math.max(ctx.maxDepthReached, depth);
        ctx.maxStackDepth = Math.max(ctx.maxStackDepth, depth + 1);
        String stateHash = grid.generateHash();

        if (grid.isVictoryConditionMet()) {
            ctx.record(nodeId, parentId, depth, moveFromParent, StepKind.GOAL_FOUND, stateHash, depth + 1);
            return true;
        }

        if (grid.isDefeatConditionMet() || !grid.hasControllableEntities()) {
            ctx.deadEndsPruned++;
            ctx.record(nodeId, parentId, depth, moveFromParent, StepKind.PRUNE_DEFEAT, stateHash, depth + 1);
            return false;
        }

        if (depth >= ctx.maxDepth) {
            ctx.record(nodeId, parentId, depth, moveFromParent, StepKind.PRUNE_DEPTH, stateHash, depth + 1);
            return false;
        }

        ctx.record(nodeId, parentId, depth, moveFromParent, StepKind.EXPAND, stateHash, depth + 1);

        Direction[] order = {Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.UP};
        for (Direction dir : order) {
            if (ctx.statesExplored >= ctx.maxStates) {
                return false;
            }
            Grid clonedGrid = grid.deepCopy();
            if (!clonedGrid.tryMove(dir)) {
                continue;
            }

            String nextHash = clonedGrid.generateHash();
            int nextDepth = depth + 1;
            int childId = ++ctx.nextNodeId;

            Integer prevBestDepth = ctx.bestDepthVisited.get(nextHash);
            if (prevBestDepth != null && prevBestDepth <= nextDepth) {
                ctx.cyclesPruned++;
                ctx.record(childId, nodeId, nextDepth, dir, StepKind.PRUNE_CYCLE, nextHash, nextDepth + 1);
                continue;
            }

            ctx.bestDepthVisited.put(nextHash, nextDepth);
            ctx.solutionPath.add(dir);

            if (dfs(clonedGrid, nextDepth, childId, nodeId, dir, ctx)) {
                return true;
            }

            ctx.solutionPath.remove(ctx.solutionPath.size() - 1);
            ctx.record(childId, nodeId, nextDepth, dir, StepKind.BACKTRACK, nextHash, depth + 1);
        }

        return false;
    }

    public int getStatesExplored() {
        return statesExplored;
    }

    public ValidationResult validateLevel(Grid grid) {
        SearchResult res = findSolutionWithTrace(grid);
        return new ValidationResult(
                res.solvable(),
                res.statesExplored(),
                res.elapsedMs(),
                res.solvable()
                        ? String.format("Level is solvable (DFS found %d-move path, %d states, %d cycles pruned)",
                                res.solutionLength(), res.statesExplored(), res.cyclesPruned())
                        : String.format("Level appears unsolvable within %d states (%d cycles pruned, %d dead ends)",
                                res.statesExplored(), res.cyclesPruned(), res.deadEndsPruned())
        );
    }

    public record ValidationResult(
            boolean solvable,
            int statesExplored,
            long timeMs,
            String message
    ) {}

    private static final class DfsContext {
        final Map<String, Integer> bestDepthVisited;
        final List<SearchStep> trace;
        final List<Direction> solutionPath;
        final int maxDepth;
        final int maxStates;
        int statesExplored = 0;
        int cyclesPruned = 0;
        int deadEndsPruned = 0;
        int maxDepthReached = 0;
        int maxStackDepth = 1;
        int nextNodeId = 0;

        DfsContext(Map<String, Integer> bestDepthVisited, List<SearchStep> trace, List<Direction> solutionPath,
                   int maxDepth, int maxStates) {
            this.bestDepthVisited = bestDepthVisited;
            this.trace = trace;
            this.solutionPath = solutionPath;
            this.maxDepth = maxDepth;
            this.maxStates = maxStates;
        }

        void record(int nodeId, int parentId, int depth, Direction move, StepKind kind, String hash, int stackSize) {
            if (trace.size() < MAX_TRACE_STEPS) {
                trace.add(new SearchStep(trace.size(), nodeId, parentId, depth, move, kind, hash, stackSize));
            }
        }
    }
}
