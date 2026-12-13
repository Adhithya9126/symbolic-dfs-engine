package com.glitchgame.level;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.entity.EntityFactory;
import com.glitchgame.core.entity.TextBlock;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.Position;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads and saves levels in JSON format.
 * Handles level parsing, validation, and Grid conversion.
 */
public class LevelLoader {
    private final Gson gson;

    public LevelLoader() {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    /**
     * Loads a level from a JSON file in the resources/levels directory.
     *
     * @param levelNumber The level number to load
     * @return The loaded LevelData, or null if loading failed
     */
    public LevelData loadLevel(int levelNumber) {
        String filename = String.format("/levels/level_%02d.json", levelNumber);

        try (InputStream is = getClass().getResourceAsStream(filename)) {
            if (is == null) {
                System.err.println("Level file not found: " + filename);
                return null;
            }

            InputStreamReader reader = new InputStreamReader(is, StandardCharsets.UTF_8);
            LevelData levelData = gson.fromJson(reader, LevelData.class);

            if (levelData == null || !levelData.isValid()) {
                System.err.println("Invalid level data in file: " + filename);
                return null;
            }

            return levelData;

        } catch (Exception e) {
            System.err.println("Error loading level " + levelNumber + ": " + e.getMessage());
            return null;
        }
    }

    /**
     * Loads a level from an external JSON file on disk (e.g., custom editor level).
     */
    public LevelData loadLevelFromFile(Path path) throws IOException {
        String json = Files.readString(path, StandardCharsets.UTF_8);
        LevelData levelData = gson.fromJson(json, LevelData.class);
        if (levelData == null || !levelData.isValid()) {
            throw new IllegalArgumentException("Invalid level JSON in " + path);
        }
        return levelData;
    }

    /**
     * Saves a LevelData object to a JSON file on disk.
     */
    public void saveLevel(LevelData levelData, Path path) throws IOException {
        if (levelData == null || !levelData.isValid()) {
            throw new IllegalArgumentException("Cannot save invalid level data");
        }
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.writeString(path, gson.toJson(levelData), StandardCharsets.UTF_8);
    }

    /**
     * Exports a live Grid into a LevelData record.
     */
    public LevelData exportGridToLevelData(Grid grid, int levelNumber, String name, String description) {
        List<LevelData.EntityData> entities = new ArrayList<>();
        List<LevelData.TextBlockData> textBlocks = new ArrayList<>();

        for (Entity entity : grid.getAllGameEntities()) {
            entities.add(new LevelData.EntityData(entity.getType(), entity.getPosition().x(), entity.getPosition().y()));
        }
        for (TextBlock tb : grid.getAllTextBlocks()) {
            textBlocks.add(new LevelData.TextBlockData(tb.getText(), tb.getTextType(), tb.getPosition().x(), tb.getPosition().y()));
        }

        return new LevelData(levelNumber, name, description, grid.getWidth(), grid.getHeight(), entities, textBlocks);
    }

    /**
     * Creates a Grid from LevelData.
     *
     * @param levelData The level data to convert
     * @return A new Grid populated with entities and text blocks
     */
    public Grid createGridFromLevel(LevelData levelData) {
        if (levelData == null || !levelData.isValid()) {
            throw new IllegalArgumentException("Invalid level data");
        }

        Grid grid = new Grid(levelData.width(), levelData.height());

        for (LevelData.EntityData entityData : levelData.entities()) {
            Position pos = new Position(entityData.x(), entityData.y());
            Entity entity = EntityFactory.createEntity(entityData.type(), pos);
            grid.addEntity(entity);
        }

        for (LevelData.TextBlockData textData : levelData.textBlocks()) {
            Position pos = new Position(textData.x(), textData.y());
            TextBlock textBlock = new TextBlock(pos, textData.text(), textData.textType());
            grid.addEntity(textBlock);
        }

        return grid;
    }

    /**
     * Convenience method to load a level and create a Grid in one step.
     *
     * @param levelNumber The level number to load
     * @return A new Grid for the level, or null if loading failed
     */
    public Grid loadLevelAsGrid(int levelNumber) {
        LevelData levelData = loadLevel(levelNumber);
        if (levelData == null) {
            return null;
        }
        return createGridFromLevel(levelData);
    }
}
