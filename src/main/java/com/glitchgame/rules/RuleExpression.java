package com.glitchgame.rules;

import com.glitchgame.core.grid.Grid;

/**
 * Abstract expression interface for the Interpreter Pattern.
 * Represents executable rule expressions.
 */
public interface RuleExpression {
    /**
     * Interprets whether this rule is currently active on the grid.
     * @param grid the game grid
     * @return true if the rule is active
     */
    boolean interpret(Grid grid);
    
    /**
     * Applies the effects of this rule to the grid.
     * @param grid the game grid
     */
    void apply(Grid grid);
    
    /**
     * Gets the rule represented by this expression.
     * @return the rule
     */
    Rule getRule();
}
