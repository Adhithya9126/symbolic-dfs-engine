package com.glitchgame.movement;

import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.GridSnapshot;
import com.glitchgame.rules.RuleEngine;

/**
 * Concrete command for player movement.
 * Implements the Command Pattern for undo/redo.
 */
public class MoveCommand implements Command {
    private final Grid grid;
    private final Direction direction;
    private final MovementSystem movementSystem;
    private final RuleEngine ruleEngine;
    private final GridSnapshot beforeState;
    private boolean executed;

    public MoveCommand(Grid grid, Direction direction, MovementSystem movementSystem, RuleEngine ruleEngine) {
        this.grid = grid;
        this.direction = direction;
        this.movementSystem = movementSystem;
        this.ruleEngine = ruleEngine;
        this.beforeState = grid.createSnapshot();
        this.executed = false;
    }

    @Override
    public void execute() {
        if (!executed) {
            boolean moved = movementSystem.processMove(direction);
            if (!moved) {
                return;
            }
            ruleEngine.updateRules();
            ruleEngine.applyEndOfTurnRules();
            grid.incrementMoveCount();
            executed = true;
        }
    }

    @Override
    public void undo() {
        if (executed) {
            grid.restoreSnapshot(beforeState);
            ruleEngine.updateRules();
            executed = false;
        }
    }

    @Override
    public boolean isEffective() {
        return executed;
    }

    @Override
    public String getDescription() {
        return "Move " + direction;
    }

    @Override
    public String toString() {
        return getDescription();
    }
}
