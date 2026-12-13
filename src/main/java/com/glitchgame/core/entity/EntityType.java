package com.glitchgame.core.entity;

/**
 * Enum representing all entity types in the game.
 */
public enum EntityType {
    // Controllable entities
    PLAYER,
    
    // Static obstacles
    WALL,
    ROCK,
    
    // Interactive objects
    FLAG,
    KEY,
    DOOR,
    
    // Hazards
    LAVA,
    WATER,
    
    // Text blocks - Subjects
    TEXT_PLAYER,
    TEXT_WALL,
    TEXT_ROCK,
    TEXT_FLAG,
    TEXT_KEY,
    TEXT_DOOR,
    TEXT_LAVA,
    TEXT_WATER,
    
    // Text blocks - Verbs
    TEXT_IS,
    TEXT_HAS,
    TEXT_MAKE,
    
    // Text blocks - Properties
    TEXT_YOU,
    TEXT_WIN,
    TEXT_DEFEAT,
    TEXT_STOP,
    TEXT_PUSH,
    TEXT_SINK,
    TEXT_HOT,
    TEXT_MELT,
    TEXT_OPEN,
    TEXT_SHUT,
    TEXT_FLOAT,
    TEXT_MOVE,
    TEXT_PULL,
    TEXT_WEAK,
    TEXT_HIDE,
    TEXT_WORD;
    
    /**
     * Checks if this entity type is a text block.
     * @return true if it's a text type
     */
    public boolean isText() {
        return name().startsWith("TEXT_");
    }
    
    /**
     * Gets the base name for text blocks.
     * Example: TEXT_PLAYER returns "PLAYER"
     * @return the base name
     */
    public String getBaseName() {
        if (isText()) {
            return name().substring(5); // Remove "TEXT_" prefix
        }
        return name();
    }
}
