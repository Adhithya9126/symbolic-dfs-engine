package com.glitchgame.solver;

import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.solver.SearchTelemetry.SearchAlgorithm;
import com.glitchgame.solver.SearchTelemetry.SearchResult;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Asynchronous AI solver facade supporting DFS, BFS, and A* search.
 * Runs search calculations on a daemon thread to keep the JavaFX UI responsive.
 */
public class HintProvider {
    private final ExecutorService executor;
    private final BFSSolver bfsSolver;
    private final DFSTester dfsTester;
    private final AStarSolver aStarSolver;

    public HintProvider() {
        this.executor = Executors.newSingleThreadExecutor(r -> {
            Thread thread = new Thread(r, "AI-Search-Thread");
            thread.setDaemon(true);
            return thread;
        });
        this.bfsSolver = new BFSSolver();
        this.dfsTester = new DFSTester();
        this.aStarSolver = new AStarSolver();
    }

    public CompletableFuture<Direction> getNextHint(Grid grid) {
        Grid gridCopy = grid.deepCopy();
        return CompletableFuture.supplyAsync(() -> bfsSolver.getNextHint(gridCopy), executor);
    }

    public CompletableFuture<Boolean> isSolvable(Grid grid) {
        Grid gridCopy = grid.deepCopy();
        return CompletableFuture.supplyAsync(() -> bfsSolver.isSolvable(gridCopy), executor);
    }

    public CompletableFuture<BFSSolver.SearchResult> getSolution(Grid grid) {
        Grid gridCopy = grid.deepCopy();
        return CompletableFuture.supplyAsync(() -> bfsSolver.findSolution(gridCopy), executor);
    }

    public CompletableFuture<SearchResult> solveWith(Grid grid, SearchAlgorithm algorithm) {
        Grid gridCopy = grid.deepCopy();
        return CompletableFuture.supplyAsync(() -> switch (algorithm) {
            case DFS -> dfsTester.findSolutionWithTrace(gridCopy);
            case BFS -> bfsSolver.findSolutionDetailed(gridCopy);
            case A_STAR -> aStarSolver.findSolution(gridCopy);
        }, executor);
    }

    /**
     * Benchmarks DFS, BFS, and A* side by side on the given grid snapshot.
     */
    public CompletableFuture<List<SearchResult>> compareAlgorithms(Grid grid) {
        Grid copyDfs = grid.deepCopy();
        Grid copyBfs = grid.deepCopy();
        Grid copyAStar = grid.deepCopy();
        return CompletableFuture.supplyAsync(() -> List.of(
                dfsTester.findSolutionWithTrace(copyDfs),
                bfsSolver.findSolutionDetailed(copyBfs),
                aStarSolver.findSolution(copyAStar)
        ), executor);
    }

    public void shutdown() {
        executor.shutdownNow();
    }
}
