package com.glitchgame.core.grid;

/**
 * Enum representing the different layers in the grid.
 * Each cell can contain one entity per layer.
 */
public enum GridLayer {
    BACKGROUND,  // Floor tiles, terrain
    TEXT,        // Text blocks (PLAYER, IS, WIN, etc.)
    ENTITY,      // Game entities (player, rocks, walls, etc.)
    OVERLAY;     // Visual effects, particles
    
    public int getZIndex() {
        return ordinal();
    }
}
