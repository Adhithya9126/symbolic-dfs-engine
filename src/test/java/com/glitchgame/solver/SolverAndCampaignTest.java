package com.glitchgame.solver;

import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.level.LevelData;
import com.glitchgame.level.LevelLoader;
import com.glitchgame.level.LevelManager;
import com.glitchgame.rules.RuleEngine;
import com.glitchgame.solver.SearchTelemetry.SearchResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SolverAndCampaignTest {

    @Test
    public void testAllCampaignLevelsAreSolvableAndReplayable() {
        LevelLoader loader = new LevelLoader();
        BFSSolver bfs = new BFSSolver();
        DFSTester dfs = new DFSTester();
        AStarSolver aStar = new AStarSolver();

        for (int lvl = 1; lvl <= LevelManager.TOTAL_LEVELS; lvl++) {
            LevelData data = loader.loadLevel(lvl);
            assertNotNull(data, "Level " + lvl + " JSON must load");
            assertTrue(data.isValid(), "Level " + lvl + " must be valid");

            Grid grid = loader.createGridFromLevel(data);
            new RuleEngine(grid).updateRules();

            SearchResult bfsRes = bfs.findSolutionDetailed(grid);
            assertTrue(bfsRes.solvable(), "BFS must solve level " + lvl + " (" + data.name() + ")");
            assertFalse(bfsRes.solution().isEmpty(), "Level " + lvl + " solution must be non-empty");
            assertFalse(bfsRes.trace().isEmpty(), "BFS trace must be recorded");

            Grid replay = grid.deepCopy();
            for (Direction dir : bfsRes.solution()) {
                assertTrue(replay.tryMove(dir), "Move " + dir + " failed on level " + lvl);
            }
            assertTrue(replay.isVictoryConditionMet(), "Replaying BFS path must win level " + lvl);

            SearchResult aStarRes = aStar.findSolution(grid);
            assertTrue(aStarRes.solvable(), "A* must solve level " + lvl);

            SearchResult dfsRes = dfs.findSolutionWithTrace(grid);
            assertTrue(dfsRes.solvable(), "DFS must validate level " + lvl + " as solvable");
            assertFalse(dfsRes.trace().isEmpty(), "DFS trace must be recorded");

            System.out.printf("Level %02d (%s): BFS=%d moves (%d states) | A*=%d moves (%d states) | DFS=%d moves (%d states)%n",
                    lvl, data.name(),
                    bfsRes.solutionLength(), bfsRes.statesExplored(),
                    aStarRes.solutionLength(), aStarRes.statesExplored(),
                    dfsRes.solutionLength(), dfsRes.statesExplored());

            assertEquals(bfsRes.solutionLength(), aStarRes.solutionLength(),
                    "A* optimal length must match BFS on level " + lvl);
        }
    }
}
