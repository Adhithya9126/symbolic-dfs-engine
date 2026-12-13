package com.glitchgame.core.grid;

/**
 * Immutable record representing a position on the 2D grid.
 * Uses Java 21 Record feature for clean, immutable coordinate data.
 */
public record Position(int x, int y) {
    
    /**
     * Creates a new position by moving in the specified direction.
     * @param dir the direction to move
     * @return a new Position after moving
     */
    public Position move(Direction dir) {
        return switch(dir) {
            case UP -> new Position(x, y - 1);
            case DOWN -> new Position(x, y + 1);
            case LEFT -> new Position(x - 1, y);
            case RIGHT -> new Position(x + 1, y);
        };
    }
    
    /**
     * Calculates Manhattan distance to another position.
     * @param other the other position
     * @return the Manhattan distance
     */
    public int distanceTo(Position other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }
    
    /**
     * Checks if this position is adjacent to another (horizontally or vertically).
     * @param other the other position
     * @return true if adjacent
     */
    public boolean isAdjacentTo(Position other) {
        return distanceTo(other) == 1;
    }
    
    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}
