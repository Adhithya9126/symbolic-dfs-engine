package com.glitchgame.level;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages level progression, metadata, and state.
 * Tracks current level, handles level transitions, and manages completion state.
 */
public class LevelManager {
    public static final int TOTAL_LEVELS = 8;

    private int currentLevel;
    private final LevelLoader levelLoader;

    public LevelManager() {
        this.currentLevel = 1;
        this.levelLoader = new LevelLoader();
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public LevelData loadCurrentLevel() {
        return levelLoader.loadLevel(currentLevel);
    }

    public List<LevelData> loadAllLevels() {
        List<LevelData> levels = new ArrayList<>();
        for (int i = 1; i <= TOTAL_LEVELS; i++) {
            LevelData data = levelLoader.loadLevel(i);
            if (data != null) {
                levels.add(data);
            }
        }
        return levels;
    }

    public boolean nextLevel() {
        if (currentLevel < TOTAL_LEVELS) {
            currentLevel++;
            return true;
        }
        return false;
    }

    public boolean previousLevel() {
        if (currentLevel > 1) {
            currentLevel--;
            return true;
        }
        return false;
    }

    public void reset() {
        currentLevel = 1;
    }

    public boolean setLevel(int levelNumber) {
        if (levelNumber >= 1 && levelNumber <= TOTAL_LEVELS) {
            currentLevel = levelNumber;
            return true;
        }
        return false;
    }

    public boolean isLastLevel() {
        return currentLevel >= TOTAL_LEVELS;
    }

    public int getTotalLevels() {
        return TOTAL_LEVELS;
    }

    public LevelLoader getLevelLoader() {
        return levelLoader;
    }
}
