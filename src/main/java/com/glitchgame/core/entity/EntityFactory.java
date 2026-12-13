package com.glitchgame.core.entity;

import com.glitchgame.core.grid.Position;
import com.glitchgame.rules.Property;
import com.glitchgame.rules.TextType;
import com.glitchgame.rules.Verb;

/**
 * Factory for creating entity instances.
 * Implements the Factory Pattern for centralized entity creation.
 */
public class EntityFactory {
    
    /**
     * Creates an entity of the specified type at the given position.
     * @param type the entity type
     * @param pos the position
     * @return a new entity instance
     */
    public static Entity createEntity(EntityType type, Position pos) {
        if (type.isText()) {
            return createTextBlock(type, pos);
        }
        
        return switch(type) {
            case PLAYER -> createPlayer(pos);
            case WALL -> createWall(pos);
            case ROCK -> createRock(pos);
            case FLAG -> createFlag(pos);
            case KEY -> createKey(pos);
            case DOOR -> createDoor(pos);
            case LAVA -> createLava(pos);
            case WATER -> createWater(pos);
            default -> new GameEntity(type, pos);
        };
    }
    
    /**
     * Creates an entity from a string type name.
     * @param typeStr the type name
     * @param pos the position
     * @return a new entity instance
     */
    public static Entity createFromString(String typeStr, Position pos) {
        EntityType type = EntityType.valueOf(typeStr.toUpperCase());
        return createEntity(type, pos);
    }
    
    private static Entity createPlayer(Position pos) {
        GameEntity player = new GameEntity(EntityType.PLAYER, pos);
        // Player has no inherent properties; they're added via rules
        return player;
    }
    
    private static Entity createWall(Position pos) {
        GameEntity wall = new GameEntity(EntityType.WALL, pos);
        return wall;
    }
    
    private static Entity createRock(Position pos) {
        GameEntity rock = new GameEntity(EntityType.ROCK, pos);
        return rock;
    }
    
    private static Entity createFlag(Position pos) {
        GameEntity flag = new GameEntity(EntityType.FLAG, pos);
        return flag;
    }
    
    private static Entity createKey(Position pos) {
        GameEntity key = new GameEntity(EntityType.KEY, pos);
        return key;
    }
    
    private static Entity createDoor(Position pos) {
        GameEntity door = new GameEntity(EntityType.DOOR, pos);
        return door;
    }
    
    private static Entity createLava(Position pos) {
        GameEntity lava = new GameEntity(EntityType.LAVA, pos);
        return lava;
    }
    
    private static Entity createWater(Position pos) {
        GameEntity water = new GameEntity(EntityType.WATER, pos);
        return water;
    }
    
    private static Entity createTextBlock(EntityType type, Position pos) {
        String text = type.getBaseName();
        TextType textType = TextType.fromEntityType(type.name());
        return new TextBlock(pos, text, textType);
    }
}
