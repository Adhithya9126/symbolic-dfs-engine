package com.glitchgame.movement;

/**
 * Command interface for the Command Pattern.
 * Encapsulates move operations for undo/redo functionality.
 */
public interface Command {
    /**
     * Executes the command.
     */
    void execute();

    /**
     * Undoes the command.
     */
    void undo();

    /**
     * Returns whether executing this command actually changed state.
     */
    default boolean isEffective() {
        return true;
    }

    /**
     * Gets a description of this command.
     *
     * @return command description
     */
    String getDescription();
}
