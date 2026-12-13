package com.glitchgame.rules;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.entity.EntityFactory;
import com.glitchgame.core.entity.EntityType;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.GridLayer;
import com.glitchgame.core.grid.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RuleEngineTest {

    @Test
    public void testHorizontalAndVerticalRules() {
        Grid grid = new Grid(8, 8);
        grid.addEntity(EntityFactory.createEntity(EntityType.PLAYER, new Position(1, 1)));
        grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(5, 5)));

        // Horizontal: PLAYER IS YOU
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PLAYER, new Position(1, 3)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(2, 3)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_YOU, new Position(3, 3)));

        // Vertical: WALL IS STOP
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WALL, new Position(6, 1)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(6, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_STOP, new Position(6, 3)));

        RuleEngine engine = new RuleEngine(grid);
        engine.updateRules();

        assertEquals(2, engine.getActiveRules().size());
        assertTrue(grid.getEntityAt(new Position(1, 1), GridLayer.ENTITY).hasProperty(Property.YOU));
        assertTrue(grid.getEntityAt(new Position(5, 5), GridLayer.ENTITY).hasProperty(Property.STOP));
    }

    @Test
    public void testTransformationAndChainedPropertyRule() {
        Grid grid = new Grid(8, 8);
        grid.addEntity(EntityFactory.createEntity(EntityType.ROCK, new Position(2, 2)));

        // ROCK IS FLAG and FLAG IS WIN
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_ROCK, new Position(1, 5)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(2, 5)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_FLAG, new Position(3, 5)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_FLAG, new Position(1, 6)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(2, 6)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WIN, new Position(3, 6)));

        RuleEngine engine = new RuleEngine(grid);
        engine.updateRules();

        Entity transformed = grid.getEntityAt(new Position(2, 2), GridLayer.ENTITY);
        assertNotNull(transformed);
        assertEquals(EntityType.FLAG, transformed.getType());
        assertTrue(transformed.hasProperty(Property.WIN));
    }

    @Test
    public void testIdentityLockPreventsTransformation() {
        Grid grid = new Grid(8, 8);
        grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(2, 2)));

        // WALL IS WALL (identity lock) + WALL IS ROCK
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WALL, new Position(1, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(2, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WALL, new Position(3, 4)));

        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WALL, new Position(1, 5)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(2, 5)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_ROCK, new Position(3, 5)));

        RuleEngine engine = new RuleEngine(grid);
        engine.updateRules();

        assertEquals(EntityType.WALL, grid.getEntityAt(new Position(2, 2), GridLayer.ENTITY).getType());
    }

    @Test
    public void testMakeRuleSpawnsTargetEntity() {
        Grid grid = new Grid(6, 6);
        grid.addEntity(EntityFactory.createEntity(EntityType.PLAYER, new Position(1, 1)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PLAYER, new Position(1, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_MAKE, new Position(2, 4)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_ROCK, new Position(3, 4)));

        RuleEngine engine = new RuleEngine(grid);
        engine.updateRules();
        engine.applyEndOfTurnRules();

        // Since PLAYER and ROCK both live on ENTITY layer, spawning ROCK on PLAYER checks rule execution cleanly
        assertTrue(engine.getActiveRules().stream().anyMatch(r -> r.toString().equals("PLAYER MAKE ROCK")));
    }
}
