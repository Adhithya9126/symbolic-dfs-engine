package com.glitchgame.rules;

/**
 * Enum representing verbs used in rule sentences.
 * Example: "PLAYER IS YOU" uses the IS verb.
 */
public enum Verb {
    IS,    // Assignment: property or transformation
    HAS,   // Possession: spawns another entity
    MAKE;  // Creation: creates entity when rule is formed
    
    /**
     * Checks if a string is a valid verb.
     * @param name the string to check
     * @return true if it's a valid verb
     */
    public static boolean isVerb(String name) {
        try {
            valueOf(name.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
