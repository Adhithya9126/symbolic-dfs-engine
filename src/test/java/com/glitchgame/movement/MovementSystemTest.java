package com.glitchgame.movement;

import com.glitchgame.core.entity.EntityFactory;
import com.glitchgame.core.entity.EntityType;
import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.GridLayer;
import com.glitchgame.core.grid.Position;
import com.glitchgame.rules.RuleEngine;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MovementSystemTest {

    @Test
    public void testChainedPushPreservesAllEntities() {
        Grid grid = new Grid(8, 5);
        grid.addEntity(EntityFactory.createEntity(EntityType.PLAYER, new Position(1, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.ROCK, new Position(2, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.ROCK, new Position(3, 2)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PLAYER, new Position(1, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(2, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_YOU, new Position(3, 0)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_ROCK, new Position(1, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(2, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PUSH, new Position(3, 4)));

        RuleEngine engine = new RuleEngine(grid);
        engine.updateRules();

        MovementSystem movement = new MovementSystem(grid);
        assertTrue(movement.processMove(Direction.RIGHT));

        assertEquals(EntityType.PLAYER, grid.getEntityAt(new Position(2, 2), GridLayer.ENTITY).getType());
        assertEquals(EntityType.ROCK, grid.getEntityAt(new Position(3, 2), GridLayer.ENTITY).getType());
        assertEquals(EntityType.ROCK, grid.getEntityAt(new Position(4, 2), GridLayer.ENTITY).getType());
    }

    @Test
    public void testSinkInteractionDestroysBoth() {
        Grid grid = new Grid(8, 5);
        grid.addEntity(EntityFactory.createEntity(EntityType.PLAYER, new Position(1, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.ROCK, new Position(2, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.WATER, new Position(3, 2)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PLAYER, new Position(0, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(1, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_YOU, new Position(2, 0)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_ROCK, new Position(3, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(4, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PUSH, new Position(5, 0)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WATER, new Position(0, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(1, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_SINK, new Position(2, 4)));

        RuleEngine engine = new RuleEngine(grid);
        engine.updateRules();

        MovementSystem movement = new MovementSystem(grid);
        assertTrue(movement.processMove(Direction.RIGHT));

        assertEquals(EntityType.PLAYER, grid.getEntityAt(new Position(2, 2), GridLayer.ENTITY).getType());
        assertNull(grid.getEntityAt(new Position(3, 2), GridLayer.ENTITY),
                "ROCK pushed into SINK WATER should annihilate both");
    }

    @Test
    public void testOpenKeyUnlocksShutDoor() {
        Grid grid = new Grid(8, 5);
        grid.addEntity(EntityFactory.createEntity(EntityType.PLAYER, new Position(1, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.KEY, new Position(2, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.DOOR, new Position(3, 2)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PLAYER, new Position(0, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(1, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_YOU, new Position(2, 0)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_KEY, new Position(3, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(4, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PUSH, new Position(5, 0)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_KEY, new Position(0, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(1, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_OPEN, new Position(2, 4)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_DOOR, new Position(3, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(4, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_SHUT, new Position(5, 4)));

        RuleEngine engine = new RuleEngine(grid);
        engine.updateRules();

        MovementSystem movement = new MovementSystem(grid);
        assertTrue(movement.processMove(Direction.RIGHT));

        assertNull(grid.getEntityAt(new Position(3, 2), GridLayer.ENTITY),
                "OPEN KEY pushed into SHUT DOOR must unlock and consume both");
    }

    @Test
    public void testMultiYouMovesIndependentlyWhenOneIsBlocked() {
        Grid grid = new Grid(6, 5);
        grid.addEntity(EntityFactory.createEntity(EntityType.PLAYER, new Position(4, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(5, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.ROCK, new Position(1, 2)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PLAYER, new Position(0, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(1, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_YOU, new Position(2, 0)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_ROCK, new Position(3, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(4, 0)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_YOU, new Position(5, 0)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WALL, new Position(0, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(1, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_STOP, new Position(2, 4)));

        RuleEngine engine = new RuleEngine(grid);
        engine.updateRules();

        MovementSystem movement = new MovementSystem(grid);
        assertTrue(movement.processMove(Direction.RIGHT));

        assertEquals(new Position(4, 2), grid.getEntitiesOfType(EntityType.PLAYER).get(0).getPosition());
        assertEquals(new Position(2, 2), grid.getEntitiesOfType(EntityType.ROCK).get(0).getPosition());
    }
}
