package com.glitchgame.movement;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.GridChangeEvent;
import com.glitchgame.core.grid.GridChangeType;
import com.glitchgame.core.grid.Position;
import com.glitchgame.rules.Property;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Coordinates entity movement logic.
 * Handles multi-entity control (multiple YOU entities) and atomic chain pushing.
 */
public class MovementSystem {
    private final Grid grid;
    private final CollisionResolver collisionResolver;

    public MovementSystem(Grid grid) {
        this.grid = grid;
        this.collisionResolver = new CollisionResolver(grid);
    }

    /**
     * Processes a move in the given direction.
     * Moves all unblocked entities with the YOU property atomically.
     *
     * @param direction the direction to move
     * @return true if any entity moved
     */
    public boolean processMove(Direction direction) {
        List<Entity> youEntities = grid.getEntitiesWithProperty(Property.YOU);
        if (youEntities.isEmpty()) {
            return false;
        }

        Map<Entity, Position> plannedMoves = new LinkedHashMap<>();

        for (Entity entity : youEntities) {
            if (plannedMoves.containsKey(entity)) {
                continue; // Already pushed as part of another YOU entity's move
            }

            Position targetPos = entity.getPosition().move(direction);
            CollisionResolver.MoveResult result = collisionResolver.canMove(entity, targetPos, direction);

            if (!result.canMove()) {
                continue; // Other YOU entities may still be able to move
            }

            plannedMoves.put(entity, targetPos);

            if (result.entitiesToPush() != null) {
                for (Entity pushedEntity : result.entitiesToPush()) {
                    plannedMoves.putIfAbsent(pushedEntity, pushedEntity.getPosition().move(direction));
                }
            }
        }

        if (plannedMoves.isEmpty()) {
            return false;
        }

        executeAtomicMoves(plannedMoves);
        handlePostMovementInteractions();
        return true;
    }

    /**
     * Removes all moving entities from source cells first, then places them at destinations,
     * preventing chain-push overwrites.
     */
    private void executeAtomicMoves(Map<Entity, Position> plannedMoves) {
        for (Entity entity : plannedMoves.keySet()) {
            grid.removeEntity(entity);
        }
        for (Map.Entry<Entity, Position> entry : plannedMoves.entrySet()) {
            Entity entity = entry.getKey();
            entity.setPosition(entry.getValue());
            grid.addEntity(entity);
            grid.notifyObservers(new GridChangeEvent(GridChangeType.ENTITY_MOVED, entity));
        }
    }

    private void handlePostMovementInteractions() {
        Set<Position> occupiedPositions = new HashSet<>();
        for (Entity entity : grid.getAllEntities()) {
            occupiedPositions.add(entity.getPosition());
        }

        for (Position pos : occupiedPositions) {
            collisionResolver.handleOpenShutInteractions(pos);
            collisionResolver.handleSinkInteractions(pos);
            collisionResolver.handleHotMeltInteractions(pos);
            collisionResolver.handleWeakInteractions(pos);
        }
    }

    /**
     * Tries to move a single entity in a direction.
     *
     * @param entity    the entity to move
     * @param direction the direction
     * @return true if movement was successful
     */
    public boolean tryMoveEntity(Entity entity, Direction direction) {
        Position targetPos = entity.getPosition().move(direction);
        CollisionResolver.MoveResult result = collisionResolver.canMove(entity, targetPos, direction);

        if (!result.canMove()) {
            return false;
        }

        Map<Entity, Position> plannedMoves = new LinkedHashMap<>();
        plannedMoves.put(entity, targetPos);
        if (result.entitiesToPush() != null) {
            for (Entity pushedEntity : result.entitiesToPush()) {
                plannedMoves.putIfAbsent(pushedEntity, pushedEntity.getPosition().move(direction));
            }
        }

        executeAtomicMoves(plannedMoves);
        handlePostMovementInteractions();
        return true;
    }
}
