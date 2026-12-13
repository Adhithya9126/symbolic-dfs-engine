package com.glitchgame.rules;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.entity.EntityFactory;
import com.glitchgame.core.entity.EntityType;
import com.glitchgame.core.grid.Grid;

/**
 * Expression for "HAS" rules (e.g., "ROCK HAS KEY").
 * When an entity of the subject type is destroyed, it drops an entity of the target type.
 */
public class HasRuleExpression implements RuleExpression {
    private final Rule rule;

    public HasRuleExpression(String subject, String target) {
        this.rule = new Rule(subject, Verb.HAS, target);
    }

    @Override
    public boolean interpret(Grid grid) {
        return true;
    }

    @Override
    public void apply(Grid grid) {
        // Triggered on entity destruction via RuleEngine.spawnHasDrops
    }

    public void applyOnDestroy(Grid grid, Entity destroyed) {
        try {
            EntityType dropType = EntityType.valueOf(rule.getTarget());
            Entity dropped = EntityFactory.createEntity(dropType, destroyed.getPosition());
            grid.addEntity(dropped);
        } catch (IllegalArgumentException ignored) {
            // Invalid target type
        }
    }

    @Override
    public Rule getRule() {
        return rule;
    }

    @Override
    public String toString() {
        return rule.toString();
    }
}
