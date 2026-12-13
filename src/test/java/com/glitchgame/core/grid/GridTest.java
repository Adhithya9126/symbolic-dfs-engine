package com.glitchgame.core.grid;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.entity.EntityType;
import com.glitchgame.core.entity.GameEntity;
import com.glitchgame.core.entity.TextBlock;
import com.glitchgame.rules.TextType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GridTest {

    @Test
    public void testGridInitialization() {
        Grid grid = new Grid(10, 10);
        assertEquals(10, grid.getWidth());
        assertEquals(10, grid.getHeight());
        assertEquals(0, grid.getAllEntities().size());
    }

    @Test
    public void testAddEntity() {
        Grid grid = new Grid(10, 10);
        Position pos = new Position(5, 5);
        Entity entity = new GameEntity(EntityType.WALL, pos);

        grid.addEntity(entity);

        assertEquals(1, grid.getAllEntities().size());
        assertEquals(entity, grid.getEntityAt(pos, GridLayer.ENTITY));
    }

    @Test
    public void testMoveEntity() {
        Grid grid = new Grid(10, 10);
        Position startPos = new Position(0, 0);
        Position endPos = new Position(1, 0);
        Entity entity = new GameEntity(EntityType.PLAYER, startPos);

        grid.addEntity(entity);
        grid.moveEntity(entity, endPos);

        assertNull(grid.getEntityAt(startPos, GridLayer.ENTITY));
        assertEquals(entity, grid.getEntityAt(endPos, GridLayer.ENTITY));
        assertEquals(endPos, entity.getPosition());
    }

    @Test
    public void testBoundaries() {
        Grid grid = new Grid(5, 5);
        assertTrue(grid.isValidPosition(new Position(0, 0)));
        assertTrue(grid.isValidPosition(new Position(4, 4)));
        assertFalse(grid.isValidPosition(new Position(-1, 0)));
        assertFalse(grid.isValidPosition(new Position(0, 5)));
    }

    @Test
    public void testGenerateHashDistinguishesEmptyFromPlayer() {
        Grid emptyGrid = new Grid(4, 4);
        Grid playerGrid = new Grid(4, 4);
        playerGrid.addEntity(new GameEntity(EntityType.PLAYER, new Position(1, 1)));

        assertNotEquals(emptyGrid.generateHash(), playerGrid.generateHash(),
                "Empty cell (-1) and PLAYER (ordinal 0) must not collide in state hash");
    }

    @Test
    public void testMultiLayerAndDeepCopy() {
        Grid grid = new Grid(5, 5);
        Position p = new Position(2, 2);
        grid.addEntity(new GameEntity(EntityType.FLAG, p));
        grid.addEntity(new TextBlock(p, "FLAG", TextType.SUBJECT));

        assertEquals(2, grid.getEntitiesAt(p).size());

        Grid copy = grid.deepCopy();
        copy.moveEntity(copy.getEntityAt(p, GridLayer.ENTITY), new Position(3, 2));

        assertNotNull(grid.getEntityAt(p, GridLayer.ENTITY));
        assertNull(copy.getEntityAt(p, GridLayer.ENTITY));
    }
}
