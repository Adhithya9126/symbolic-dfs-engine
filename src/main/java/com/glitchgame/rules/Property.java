package com.glitchgame.rules;

/**
 * Enum representing properties that can be assigned to entities via rules.
 * Example: "PLAYER IS YOU" assigns the YOU property to PLAYER entities.
 */
public enum Property {
    YOU,      // Player controls this entity
    WIN,      // Touching this entity wins the level
    DEFEAT,   // Touching this entity loses the level
    STOP,     // Entity blocks movement
    PUSH,     // Entity can be pushed
    SINK,     // Entity destroys itself and one other entity on contact
    HOT,      // Destroys MELT entities
    MELT,     // Destroyed by HOT entities
    OPEN,     // Can pass through SHUT entities
    SHUT,     // Blocks movement unless entity has OPEN
    FLOAT,    // Floats on water
    MOVE,     // Entity moves automatically
    PULL,     // Entity is pulled when player moves away
    WEAK,     // Destroyed when STOP entity is pushed into it
    HIDE,     // Invisible
    WORD;     // Cannot be manipulated (for text blocks)
    
    /**
     * Checks if a string is a valid property name.
     * @param name the string to check
     * @return true if it's a valid property
     */
    public static boolean isProperty(String name) {
        try {
            valueOf(name.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
