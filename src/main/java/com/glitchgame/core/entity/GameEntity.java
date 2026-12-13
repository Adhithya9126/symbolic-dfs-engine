package com.glitchgame.core.entity;

import com.glitchgame.core.grid.GridLayer;
import com.glitchgame.core.grid.Position;
import com.glitchgame.rules.Property;

import java.util.HashSet;
import java.util.Set;

/**
 * Base implementation for game entities (non-text entities).
 * Implements common functionality for all game objects.
 */
public non-sealed class GameEntity implements Entity {
    private Position position;
    private final EntityType type;
    private final Set<Property> properties;
    private final Set<Property> inherentProperties; // Properties that don't come from rules
    
    public GameEntity(EntityType type, Position position) {
        this.type = type;
        this.position = position;
        this.properties = new HashSet<>();
        this.inherentProperties = new HashSet<>();
        initializeInherentProperties();
    }
    
    /**
     * Initialize properties that are inherent to this entity type.
     * Override in subclasses to set default properties.
     */
    protected void initializeInherentProperties() {
        // Default: no inherent properties
        // Subclasses can override to add default properties
        // For example, WallEntity might add STOP by default
    }
    
    @Override
    public Position getPosition() {
        return position;
    }
    
    @Override
    public void setPosition(Position pos) {
        this.position = pos;
    }
    
    @Override
    public EntityType getType() {
        return type;
    }
    
    @Override
    public GridLayer getLayer() {
        return GridLayer.ENTITY;
    }
    
    @Override
    public Set<Property> getProperties() {
        return new HashSet<>(properties);
    }
    
    @Override
    public void addProperty(Property property) {
        properties.add(property);
    }
    
    @Override
    public void removeProperty(Property property) {
        if (!inherentProperties.contains(property)) {
            properties.remove(property);
        }
    }
    
    @Override
    public boolean hasProperty(Property property) {
        return properties.contains(property);
    }
    
    @Override
    public void clearDynamicProperties() {
        properties.retainAll(inherentProperties);
    }
    
    protected void addInherentProperty(Property property) {
        inherentProperties.add(property);
        properties.add(property);
    }
    
    @Override
    public Entity copy() {
        GameEntity copy = new GameEntity(type, position);
        copy.properties.addAll(this.properties);
        copy.inherentProperties.addAll(this.inherentProperties);
        return copy;
    }
    
    @Override
    public String toString() {
        return type + " at " + position;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof GameEntity other)) return false;
        return type == other.type && position.equals(other.position);
    }
    
    @Override
    public int hashCode() {
        return type.hashCode() * 31 + position.hashCode();
    }
}
