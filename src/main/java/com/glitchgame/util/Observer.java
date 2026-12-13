package com.glitchgame.util;

/**
 * Observer interface for the Observer Pattern.
 * Objects implementing this can observe changes in Observable objects.
 */
public interface Observer {
    /**
     * Called when the observed object changes.
     * @param observable the object being observed
     * @param data additional data about the change
     */
    void update(Observable observable, Object data);
}
