package com.glitchgame.movement;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.GridLayer;
import com.glitchgame.core.grid.Position;
import com.glitchgame.rules.Property;
import com.glitchgame.rules.RuleEngine;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles collision detection and resolution across ENTITY and TEXT layers.
 * Supports STOP, PUSH (chained & multi-layer), SINK, HOT/MELT, OPEN/SHUT, FLOAT, and WEAK.
 */
public class CollisionResolver {
    private final Grid grid;

    public CollisionResolver(Grid grid) {
        this.grid = grid;
    }

    /**
     * Checks if an entity can move to a target position.
     *
     * @param entity    the entity attempting to move
     * @param targetPos the target position
     * @param direction the direction of movement
     * @return movement result with push chain if applicable
     */
    public MoveResult canMove(Entity entity, Position targetPos, Direction direction) {
        if (!grid.isValidPosition(targetPos)) {
            return new MoveResult(false, null);
        }

        List<Entity> targetEntities = grid.getEntitiesAt(targetPos, GridLayer.ENTITY);
        List<Entity> targetTexts = grid.getEntitiesAt(targetPos, GridLayer.TEXT);

        if (targetEntities.isEmpty() && targetTexts.isEmpty()) {
            return new MoveResult(true, null);
        }

        List<Entity> allToPush = new ArrayList<>();

        for (Entity targetEntity : targetEntities) {
            MoveResult entityResult = checkEntityCollision(entity, targetEntity, targetPos, direction);
            if (!entityResult.canMove()) {
                return new MoveResult(false, null);
            }
            if (entityResult.entitiesToPush() != null) {
                for (Entity pushed : entityResult.entitiesToPush()) {
                    if (!allToPush.contains(pushed)) {
                        allToPush.add(pushed);
                    }
                }
            }
        }

        for (Entity targetText : targetTexts) {
            MoveResult textResult = checkEntityCollision(entity, targetText, targetPos, direction);
            if (!textResult.canMove()) {
                return new MoveResult(false, null);
            }
            if (textResult.entitiesToPush() != null) {
                for (Entity pushed : textResult.entitiesToPush()) {
                    if (!allToPush.contains(pushed)) {
                        allToPush.add(pushed);
                    }
                }
            }
        }

        return new MoveResult(true, allToPush.isEmpty() ? null : allToPush);
    }

    private MoveResult checkEntityCollision(Entity mover, Entity blocker, Position targetPos, Direction direction) {
        // OPEN unlocks SHUT
        if (blocker.hasProperty(Property.SHUT) && mover.hasProperty(Property.OPEN)) {
            return new MoveResult(true, null);
        }

        // PUSH takes precedence over STOP if both apply, otherwise STOP or SHUT blocks
        if (blocker.hasProperty(Property.PUSH)) {
            Position pushPos = targetPos.move(direction);
            MoveResult pushResult = canMove(blocker, pushPos, direction);

            if (pushResult.canMove()) {
                List<Entity> chain = new ArrayList<>();
                chain.add(blocker);
                if (pushResult.entitiesToPush() != null) {
                    chain.addAll(pushResult.entitiesToPush());
                }
                return new MoveResult(true, chain);
            }
            return new MoveResult(false, null);
        }

        if (blocker.hasProperty(Property.STOP) || blocker.hasProperty(Property.SHUT)) {
            return new MoveResult(false, null);
        }

        return new MoveResult(true, null);
    }

    /**
     * Resolves OPEN + SHUT interactions at a position: consumes one OPEN and one SHUT entity.
     */
    public void handleOpenShutInteractions(Position pos) {
        List<Entity> entities = grid.getEntitiesAt(pos);
        Entity openEntity = entities.stream().filter(e -> e.hasProperty(Property.OPEN)).findFirst().orElse(null);
        Entity shutEntity = entities.stream().filter(e -> e.hasProperty(Property.SHUT)).findFirst().orElse(null);

        if (openEntity != null && shutEntity != null && !openEntity.equals(shutEntity)) {
            destroyEntity(openEntity);
            destroyEntity(shutEntity);
        }
    }

    /**
     * Checks for and handles SINK interactions (respecting FLOAT).
     */
    public void handleSinkInteractions(Position pos) {
        List<Entity> entities = grid.getEntitiesAt(pos);
        if (entities.size() <= 1) {
            return;
        }

        // Non-floating entities interact on ground plane; floating entities interact with floating entities
        boolean hasGroundSink = entities.stream()
                .anyMatch(e -> e.hasProperty(Property.SINK) && !e.hasProperty(Property.FLOAT));
        List<Entity> groundEntities = entities.stream()
                .filter(e -> !e.hasProperty(Property.FLOAT))
                .toList();

        if (hasGroundSink && groundEntities.size() > 1) {
            groundEntities.forEach(this::destroyEntity);
        }

        boolean hasFloatSink = entities.stream()
                .anyMatch(e -> e.hasProperty(Property.SINK) && e.hasProperty(Property.FLOAT));
        List<Entity> floatEntities = entities.stream()
                .filter(e -> e.hasProperty(Property.FLOAT))
                .toList();

        if (hasFloatSink && floatEntities.size() > 1) {
            floatEntities.forEach(this::destroyEntity);
        }
    }

    /**
     * Checks for and handles HOT/MELT interactions (respecting FLOAT plane separation).
     */
    public void handleHotMeltInteractions(Position pos) {
        List<Entity> entities = grid.getEntitiesAt(pos);

        boolean hasGroundHot = entities.stream().anyMatch(e -> e.hasProperty(Property.HOT) && !e.hasProperty(Property.FLOAT));
        if (hasGroundHot) {
            entities.stream()
                    .filter(e -> e.hasProperty(Property.MELT) && !e.hasProperty(Property.FLOAT))
                    .forEach(this::destroyEntity);
        }

        boolean hasFloatHot = entities.stream().anyMatch(e -> e.hasProperty(Property.HOT) && e.hasProperty(Property.FLOAT));
        if (hasFloatHot) {
            entities.stream()
                    .filter(e -> e.hasProperty(Property.MELT) && e.hasProperty(Property.FLOAT))
                    .forEach(this::destroyEntity);
        }
    }

    /**
     * Checks for WEAK interactions: destroys WEAK entity if sharing a tile with another entity.
     */
    public void handleWeakInteractions(Position pos) {
        List<Entity> entities = grid.getEntitiesAt(pos);
        if (entities.size() <= 1) {
            return;
        }
        entities.stream()
                .filter(e -> e.hasProperty(Property.WEAK))
                .forEach(this::destroyEntity);
    }

    private void destroyEntity(Entity entity) {
        grid.removeEntity(entity);
        RuleEngine.spawnHasDrops(grid, entity);
    }

    /**
     * Record representing a movement result.
     */
    public record MoveResult(boolean canMove, List<Entity> entitiesToPush) {
    }
}
