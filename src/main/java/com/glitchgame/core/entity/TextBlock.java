package com.glitchgame.core.entity;

import com.glitchgame.core.grid.GridLayer;
import com.glitchgame.core.grid.Position;
import com.glitchgame.rules.Property;
import com.glitchgame.rules.TextType;
import com.glitchgame.rules.Verb;

import java.util.HashSet;
import java.util.Set;

/**
 * Represents a text block entity that can form rules.
 * Text blocks are special entities that spell out words like "PLAYER", "IS", "WIN".
 */
public non-sealed class TextBlock implements Entity {
    private Position position;
    private final String text;
    private final TextType textType;
    private final EntityType entityType;
    private final Set<Property> properties;
    private boolean partOfRule;
    
    public TextBlock(Position position, String text, TextType textType) {
        this.position = position;
        this.text = text.toUpperCase();
        this.textType = textType;
        this.entityType = getEntityTypeFromText(text);
        this.properties = new HashSet<>();
        this.partOfRule = false;
        
        // Text blocks have PUSH and WORD properties by default
        properties.add(Property.PUSH);
        properties.add(Property.WORD);
    }
    
    private EntityType getEntityTypeFromText(String text) {
        try {
            return EntityType.valueOf("TEXT_" + text.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown text: " + text);
        }
    }
    
    public String getText() {
        return text;
    }
    
    public TextType getTextType() {
        return textType;
    }
    
    public boolean isSubject() {
        return textType == TextType.SUBJECT;
    }
    
    public boolean isVerb() {
        return textType == TextType.VERB;
    }
    
    public boolean isProperty() {
        return textType == TextType.PROPERTY;
    }
    
    public boolean isPartOfRule() {
        return partOfRule;
    }
    
    public void setPartOfRule(boolean partOfRule) {
        this.partOfRule = partOfRule;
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
        return entityType;
    }
    
    @Override
    public GridLayer getLayer() {
        return GridLayer.TEXT;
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
        // Can't remove WORD property
        if (property != Property.WORD) {
            properties.remove(property);
        }
    }
    
    @Override
    public boolean hasProperty(Property property) {
        return properties.contains(property);
    }
    
    @Override
    public void clearDynamicProperties() {
        // Keep PUSH and WORD
        properties.clear();
        properties.add(Property.PUSH);
        properties.add(Property.WORD);
    }
    
    @Override
    public Entity copy() {
        TextBlock copy = new TextBlock(position, text, textType);
        copy.properties.clear();
        copy.properties.addAll(this.properties);
        copy.partOfRule = this.partOfRule;
        return copy;
    }
    
    @Override
    public String toString() {
        return "TextBlock[" + text + "] at " + position;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof TextBlock other)) return false;
        return text.equals(other.text) && position.equals(other.position);
    }
    
    @Override
    public int hashCode() {
        return text.hashCode() * 31 + position.hashCode();
    }
}
