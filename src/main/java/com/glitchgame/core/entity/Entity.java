package com.glitchgame.core.entity;

import com.glitchgame.core.grid.GridLayer;
import com.glitchgame.core.grid.Position;
import com.glitchgame.rules.Property;

import java.util.HashSet;
import java.util.Set;

/**
 * Base interface for all game entities using sealed interface (Java 21).
 * All entities must be one of the permitted types.
 */
public sealed interface Entity 
    permits GameEntity, TextBlock {
    
    /**
     * Gets the current position of the entity.
     * @return the position
     */
    Position getPosition();
    
    /**
     * Sets the position of the entity.
     * @param pos the new position
     */
    void setPosition(Position pos);
    
    /**
     * Gets the entity type.
     * @return the entity type
     */
    EntityType getType();
    
    /**
     * Gets the grid layer this entity belongs to.
     * @return the grid layer
     */
    GridLayer getLayer();
    
    /**
     * Gets all properties currently active on this entity.
     * @return set of properties
     */
    Set<Property> getProperties();
    
    /**
     * Adds a property to this entity.
     * @param property the property to add
     */
    void addProperty(Property property);
    
    /**
     * Removes a property from this entity.
     * @param property the property to remove
     */
    void removeProperty(Property property);
    
    /**
     * Checks if the entity has a specific property.
     * @param property the property to check
     * @return true if the entity has the property
     */
    boolean hasProperty(Property property);
    
    /**
     * Clears all dynamic properties (properties added by rules).
     */
    void clearDynamicProperties();
    
    /**
     * Creates a deep copy of this entity.
     * @return a copy of the entity
     */
    Entity copy();
}
