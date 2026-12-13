package com.glitchgame.solver;

import com.glitchgame.core.entity.EntityFactory;
import com.glitchgame.core.entity.EntityType;
import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.Position;
import com.glitchgame.rules.RuleEngine;
import com.glitchgame.solver.SearchTelemetry.SearchAlgorithm;
import com.glitchgame.solver.SearchTelemetry.SearchResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class SolverEdgeCasesTest {

    private Grid createUnsolvableWalledGrid() {
        Grid grid = new Grid(6, 5);
        for (int x = 0; x < 6; x++) {
            grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(x, 0)));
            grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(x, 4)));
        }
        for (int y = 1; y < 4; y++) {
            grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(0, y)));
            grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(3, y)));
            grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(5, y)));
        }
        grid.addEntity(EntityFactory.createEntity(EntityType.PLAYER, new Position(1, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.FLAG, new Position(4, 2)));

        // Rules embedded out of reach inside walls? Place rules on a 6x6? No, rules at y=0?
        // Actually text blocks can be in row 0? Let's place static rules in corner with LAVA hazard
        grid.addEntity(EntityFactory.createEntity(EntityType.LAVA, new Position(2, 2)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PLAYER, new Position(0, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(1, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_YOU, new Position(2, 0)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WALL, new Position(3, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(4, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_STOP, new Position(5, 0)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_FLAG, new Position(0, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(1, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WIN, new Position(2, 4)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_LAVA, new Position(3, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(4, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_DEFEAT, new Position(5, 4)));

        new RuleEngine(grid).updateRules();
        return grid;
    }

    @Test
    public void testUnsolvableStateTriggersCycleAndDefeatPruning() {
        Grid grid = createUnsolvableWalledGrid();

        SearchResult bfsRes = new BFSSolver().findSolutionDetailed(grid);
        assertFalse(bfsRes.solvable());
        assertTrue(bfsRes.solution().isEmpty());
        assertTrue(bfsRes.cyclesPruned() > 0, "BFS must prune repeated states");
        assertTrue(bfsRes.deadEndsPruned() > 0, "BFS must prune LAVA defeat dead-ends");

        SearchResult aStarRes = new AStarSolver().findSolution(grid);
        assertFalse(aStarRes.solvable());
        assertTrue(aStarRes.deadEndsPruned() > 0, "A* must prune LAVA defeat dead-ends");

        DFSTester dfs = new DFSTester();
        DFSTester.ValidationResult validation = dfs.validateLevel(grid);
        assertFalse(validation.solvable());
        assertTrue(validation.message().contains("unsolvable"));
    }

    @Test
    public void testHintProviderReturnsOptimalHintAndComparesAllAlgorithms() throws Exception {
        Grid grid = new Grid(6, 5);
        grid.addEntity(EntityFactory.createEntity(EntityType.PLAYER, new Position(1, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.FLAG, new Position(4, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PLAYER, new Position(0, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(1, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_YOU, new Position(2, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_FLAG, new Position(0, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(1, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WIN, new Position(2, 4)));
        new RuleEngine(grid).updateRules();

        HintProvider provider = new HintProvider();
        try {
            Direction hint = provider.getNextHint(grid).get(5, TimeUnit.SECONDS);
            assertEquals(Direction.RIGHT, hint);

            List<SearchResult> compared = provider.compareAlgorithms(grid).get(5, TimeUnit.SECONDS);
            assertEquals(3, compared.size());
            assertEquals(SearchAlgorithm.DFS, compared.get(0).algorithm());
            assertEquals(SearchAlgorithm.BFS, compared.get(1).algorithm());
            assertEquals(SearchAlgorithm.A_STAR, compared.get(2).algorithm());
            assertTrue(compared.stream().allMatch(SearchResult::solvable));
            assertEquals(3, compared.get(1).solutionLength());
            assertEquals(3, compared.get(2).solutionLength());
        } finally {
            provider.shutdown();
        }
    }

    @Test
    public void testSearchBenchmarkRunnerProducesMarkdownReport() {
        SearchBenchmarkRunner runner = new SearchBenchmarkRunner();
        List<SearchBenchmarkRunner.SectorBenchmark> benchmarks = runner.runAllCampaignBenchmarks();
        assertEquals(8, benchmarks.size());
        String table = SearchBenchmarkRunner.formatMarkdownTable(benchmarks);
        assertTrue(table.contains("| 01 | Boot Sector |"));
        assertTrue(table.contains("| 08 | Mainframe Core |"));
    }
}
