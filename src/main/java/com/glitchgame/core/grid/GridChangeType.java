package com.glitchgame.core.grid;

/**
 * Event types for grid changes.
 * Used to notify observers about specific changes.
 */
public enum GridChangeType {
    ENTITY_MOVED,
    ENTITY_ADDED,
    ENTITY_REMOVED,
    ENTITY_TRANSFORMED,
    RULES_UPDATED,
    VICTORY_ACHIEVED,
    DEFEAT_TRIGGERED,
    GRID_RESET
}
