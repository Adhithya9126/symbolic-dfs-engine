package com.glitchgame.solver;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.rules.Property;
import com.glitchgame.solver.SearchTelemetry.SearchAlgorithm;
import com.glitchgame.solver.SearchTelemetry.SearchResult;
import com.glitchgame.solver.SearchTelemetry.SearchStep;
import com.glitchgame.solver.SearchTelemetry.StepKind;

import java.util.*;

/**
 * Informed A* Search solver using an admissible Manhattan distance heuristic
 * from controlled (YOU) entities to the nearest WIN entity.
 */
public class AStarSolver {
    private static final int DEFAULT_MAX_STATES = 60000;
    private static final int DEFAULT_MAX_DEPTH = 100;
    private static final int MAX_TRACE_STEPS = 500;

    public SearchResult findSolution(Grid initialGrid) {
        return findSolution(initialGrid, DEFAULT_MAX_DEPTH, DEFAULT_MAX_STATES);
    }

    public SearchResult findSolution(Grid initialGrid, int maxDepth, int maxStates) {
        long startNs = System.nanoTime();
        PriorityQueue<AStarNode> open = new PriorityQueue<>(
                Comparator.comparingInt(AStarNode::fScore)
                        .thenComparingInt(AStarNode::hScore)
                        .thenComparingInt(AStarNode::nodeId));
        Map<String, Integer> bestCost = new HashMap<>();
        List<SearchStep> trace = new ArrayList<>();

        Grid startCopy = initialGrid.deepCopy();
        String startHash = startCopy.generateHash();
        int startH = computeHeuristic(startCopy);
        bestCost.put(startHash, 0);
        open.add(new AStarNode(0, -1, null, startCopy, Collections.emptyList(), startHash, 0, startH));

        int statesExplored = 0;
        int cyclesPruned = 0;
        int deadEndsPruned = 0;
        int maxDepthReached = 0;
        int maxFrontierSize = 1;
        int nextNodeId = 1;

        while (!open.isEmpty() && statesExplored < maxStates) {
            maxFrontierSize = Math.max(maxFrontierSize, open.size());
            AStarNode current = open.poll();

            Integer recordedBest = bestCost.get(current.hash);
            if (recordedBest != null && current.gScore > recordedBest) {
                continue;
            }

            statesExplored++;
            maxDepthReached = Math.max(maxDepthReached, current.gScore);

            if (current.grid.isVictoryConditionMet()) {
                recordStep(trace, current.nodeId, current.parentId, current.gScore, current.moveFromParent,
                        StepKind.GOAL_FOUND, current.hash, open.size());
                long elapsedMs = Math.max(1, (System.nanoTime() - startNs) / 1_000_000L);
                return new SearchResult(
                        SearchAlgorithm.A_STAR, true, current.path, statesExplored,
                        cyclesPruned, deadEndsPruned, maxDepthReached, maxFrontierSize, elapsedMs, List.copyOf(trace));
            }

            if (current.gScore >= maxDepth) {
                recordStep(trace, current.nodeId, current.parentId, current.gScore, current.moveFromParent,
                        StepKind.PRUNE_DEPTH, current.hash, open.size());
                continue;
            }

            recordStep(trace, current.nodeId, current.parentId, current.gScore, current.moveFromParent,
                    StepKind.EXPAND, current.hash, open.size());

            for (Direction dir : Direction.values()) {
                Grid nextGrid = current.grid.deepCopy();
                if (!nextGrid.tryMove(dir)) {
                    continue;
                }

                String nextHash = nextGrid.generateHash();
                int nextG = current.gScore + 1;
                int childId = nextNodeId++;

                Integer prevBest = bestCost.get(nextHash);
                if (prevBest != null && prevBest <= nextG) {
                    cyclesPruned++;
                    recordStep(trace, childId, current.nodeId, nextG, dir, StepKind.PRUNE_CYCLE, nextHash, open.size());
                    continue;
                }

                if (!nextGrid.isVictoryConditionMet()
                        && (nextGrid.isDefeatConditionMet() || !nextGrid.hasControllableEntities())) {
                    deadEndsPruned++;
                    recordStep(trace, childId, current.nodeId, nextG, dir, StepKind.PRUNE_DEFEAT, nextHash, open.size());
                    continue;
                }

                bestCost.put(nextHash, nextG);
                int h = computeHeuristic(nextGrid);
                List<Direction> newPath = new ArrayList<>(current.path.size() + 1);
                newPath.addAll(current.path);
                newPath.add(dir);
                open.add(new AStarNode(childId, current.nodeId, dir, nextGrid, newPath, nextHash, nextG, h));
            }
        }

        long elapsedMs = Math.max(1, (System.nanoTime() - startNs) / 1_000_000L);
        return new SearchResult(
                SearchAlgorithm.A_STAR, false, Collections.emptyList(), statesExplored,
                cyclesPruned, deadEndsPruned, maxDepthReached, maxFrontierSize, elapsedMs, List.copyOf(trace));
    }

    /**
     * Admissible Manhattan heuristic: minimum distance between any YOU entity
     * and any WIN entity (or any entity whose type appears in an incomplete "X IS _" rule
     * that could transmute it into a WIN entity).
     */
    private int computeHeuristic(Grid grid) {
        List<Entity> yous = grid.getEntitiesWithProperty(Property.YOU);
        List<Entity> targets = new ArrayList<>(grid.getEntitiesWithProperty(Property.WIN));

        // Include entities of types appearing in partial "X IS _" patterns (e.g., ROCK IS [FLAG])
        for (com.glitchgame.core.entity.TextBlock tb : grid.getAllTextBlocks()) {
            if (!tb.isSubject()) continue;
            for (Direction dir : new Direction[]{Direction.RIGHT, Direction.DOWN}) {
                com.glitchgame.core.grid.Position p2 = tb.getPosition().move(dir);
                com.glitchgame.core.grid.Position p3 = p2.move(dir);
                if (!grid.isValidPosition(p3)) continue;
                Entity mid = grid.getEntityAt(p2, com.glitchgame.core.grid.GridLayer.TEXT);
                if (mid instanceof com.glitchgame.core.entity.TextBlock midTb
                        && midTb.getText().equals("IS")
                        && grid.getEntityAt(p3, com.glitchgame.core.grid.GridLayer.TEXT) == null) {
                    try {
                        com.glitchgame.core.entity.EntityType t =
                                com.glitchgame.core.entity.EntityType.valueOf(tb.getText());
                        targets.addAll(grid.getEntitiesOfType(t));
                    } catch (IllegalArgumentException ignored) {}
                }
            }
        }

        if (yous.isEmpty() || targets.isEmpty()) {
            return 0;
        }
        int minDist = Integer.MAX_VALUE;
        for (Entity you : yous) {
            for (Entity target : targets) {
                minDist = Math.min(minDist, you.getPosition().distanceTo(target.getPosition()));
            }
        }
        return minDist == Integer.MAX_VALUE ? 0 : minDist;
    }

    private void recordStep(List<SearchStep> trace, int nodeId, int parentId, int depth,
                            Direction move, StepKind kind, String hash, int frontierSize) {
        if (trace.size() < MAX_TRACE_STEPS) {
            trace.add(new SearchStep(trace.size(), nodeId, parentId, depth, move, kind, hash, frontierSize));
        }
    }

    private record AStarNode(int nodeId, int parentId, Direction moveFromParent, Grid grid,
                             List<Direction> path, String hash, int gScore, int hScore) {
        int fScore() {
            return gScore + hScore;
        }
    }
}
