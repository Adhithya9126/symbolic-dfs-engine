package com.glitchgame.core.grid;

import com.glitchgame.core.entity.Entity;

/**
 * Record representing a grid change event.
 * Passed to observers when the grid changes.
 */
public record GridChangeEvent(
    GridChangeType type,
    Entity affectedEntity,
    Position position,
    Object additionalData
) {
    public GridChangeEvent(GridChangeType type) {
        this(type, null, null, null);
    }
    
    public GridChangeEvent(GridChangeType type, Entity entity) {
        this(type, entity, null, null);
    }
    
    public GridChangeEvent(GridChangeType type, Position pos) {
        this(type, null, pos, null);
    }
}
