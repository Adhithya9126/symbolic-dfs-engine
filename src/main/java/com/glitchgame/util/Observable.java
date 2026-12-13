package com.glitchgame.util;

/**
 * Observable interface for the Observer Pattern.
 * Objects implementing this can be observed for changes.
 */
public interface Observable {
    /**
     * Registers an observer to be notified of changes.
     * @param observer the observer to add
     */
    void addObserver(Observer observer);
    
    /**
     * Unregisters an observer.
     * @param observer the observer to remove
     */
    void removeObserver(Observer observer);
    
    /**
     * Notifies all registered observers of a change.
     * @param data additional data about the change
     */
    void notifyObservers(Object data);
}
