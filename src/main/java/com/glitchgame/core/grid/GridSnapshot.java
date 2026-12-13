package com.glitchgame.core.grid;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.rules.Rule;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Immutable snapshot of the grid state for undo/redo functionality.
 */
public record GridSnapshot(
    Map<Position, Map<GridLayer, List<Entity>>> cells,
    Set<Rule> activeRules,
    int moveCount
) {
}
