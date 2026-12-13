package com.glitchgame.rendering;

import com.glitchgame.core.entity.EntityType;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import java.util.HashMap;
import java.util.Map;

/**
 * Flyweight Factory for TileSprites.
 * Manages sprite caching across all entity and text block types.
 */
public class SpriteFactory {
    private static SpriteFactory instance;
    private final Map<String, TileSprite> spriteCache;

    private SpriteFactory() {
        this.spriteCache = new HashMap<>();
        loadSprites();
    }

    public static SpriteFactory getInstance() {
        if (instance == null) {
            instance = new SpriteFactory();
        }
        return instance;
    }

    private void loadSprites() {
        // Terrain & entities
        registerSprite("FLOOR", Color.rgb(28, 28, 28));
        registerSprite("WALL", Color.rgb(42, 46, 56));
        registerSprite("WATER", Color.rgb(0, 110, 215));
        registerSprite("LAVA", Color.rgb(210, 50, 25));

        registerSprite("PLAYER", Color.rgb(0, 240, 255));
        registerSprite("ROCK", Color.rgb(165, 125, 65));
        registerSprite("FLAG", Color.rgb(255, 215, 0));
        registerSprite("KEY", Color.rgb(255, 225, 70));
        registerSprite("DOOR", Color.rgb(255, 45, 165));

        // Register all TEXT_* types dynamically based on Subject/Verb/Property color semantics
        for (EntityType type : EntityType.values()) {
            if (type.isText()) {
                String name = type.name();
                if (name.equals("TEXT_IS") || name.equals("TEXT_HAS") || name.equals("TEXT_MAKE")) {
                    registerSprite(name, Color.rgb(160, 20, 175)); // Magenta verb
                } else if (isSubjectText(type)) {
                    registerSprite(name, Color.rgb(0, 130, 165)); // Cyan subject
                } else {
                    registerSprite(name, Color.rgb(35, 145, 35)); // Lime property
                }
            }
        }

        tryLoadImageSprites();
    }

    private boolean isSubjectText(EntityType type) {
        return switch (type) {
            case TEXT_PLAYER, TEXT_WALL, TEXT_ROCK, TEXT_FLAG,
                 TEXT_KEY, TEXT_DOOR, TEXT_LAVA, TEXT_WATER -> true;
            default -> false;
        };
    }

    private void registerSprite(String name, Color color) {
        spriteCache.put(name, new ConcreteTileSprite(name, color));
    }

    private void tryLoadImageSprites() {
        for (EntityType type : EntityType.values()) {
            String name = type.name();
            String path = "/sprites/" + name.toLowerCase() + ".png";
            try {
                var imageUrl = getClass().getResource(path);
                if (imageUrl != null) {
                    Image image = new Image(imageUrl.toExternalForm());
                    if (!image.isError()) {
                        spriteCache.put(name, new ConcreteTileSprite(name, image));
                    }
                }
            } catch (Exception ignored) {
                // Keep procedural cyberpunk sprite
            }
        }
    }

    public TileSprite getSprite(String name) {
        return spriteCache.getOrDefault(name,
                spriteCache.computeIfAbsent("DEFAULT", k -> new ConcreteTileSprite("DEFAULT", Color.GRAY)));
    }

    public boolean hasSprite(String name) {
        return spriteCache.containsKey(name);
    }

    public int getSpriteCount() {
        return spriteCache.size();
    }
}
