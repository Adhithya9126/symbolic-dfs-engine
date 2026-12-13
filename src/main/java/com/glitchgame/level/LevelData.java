package com.glitchgame.level;

import com.glitchgame.core.entity.EntityType;
import com.glitchgame.rules.TextType;

import java.util.List;

/**
 * Represents level data that can be serialized to/from JSON.
 * Immutable record for level configuration.
 */
public record LevelData(
        int levelNumber,
        String name,
        String description,
        int width,
        int height,
        List<EntityData> entities,
        List<TextBlockData> textBlocks,
        Integer parMoves,
        String conceptTag,
        String aiHint) {

    public LevelData(int levelNumber, String name, String description, int width, int height,
            List<EntityData> entities, List<TextBlockData> textBlocks) {
        this(levelNumber, name, description, width, height, entities, textBlocks, null, null, null);
    }

    /**
     * Represents an entity in the level.
     */
    public record EntityData(
            EntityType type,
            int x,
            int y) {
    }

    /**
     * Represents a text block in the level.
     */
    public record TextBlockData(
            String text,
            TextType textType,
            int x,
            int y) {
    }

    /**
     * Returns par moves if configured, or a reasonable default.
     */
    public int effectiveParMoves() {
        return parMoves != null && parMoves > 0 ? parMoves : 15;
    }

    /**
     * Returns the AI/CS concept tag for this level.
     */
    public String effectiveConceptTag() {
        return (conceptTag != null && !conceptTag.isBlank()) ? conceptTag : "State-Space Search";
    }

    /**
     * Returns the conceptual hint string for this level.
     */
    public String effectiveAiHint() {
        return (aiHint != null && !aiHint.isBlank()) ? aiHint : description;
    }

    /**
     * Validates the level data.
     *
     * @return true if valid, false otherwise
     */
    public boolean isValid() {
        if (width <= 0 || height <= 0)
            return false;
        if (width > 50 || height > 50)
            return false;
        if (entities == null || textBlocks == null)
            return false;

        for (EntityData entity : entities) {
            if (entity.type == null || entity.x < 0 || entity.x >= width || entity.y < 0 || entity.y >= height) {
                return false;
            }
        }

        for (TextBlockData textBlock : textBlocks) {
            if (textBlock.text == null || textBlock.textType == null
                    || textBlock.x < 0 || textBlock.x >= width || textBlock.y < 0 || textBlock.y >= height) {
                return false;
            }
        }

        return true;
    }
}
