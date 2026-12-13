package com.glitchgame.core.grid;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.entity.EntityType;
import com.glitchgame.core.entity.GameEntity;
import com.glitchgame.core.entity.TextBlock;
import com.glitchgame.rules.Property;
import com.glitchgame.rules.Rule;
import com.glitchgame.util.Observable;
import com.glitchgame.util.Observer;

import java.util.*;
import java.util.stream.Collectors;

/**
 * The game grid holding all entities across multiple layers (supporting multiple entities per cell/layer).
 * Implements Observer pattern to notify UI of changes.
 */
public class Grid implements Observable {
    private final int width;
    private final int height;
    private final Map<Position, Map<GridLayer, List<Entity>>> cells;
    private final List<Observer> observers;
    private Set<Rule> activeRules;
    private int moveCount;

    public Grid(int width, int height) {
        this.width = width;
        this.height = height;
        this.cells = new HashMap<>();
        this.observers = new ArrayList<>();
        this.activeRules = new LinkedHashSet<>();
        this.moveCount = 0;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getMoveCount() {
        return moveCount;
    }

    public void incrementMoveCount() {
        moveCount++;
    }

    public void setMoveCount(int count) {
        moveCount = count;
    }

    public boolean isValidPosition(Position pos) {
        return pos.x() >= 0 && pos.x() < width && pos.y() >= 0 && pos.y() < height;
    }

    /**
     * Adds an entity to its layer at its current position.
     */
    public void addEntity(Entity entity) {
        Position pos = entity.getPosition();
        GridLayer layer = entity.getLayer();

        List<Entity> list = cells.computeIfAbsent(pos, k -> new EnumMap<>(GridLayer.class))
                .computeIfAbsent(layer, k -> new ArrayList<>());
        list.add(entity);

        notifyObservers(new GridChangeEvent(GridChangeType.ENTITY_ADDED, entity));
    }

    /**
     * Removes an entity instance from the grid.
     */
    public void removeEntity(Entity entity) {
        Position pos = entity.getPosition();
        GridLayer layer = entity.getLayer();

        Map<GridLayer, List<Entity>> layerMap = cells.get(pos);
        if (layerMap != null) {
            List<Entity> list = layerMap.get(layer);
            if (list != null) {
                boolean removed = false;
                for (int i = 0; i < list.size(); i++) {
                    if (list.get(i) == entity) {
                        list.remove(i);
                        removed = true;
                        break;
                    }
                }
                if (!removed) {
                    list.remove(entity);
                }
                if (list.isEmpty()) {
                    layerMap.remove(layer);
                }
            }
            if (layerMap.isEmpty()) {
                cells.remove(pos);
            }
        }

        notifyObservers(new GridChangeEvent(GridChangeType.ENTITY_REMOVED, entity));
    }

    /**
     * Gets the top entity at a specific position and layer, or null.
     */
    public Entity getEntityAt(Position pos, GridLayer layer) {
        Map<GridLayer, List<Entity>> layerMap = cells.get(pos);
        if (layerMap == null) return null;
        List<Entity> list = layerMap.get(layer);
        return (list != null && !list.isEmpty()) ? list.get(list.size() - 1) : null;
    }

    /**
     * Gets all entities at a specific position and layer.
     */
    public List<Entity> getEntitiesAt(Position pos, GridLayer layer) {
        Map<GridLayer, List<Entity>> layerMap = cells.get(pos);
        if (layerMap == null) return Collections.emptyList();
        List<Entity> list = layerMap.get(layer);
        return list != null ? new ArrayList<>(list) : Collections.emptyList();
    }

    /**
     * Gets all entities at a specific position across all layers.
     */
    public List<Entity> getEntitiesAt(Position pos) {
        Map<GridLayer, List<Entity>> layerMap = cells.get(pos);
        if (layerMap == null) return Collections.emptyList();
        List<Entity> result = new ArrayList<>();
        for (List<Entity> list : layerMap.values()) {
            result.addAll(list);
        }
        return result;
    }

    public void moveEntity(Entity entity, Position newPos) {
        removeEntity(entity);
        entity.setPosition(newPos);
        addEntity(entity);
        notifyObservers(new GridChangeEvent(GridChangeType.ENTITY_MOVED, entity));
    }

    public List<Entity> getEntitiesOfType(EntityType type) {
        return cells.values().stream()
                .flatMap(layerMap -> layerMap.values().stream())
                .flatMap(List::stream)
                .filter(entity -> entity.getType() == type)
                .collect(Collectors.toList());
    }

    public List<Entity> getEntitiesWithProperty(Property property) {
        return cells.values().stream()
                .flatMap(layerMap -> layerMap.values().stream())
                .flatMap(List::stream)
                .filter(entity -> entity.hasProperty(property))
                .collect(Collectors.toList());
    }

    public List<TextBlock> getAllTextBlocks() {
        return cells.values().stream()
                .flatMap(layerMap -> layerMap.values().stream())
                .flatMap(List::stream)
                .filter(entity -> entity instanceof TextBlock)
                .map(entity -> (TextBlock) entity)
                .collect(Collectors.toList());
    }

    public List<Entity> getAllGameEntities() {
        return cells.values().stream()
                .flatMap(layerMap -> layerMap.values().stream())
                .flatMap(List::stream)
                .filter(entity -> entity instanceof GameEntity)
                .collect(Collectors.toList());
    }

    public List<Entity> getAllEntities() {
        return cells.values().stream()
                .flatMap(layerMap -> layerMap.values().stream())
                .flatMap(List::stream)
                .collect(Collectors.toList());
    }

    public void clearAllDynamicProperties() {
        getAllEntities().forEach(Entity::clearDynamicProperties);
    }

    public void setActiveRules(Set<Rule> rules) {
        this.activeRules = new LinkedHashSet<>(rules);
        notifyObservers(new GridChangeEvent(GridChangeType.RULES_UPDATED));
    }

    public Set<Rule> getActiveRules() {
        return new LinkedHashSet<>(activeRules);
    }

    public boolean isVictoryConditionMet() {
        List<Entity> youEntities = getEntitiesWithProperty(Property.YOU);
        List<Entity> winEntities = getEntitiesWithProperty(Property.WIN);

        for (Entity you : youEntities) {
            for (Entity win : winEntities) {
                if (you.getPosition().equals(win.getPosition())) {
                    notifyObservers(new GridChangeEvent(GridChangeType.VICTORY_ACHIEVED));
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isDefeatConditionMet() {
        List<Entity> youEntities = getEntitiesWithProperty(Property.YOU);
        List<Entity> defeatEntities = getEntitiesWithProperty(Property.DEFEAT);

        for (Entity you : youEntities) {
            for (Entity defeat : defeatEntities) {
                if (you.getPosition().equals(defeat.getPosition())) {
                    notifyObservers(new GridChangeEvent(GridChangeType.DEFEAT_TRIGGERED));
                    return true;
                }
            }
        }
        return false;
    }

    public boolean hasControllableEntities() {
        return !getEntitiesWithProperty(Property.YOU).isEmpty();
    }

    public GridSnapshot createSnapshot() {
        Map<Position, Map<GridLayer, List<Entity>>> cellsCopy = new HashMap<>();

        for (Map.Entry<Position, Map<GridLayer, List<Entity>>> entry : cells.entrySet()) {
            Map<GridLayer, List<Entity>> layerCopy = new EnumMap<>(GridLayer.class);
            for (Map.Entry<GridLayer, List<Entity>> layerEntry : entry.getValue().entrySet()) {
                List<Entity> entityCopies = new ArrayList<>(layerEntry.getValue().size());
                for (Entity e : layerEntry.getValue()) {
                    entityCopies.add(e.copy());
                }
                layerCopy.put(layerEntry.getKey(), entityCopies);
            }
            cellsCopy.put(entry.getKey(), layerCopy);
        }

        return new GridSnapshot(cellsCopy, new LinkedHashSet<>(activeRules), moveCount);
    }

    public void restoreSnapshot(GridSnapshot snapshot) {
        cells.clear();

        for (Map.Entry<Position, Map<GridLayer, List<Entity>>> entry : snapshot.cells().entrySet()) {
            Map<GridLayer, List<Entity>> layerCopy = new EnumMap<>(GridLayer.class);
            for (Map.Entry<GridLayer, List<Entity>> layerEntry : entry.getValue().entrySet()) {
                List<Entity> entityCopies = new ArrayList<>(layerEntry.getValue().size());
                for (Entity e : layerEntry.getValue()) {
                    entityCopies.add(e.copy());
                }
                layerCopy.put(layerEntry.getKey(), entityCopies);
            }
            cells.put(entry.getKey(), layerCopy);
        }

        this.activeRules = new LinkedHashSet<>(snapshot.activeRules());
        this.moveCount = snapshot.moveCount();

        notifyObservers(new GridChangeEvent(GridChangeType.GRID_RESET));
    }

    public Grid deepCopy() {
        Grid copy = new Grid(width, height);
        copy.restoreSnapshot(createSnapshot());
        return copy;
    }

    /**
     * Generates a collision-free canonical state hash for BFS/DFS/A* state space search.
     */
    public String generateHash() {
        StringBuilder hash = new StringBuilder(width * height * 4 + 64);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Map<GridLayer, List<Entity>> layerMap = cells.get(new Position(x, y));
                if (layerMap == null) {
                    hash.append("-1:-1;");
                    continue;
                }
                List<Entity> ents = layerMap.get(GridLayer.ENTITY);
                if (ents == null || ents.isEmpty()) {
                    hash.append("-1");
                } else {
                    appendLayerHash(hash, ents);
                }
                hash.append(':');
                List<Entity> texts = layerMap.get(GridLayer.TEXT);
                if (texts == null || texts.isEmpty()) {
                    hash.append("-1");
                } else {
                    appendLayerHash(hash, texts);
                }
                hash.append(';');
            }
        }

        if (!activeRules.isEmpty()) {
            activeRules.stream()
                    .map(Rule::toString)
                    .sorted()
                    .forEach(ruleStr -> hash.append(ruleStr).append('|'));
        }

        return hash.toString();
    }

    private void appendLayerHash(StringBuilder sb, List<Entity> list) {
        if (list.isEmpty()) {
            sb.append(-1);
            return;
        }
        if (list.size() == 1) {
            sb.append(list.get(0).getType().ordinal());
            return;
        }
        int[] ords = new int[list.size()];
        for (int i = 0; i < list.size(); i++) {
            ords[i] = list.get(i).getType().ordinal();
        }
        Arrays.sort(ords);
        for (int i = 0; i < ords.length; i++) {
            if (i > 0) sb.append('+');
            sb.append(ords[i]);
        }
    }

    /**
     * Tries to make a move in a direction (for solvers).
     */
    public boolean tryMove(Direction direction) {
        try {
            com.glitchgame.movement.MovementSystem tempMovementSystem =
                    new com.glitchgame.movement.MovementSystem(this);
            boolean moved = tempMovementSystem.processMove(direction);
            if (!moved) {
                return false;
            }
            com.glitchgame.rules.RuleEngine tempRuleEngine =
                    new com.glitchgame.rules.RuleEngine(this);
            tempRuleEngine.updateRules();
            tempRuleEngine.applyEndOfTurnRules();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void clear() {
        cells.clear();
        activeRules.clear();
        moveCount = 0;
        notifyObservers(new GridChangeEvent(GridChangeType.GRID_RESET));
    }

    @Override
    public void addObserver(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(Object data) {
        for (Observer observer : observers) {
            observer.update(this, data);
        }
    }

    @Override
    public String toString() {
        return "Grid[" + width + "x" + height + ", " + cells.size() + " occupied cells]";
    }
}
