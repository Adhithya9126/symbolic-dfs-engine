package com.glitchgame.rules;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.entity.EntityFactory;
import com.glitchgame.core.entity.EntityType;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.Position;

import java.util.List;

/**
 * Expression for "MAKE" rules (e.g., "PLAYER MAKE ROCK").
 * Spawns target entities at each subject entity's position if not already present there.
 */
public class MakeRuleExpression implements RuleExpression {
    private final Rule rule;

    public MakeRuleExpression(String subject, String target) {
        this.rule = new Rule(subject, Verb.MAKE, target);
    }

    @Override
    public boolean interpret(Grid grid) {
        return true;
    }

    @Override
    public void apply(Grid grid) {
        applyAndCheckSpawn(grid);
    }

    public boolean applyAndCheckSpawn(Grid grid) {
        boolean spawned = false;
        try {
            EntityType subjectType = EntityType.valueOf(rule.getSubject());
            EntityType targetType = EntityType.valueOf(rule.getTarget());
            if (subjectType == targetType) {
                return false;
            }
            List<Entity> subjects = grid.getEntitiesOfType(subjectType);
            for (Entity subject : subjects) {
                Position pos = subject.getPosition();
                boolean alreadyThere = grid.getEntitiesAt(pos).stream()
                        .anyMatch(e -> e.getType() == targetType);
                if (!alreadyThere) {
                    Entity created = EntityFactory.createEntity(targetType, pos);
                    grid.addEntity(created);
                    spawned = true;
                }
            }
        } catch (IllegalArgumentException ignored) {
            // Invalid entity type
        }
        return spawned;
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
