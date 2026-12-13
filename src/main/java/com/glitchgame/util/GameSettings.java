package com.glitchgame.util;

/**
 * Global runtime settings for visual effects, AI playback, and HUD options.
 */
public final class GameSettings {
    private static final GameSettings INSTANCE = new GameSettings();

    private boolean scanlinesEnabled = true;
    private boolean gridCoordinatesEnabled = true;
    private boolean aiGhostPathEnabled = true;
    private boolean ruleGlowEnabled = true;
    private boolean autoUndoOnDefeat = true;
    private int aiStepDelayMs = 180;

    private GameSettings() {}

    public static GameSettings getInstance() {
        return INSTANCE;
    }

    public boolean isScanlinesEnabled() {
        return scanlinesEnabled;
    }

    public void setScanlinesEnabled(boolean scanlinesEnabled) {
        this.scanlinesEnabled = scanlinesEnabled;
    }

    public boolean isGridCoordinatesEnabled() {
        return gridCoordinatesEnabled;
    }

    public void setGridCoordinatesEnabled(boolean gridCoordinatesEnabled) {
        this.gridCoordinatesEnabled = gridCoordinatesEnabled;
    }

    public boolean isAiGhostPathEnabled() {
        return aiGhostPathEnabled;
    }

    public void setAiGhostPathEnabled(boolean aiGhostPathEnabled) {
        this.aiGhostPathEnabled = aiGhostPathEnabled;
    }

    public boolean isRuleGlowEnabled() {
        return ruleGlowEnabled;
    }

    public void setRuleGlowEnabled(boolean ruleGlowEnabled) {
        this.ruleGlowEnabled = ruleGlowEnabled;
    }

    public boolean isAutoUndoOnDefeat() {
        return autoUndoOnDefeat;
    }

    public void setAutoUndoOnDefeat(boolean autoUndoOnDefeat) {
        this.autoUndoOnDefeat = autoUndoOnDefeat;
    }

    public int getAiStepDelayMs() {
        return aiStepDelayMs;
    }

    public void setAiStepDelayMs(int aiStepDelayMs) {
        this.aiStepDelayMs = Math.max(40, Math.min(1000, aiStepDelayMs));
    }
}
