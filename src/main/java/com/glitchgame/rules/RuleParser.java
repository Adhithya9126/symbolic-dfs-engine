package com.glitchgame.rules;

import com.glitchgame.core.entity.TextBlock;
import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.Position;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Parses the grid to identify rules formed by text blocks.
 * Implements the Interpreter Pattern context.
 */
public class RuleParser {
    private final Grid grid;

    public RuleParser(Grid grid) {
        this.grid = grid;
    }

    /**
     * Parses all rules on the grid in deterministic top-to-bottom, left-to-right order.
     * @return ordered set of active rule expressions
     */
    public Set<RuleExpression> parseAllRules() {
        Set<RuleExpression> rules = new LinkedHashSet<>();

        List<TextBlock> textBlocks = grid.getAllTextBlocks();
        textBlocks.forEach(tb -> tb.setPartOfRule(false));

        // Sort deterministically by (y, x)
        textBlocks.sort(Comparator.comparingInt((TextBlock tb) -> tb.getPosition().y())
                .thenComparingInt(tb -> tb.getPosition().x()));

        rules.addAll(findRulesInDirection(textBlocks, Direction.RIGHT));
        rules.addAll(findRulesInDirection(textBlocks, Direction.DOWN));

        return rules;
    }

    private Set<RuleExpression> findRulesInDirection(List<TextBlock> textBlocks, Direction direction) {
        Set<RuleExpression> rules = new LinkedHashSet<>();

        for (TextBlock block1 : textBlocks) {
            if (!block1.isSubject()) {
                continue;
            }

            Position pos2 = block1.getPosition().move(direction);
            Position pos3 = pos2.move(direction);

            if (!grid.isValidPosition(pos2) || !grid.isValidPosition(pos3)) {
                continue;
            }

            TextBlock block2 = findTextBlockAt(textBlocks, pos2);
            TextBlock block3 = findTextBlockAt(textBlocks, pos3);

            if (block2 != null && block3 != null && block2.isVerb()) {
                RuleExpression rule = createRuleExpression(block1, block2, block3);
                if (rule != null) {
                    rules.add(rule);
                    block1.setPartOfRule(true);
                    block2.setPartOfRule(true);
                    block3.setPartOfRule(true);
                }
            }
        }

        return rules;
    }

    private TextBlock findTextBlockAt(List<TextBlock> blocks, Position pos) {
        for (TextBlock block : blocks) {
            if (block.getPosition().equals(pos)) {
                return block;
            }
        }
        return null;
    }

    private RuleExpression createRuleExpression(TextBlock block1, TextBlock block2, TextBlock block3) {
        try {
            Verb verb = Verb.valueOf(block2.getText().toUpperCase());

            return switch (verb) {
                case IS -> (block3.isProperty() || block3.isSubject())
                        ? new IsRuleExpression(block1.getText(), block3.getText())
                        : null;
                case HAS -> block3.isSubject()
                        ? new HasRuleExpression(block1.getText(), block3.getText())
                        : null;
                case MAKE -> block3.isSubject()
                        ? new MakeRuleExpression(block1.getText(), block3.getText())
                        : null;
            };
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
