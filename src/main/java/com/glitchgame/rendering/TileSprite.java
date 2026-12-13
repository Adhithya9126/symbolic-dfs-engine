package com.glitchgame.rendering;

import com.glitchgame.core.grid.Position;
import javafx.scene.canvas.GraphicsContext;

/**
 * Flyweight interface for tile sprites.
 * Defines the contract for rendering sprites at specific positions.
 */
public interface TileSprite {
    /**
     * Renders the sprite at the given position.
     * @param gc graphics context
     * @param pos grid position
     * @param scale rendering scale factor
     */
    void render(GraphicsContext gc, Position pos, int scale);
    
    /**
     * Gets the name of this sprite.
     * @return sprite name
     */
    String getName();
}
