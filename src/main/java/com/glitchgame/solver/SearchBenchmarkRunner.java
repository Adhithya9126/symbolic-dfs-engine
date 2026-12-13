package com.glitchgame.solver;

import com.glitchgame.core.grid.Grid;
import com.glitchgame.level.LevelData;
import com.glitchgame.level.LevelLoader;
import com.glitchgame.level.LevelManager;
import com.glitchgame.rules.RuleEngine;
import com.glitchgame.solver.SearchTelemetry.SearchResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Benchmarks DFS, BFS, and A* solvers across all campaign sectors.
 * Useful for comparing search optimality, state-space expansion, and pruning behavior.
 */
public final class SearchBenchmarkRunner {

    public record SectorBenchmark(
            int levelNumber,
            String levelName,
            String conceptTag,
            SearchResult dfs,
            SearchResult bfs,
            SearchResult aStar
    ) {
        public double aStarSpeedupVsBfs() {
            if (aStar.statesExplored() <= 0) {
                return 0.0;
            }
            return (double) bfs.statesExplored() / aStar.statesExplored();
        }
    }

    public List<SectorBenchmark> runAllCampaignBenchmarks() {
        LevelLoader loader = new LevelLoader();
        DFSTester dfs = new DFSTester();
        BFSSolver bfs = new BFSSolver();
        AStarSolver aStar = new AStarSolver();

        List<SectorBenchmark> results = new ArrayList<>();
        for (int lvl = 1; lvl <= LevelManager.TOTAL_LEVELS; lvl++) {
            LevelData data = loader.loadLevel(lvl);
            if (data == null || !data.isValid()) {
                continue;
            }
            Grid grid = loader.createGridFromLevel(data);
            new RuleEngine(grid).updateRules();

            results.add(new SectorBenchmark(
                    lvl,
                    data.name(),
                    data.effectiveConceptTag(),
                    dfs.findSolutionWithTrace(grid),
                    bfs.findSolutionDetailed(grid),
                    aStar.findSolution(grid)
            ));
        }
        return results;
    }

    public static String formatMarkdownTable(List<SectorBenchmark> benchmarks) {
        StringBuilder sb = new StringBuilder();
        sb.append("| Sector | Name | BFS (Moves / States) | A* (Moves / States) | DFS (Moves / States) | A* Speedup |\n");
        sb.append("|---|---|---|---|---|---|\n");
        for (SectorBenchmark b : benchmarks) {
            sb.append(String.format("| %02d | %s | %d / %d | %d / %d | %d / %d | %.1fx |\n",
                    b.levelNumber(),
                    b.levelName(),
                    b.bfs().solutionLength(), b.bfs().statesExplored(),
                    b.aStar().solutionLength(), b.aStar().statesExplored(),
                    b.dfs().solutionLength(), b.dfs().statesExplored(),
                    b.aStarSpeedupVsBfs()));
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        SearchBenchmarkRunner runner = new SearchBenchmarkRunner();
        List<SectorBenchmark> benchmarks = runner.runAllCampaignBenchmarks();
        System.out.println(formatMarkdownTable(benchmarks));
    }
}
