package com.glitchgame.rules;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.entity.EntityFactory;
import com.glitchgame.core.entity.EntityType;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.GridChangeEvent;
import com.glitchgame.core.grid.GridChangeType;

import java.util.List;

/**
 * Expression for "IS" rules.
 * Handles both property assignment and entity transformation.
 */
public class IsRuleExpression implements RuleExpression {
    private final Rule rule;

    public IsRuleExpression(String subject, String target) {
        this.rule = new Rule(subject, Verb.IS, target);
    }

    @Override
    public boolean interpret(Grid grid) {
        return true;
    }

    @Override
    public void apply(Grid grid) {
        if (rule.isPropertyRule()) {
            applyProperty(grid);
        } else {
            applyTransformation(grid);
        }
    }

    private void applyProperty(Grid grid) {
        Property property = rule.getProperty();
        String subjectName = rule.getSubject();

        try {
            EntityType subjectType = EntityType.valueOf(subjectName);
            List<Entity> entities = grid.getEntitiesOfType(subjectType);

            for (Entity entity : entities) {
                entity.addProperty(property);
            }
        } catch (IllegalArgumentException ignored) {
            // Subject type doesn't exist
        }
    }

    private void applyTransformation(Grid grid) {
        String subjectName = rule.getSubject();
        String targetName = rule.getTarget();

        if (subjectName.equals(targetName)) {
            return; // Identity rule (X IS X)
        }

        try {
            EntityType subjectType = EntityType.valueOf(subjectName);
            EntityType targetType = EntityType.valueOf(targetName);

            List<Entity> entities = grid.getEntitiesOfType(subjectType);

            for (Entity entity : entities) {
                Entity newEntity = EntityFactory.createEntity(targetType, entity.getPosition());
                grid.removeEntity(entity);
                grid.addEntity(newEntity);
                grid.notifyObservers(new GridChangeEvent(GridChangeType.ENTITY_TRANSFORMED, newEntity));
            }
        } catch (IllegalArgumentException ignored) {
            // Type doesn't exist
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
