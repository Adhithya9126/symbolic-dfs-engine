package com.glitchgame.rules;

/**
 * Enum representing the type of text block.
 */
public enum TextType {
    SUBJECT,   // Nouns: PLAYER, WALL, ROCK, etc.
    VERB,      // Operators: IS, HAS, MAKE
    PROPERTY;  // Adjectives: WIN, STOP, PUSH, YOU, etc.
    
    /**
     * Determines the text type from entity type.
     * @param entityTypeName the entity type name
     * @return the text type
     */
    public static TextType fromEntityType(String entityTypeName) {
        if (!entityTypeName.startsWith("TEXT_")) {
            throw new IllegalArgumentException("Not a text entity: " + entityTypeName);
        }
        
        String baseName = entityTypeName.substring(5);
        
        if (Verb.isVerb(baseName)) {
            return VERB;
        } else if (Property.isProperty(baseName)) {
            return PROPERTY;
        } else {
            return SUBJECT;
        }
    }
}
