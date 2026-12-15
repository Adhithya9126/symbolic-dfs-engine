package com.glitchgame.level;

import com.glitchgame.core.entity.EntityFactory;
import com.glitchgame.core.entity.EntityType;
import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.GridLayer;
import com.glitchgame.core.grid.Position;
import com.glitchgame.history.HistoryManager;
import com.glitchgame.movement.MoveCommand;
import com.glitchgame.movement.MovementSystem;
import com.glitchgame.rules.Property;
import com.glitchgame.rules.RuleEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LevelSystemTest {

    @Test
    public void testJsonExportSaveAndReloadRoundTrip(@TempDir Path tempDir) throws Exception {
        Grid grid = new Grid(8, 6);
        grid.addEntity(EntityFactory.createEntity(EntityType.PLAYER, new Position(1, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.FLAG, new Position(6, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(3, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PLAYER, new Position(1, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(2, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_YOU, new Position(3, 0)));

        LevelLoader loader = new LevelLoader();
        LevelData exported = loader.exportGridToLevelData(grid, 99, "RoundTrip", "Verify JSON save/load");
        assertTrue(exported.isValid());

        Path jsonFile = tempDir.resolve("custom_roundtrip.json");
        loader.saveLevel(exported, jsonFile);

        LevelData reloaded = loader.loadLevelFromFile(jsonFile);
        assertEquals("RoundTrip", reloaded.name());
        assertEquals(8, reloaded.width());
        assertEquals(6, reloaded.height());
        assertEquals(3, reloaded.entities().size());
        assertEquals(3, reloaded.textBlocks().size());

        Grid rebuilt = loader.createGridFromLevel(reloaded);
        assertEquals(EntityType.PLAYER, rebuilt.getEntityAt(new Position(1, 2), GridLayer.ENTITY).getType());
        assertEquals(EntityType.FLAG, rebuilt.getEntityAt(new Position(6, 4), GridLayer.ENTITY).getType());
    }

    @Test
    public void testLevelDataValidationRejectsInvalidInputs() {
        LevelData invalidDims = new LevelData(1, "Bad", "Bad", 0, 10, List.of(), List.of());
        assertFalse(invalidDims.isValid());

        LevelData outOfBounds = new LevelData(
                1, "OOB", "OOB", 5, 5,
                List.of(new LevelData.EntityData(EntityType.PLAYER, 5, 2)),
                List.of()
        );
        assertFalse(outOfBounds.isValid());
    }

    @Test
    public void testLevelManagerNavigationAndCatalog() {
        LevelManager manager = new LevelManager();
        assertEquals(1, manager.getCurrentLevel());
        assertFalse(manager.previousLevel());
        assertTrue(manager.nextLevel());
        assertEquals(2, manager.getCurrentLevel());
        assertTrue(manager.setLevel(LevelManager.TOTAL_LEVELS));
        assertTrue(manager.isLastLevel());
        assertFalse(manager.nextLevel());
        manager.reset();
        assertEquals(1, manager.getCurrentLevel());
        assertEquals(LevelManager.TOTAL_LEVELS, manager.loadAllLevels().size());
    }

    @Test
    public void testRuleBreakingMoveCommandAndUndoRestoresWallStop() {
        Grid grid = new Grid(8, 6);
        grid.addEntity(EntityFactory.createEntity(EntityType.PLAYER, new Position(3, 1)));
        grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(6, 2)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PLAYER, new Position(0, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(1, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_YOU, new Position(2, 0)));

        // WALL IS STOP at (2,2)-(4,2)
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WALL, new Position(2, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(3, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_STOP, new Position(4, 2)));

        RuleEngine engine = new RuleEngine(grid);
        engine.updateRules();
        MovementSystem movement = new MovementSystem(grid);
        HistoryManager history = new HistoryManager();

        assertTrue(grid.getEntityAt(new Position(6, 2), GridLayer.ENTITY).hasProperty(Property.STOP));

        // Move down once: pushes IS out of (3,2) to (3,3), breaking WALL IS STOP!
        history.executeCommand(new MoveCommand(grid, Direction.DOWN, movement, engine));
        assertFalse(grid.getEntityAt(new Position(6, 2), GridLayer.ENTITY).hasProperty(Property.STOP));

        // Undo restores WALL IS STOP
        assertTrue(history.undo());
        assertTrue(grid.getEntityAt(new Position(6, 2), GridLayer.ENTITY).hasProperty(Property.STOP));
    }
}
