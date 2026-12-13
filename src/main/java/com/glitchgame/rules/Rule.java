package com.glitchgame.rules;

import java.util.Objects;

/**
 * Represents a game rule formed from text blocks.
 * Example: "PLAYER IS YOU" or "WALL IS STOP"
 */
public class Rule {
    private final String subject;
    private final Verb verb;
    private final String target;
    private final boolean isPropertyRule;
    
    public Rule(String subject, Verb verb, String target) {
        this.subject = subject.toUpperCase();
        this.verb = verb;
        this.target = target.toUpperCase();
        this.isPropertyRule = Property.isProperty(target);
    }
    
    public String getSubject() {
        return subject;
    }
    
    public Verb getVerb() {
        return verb;
    }
    
    public String getTarget() {
        return target;
    }
    
    public boolean isPropertyRule() {
        return isPropertyRule;
    }
    
    public boolean isTransformationRule() {
        return !isPropertyRule;
    }
    
    /**
     * Gets the property if this is a property rule.
     * @return the property, or null if not a property rule
     */
    public Property getProperty() {
        return isPropertyRule ? Property.valueOf(target) : null;
    }
    
    @Override
    public String toString() {
        return subject + " " + verb + " " + target;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Rule other)) return false;
        return subject.equals(other.subject) && 
               verb == other.verb && 
               target.equals(other.target);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(subject, verb, target);
    }
}
