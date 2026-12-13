package com.glitchgame.rules;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.entity.EntityFactory;
import com.glitchgame.core.entity.EntityType;
import com.glitchgame.core.grid.Grid;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The Rule Engine manages parsing and applying rules.
 * Coordinates the Interpreter Pattern implementation in deterministic two-phase order:
 * 1. Transformations (X IS Y)
 * 2. Property assignments (X IS PROPERTY)
 */
public class RuleEngine {
    private final Grid grid;
    private final RuleParser parser;

    public RuleEngine(Grid grid) {
        this.grid = grid;
        this.parser = new RuleParser(grid);
    }

    /**
     * Updates all rules on the grid.
     * Clears existing dynamic properties, parses rules, applies transformations, then applies properties.
     */
    public void updateRules() {
        grid.clearAllDynamicProperties();

        Set<RuleExpression> ruleExpressions = parser.parseAllRules();

        // Track identity locks (e.g., WALL IS WALL prevents WALL IS ROCK)
        Set<String> lockedSubjects = new HashSet<>();
        for (RuleExpression expr : ruleExpressions) {
            Rule r = expr.getRule();
            if (r.getVerb() == Verb.IS && r.getSubject().equals(r.getTarget())) {
                lockedSubjects.add(r.getSubject());
            }
        }

        // Phase 1: Apply IS transformations first
        for (RuleExpression expression : ruleExpressions) {
            Rule rule = expression.getRule();
            if (rule.getVerb() == Verb.IS && rule.isTransformationRule()) {
                if (!lockedSubjects.contains(rule.getSubject())) {
                    expression.apply(grid);
                }
            }
        }

        // Phase 2: Apply IS property rules (and HAS/MAKE passive expressions)
        for (RuleExpression expression : ruleExpressions) {
            Rule rule = expression.getRule();
            if (rule.getVerb() == Verb.IS && rule.isPropertyRule()) {
                expression.apply(grid);
            }
        }

        Set<Rule> activeRules = ruleExpressions.stream()
                .map(RuleExpression::getRule)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        grid.setActiveRules(activeRules);
    }

    /**
     * Applies end-of-turn creation rules (MAKE) and ensures newly created entities receive active properties.
     */
    public void applyEndOfTurnRules() {
        boolean spawnedAny = false;
        for (Rule rule : grid.getActiveRules()) {
            if (rule.getVerb() == Verb.MAKE) {
                MakeRuleExpression makeExpr = new MakeRuleExpression(rule.getSubject(), rule.getTarget());
                if (makeExpr.applyAndCheckSpawn(grid)) {
                    spawnedAny = true;
                }
            }
        }
        if (spawnedAny) {
            // Re-apply property rules so newly spawned entities get properties
            updateRules();
        }
    }

    /**
     * Spawns any entities specified by active "X HAS Y" rules when an entity of type X is destroyed.
     */
    public static void spawnHasDrops(Grid grid, Entity destroyed) {
        if (destroyed == null || destroyed.getType().isText()) {
            return;
        }
        String subjectName = destroyed.getType().name();
        for (Rule rule : grid.getActiveRules()) {
            if (rule.getVerb() == Verb.HAS && rule.getSubject().equals(subjectName)) {
                try {
                    EntityType dropType = EntityType.valueOf(rule.getTarget());
                    Entity dropped = EntityFactory.createEntity(dropType, destroyed.getPosition());
                    grid.addEntity(dropped);
                } catch (IllegalArgumentException ignored) {
                    // Ignore unknown entity type
                }
            }
        }
    }

    /**
     * Gets the active rules.
     * @return set of active rules
     */
    public Set<Rule> getActiveRules() {
        return grid.getActiveRules();
    }
}
