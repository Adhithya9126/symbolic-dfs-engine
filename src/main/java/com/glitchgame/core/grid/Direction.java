package com.glitchgame.core.grid;

/**
 * Enum representing the four cardinal directions.
 */
public enum Direction {
    UP,
    DOWN,
    LEFT,
    RIGHT;
    
    /**
     * Returns the opposite direction.
     * @return the opposite direction
     */
    public Direction opposite() {
        return switch(this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
    
    /**
     * Converts the direction to a unit vector position offset.
     * @return Position representing the direction vector
     */
    public Position toVector() {
        return switch(this) {
            case UP -> new Position(0, -1);
            case DOWN -> new Position(0, 1);
            case LEFT -> new Position(-1, 0);
            case RIGHT -> new Position(1, 0);
        };
    }
}
