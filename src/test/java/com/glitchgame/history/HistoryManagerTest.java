package com.glitchgame.history;

import com.glitchgame.core.entity.EntityFactory;
import com.glitchgame.core.entity.EntityType;
import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.Position;
import com.glitchgame.movement.MoveCommand;
import com.glitchgame.movement.MovementSystem;
import com.glitchgame.rules.RuleEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HistoryManagerTest {

    @Test
    public void testUndoRedoAndBlockedMoves() {
        Grid grid = new Grid(6, 5);
        grid.addEntity(EntityFactory.createEntity(EntityType.PLAYER, new Position(1, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(0, 2)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PLAYER, new Position(0, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(1, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_YOU, new Position(2, 0)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WALL, new Position(3, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(4, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_STOP, new Position(5, 0)));

        RuleEngine engine = new RuleEngine(grid);
        engine.updateRules();
        MovementSystem movement = new MovementSystem(grid);
        HistoryManager history = new HistoryManager();

        // Walking into wall is a no-op and must not increment moveCount or history
        history.executeCommand(new MoveCommand(grid, Direction.LEFT, movement, engine));
        assertEquals(0, grid.getMoveCount());
        assertFalse(history.canUndo());

        // Valid move
        history.executeCommand(new MoveCommand(grid, Direction.RIGHT, movement, engine));
        assertEquals(1, grid.getMoveCount());
        assertEquals(new Position(2, 2), grid.getEntitiesOfType(EntityType.PLAYER).get(0).getPosition());
        assertTrue(history.canUndo());

        // Undo
        assertTrue(history.undo());
        assertEquals(0, grid.getMoveCount());
        assertEquals(new Position(1, 2), grid.getEntitiesOfType(EntityType.PLAYER).get(0).getPosition());
        assertTrue(history.canRedo());

        // Redo
        assertTrue(history.redo());
        assertEquals(1, grid.getMoveCount());
        assertEquals(new Position(2, 2), grid.getEntitiesOfType(EntityType.PLAYER).get(0).getPosition());
    }
}
