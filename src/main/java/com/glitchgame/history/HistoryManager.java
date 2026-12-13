package com.glitchgame.history;

import com.glitchgame.movement.Command;

import java.util.Stack;

/**
 * Manages undo/redo functionality using the Command Pattern.
 * Maintains stacks of executed and undone commands.
 */
public class HistoryManager {
    private final Stack<Command> undoStack;
    private final Stack<Command> redoStack;
    private static final int MAX_HISTORY = 1000;
    
    public HistoryManager() {
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
    }
    
    /**
     * Executes a command and adds it to the undo stack.
     * Clears the redo stack.
     * @param command the command to execute
     */
    public void executeCommand(Command command) {
        command.execute();
        if (!command.isEffective()) {
            return;
        }
        undoStack.push(command);
        redoStack.clear();
        
        // Limit stack size
        if (undoStack.size() > MAX_HISTORY) {
            undoStack.remove(0);
        }
    }
    
    /**
     * Undoes the last command.
     * @return true if undo was successful
     */
    public boolean undo() {
        if (canUndo()) {
            Command command = undoStack.pop();
            command.undo();
            redoStack.push(command);
            return true;
        }
        return false;
    }
    
    /**
     * Redoes the last undone command.
     * @return true if redo was successful
     */
    public boolean redo() {
        if (canRedo()) {
            Command command = redoStack.pop();
            command.execute();
            undoStack.push(command);
            return true;
        }
        return false;
    }
    
    /**
     * Checks if undo is available.
     * @return true if there are commands to undo
     */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }
    
    /**
     * Checks if redo is available.
     * @return true if there are commands to redo
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
    
    /**
     * Gets the number of undoable moves.
     * @return undo stack size
     */
    public int getUndoCount() {
        return undoStack.size();
    }
    
    /**
     * Gets the number of redoable moves.
     * @return redo stack size
     */
    public int getRedoCount() {
        return redoStack.size();
    }
    
    /**
     * Clears all history.
     */
    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
    
    /**
     * Gets a description of the last command.
     * @return command description or null if stack is empty
     */
    public String getLastCommandDescription() {
        if (!undoStack.isEmpty()) {
            return undoStack.peek().getDescription();
        }
        return null;
    }
}
