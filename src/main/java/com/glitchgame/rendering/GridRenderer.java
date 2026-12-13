package com.glitchgame.rendering;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.entity.TextBlock;
import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.GridLayer;
import com.glitchgame.core.grid.Position;
import com.glitchgame.rules.Property;
import com.glitchgame.util.GameSettings;
import com.glitchgame.util.Observable;
import com.glitchgame.util.Observer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders the game grid using the Flyweight Pattern & Observer Pattern.
 * Supports responsive tile sizing, active-rule neon glow, CRT scanlines,
 * coordinate overlays, and AI solution ghost-path rendering.
 */
public class GridRenderer implements Observer {
    private final SpriteFactory spriteFactory;
    private final int scale;
    private boolean needsRepaint;

    private List<Position> ghostPathPositions = List.of();
    private List<Direction> ghostDirections = List.of();
    private double scanlineOffset = 0;

    public GridRenderer(int scale) {
        this.spriteFactory = SpriteFactory.getInstance();
        this.scale = scale;
        this.needsRepaint = true;
    }

    @Override
    public void update(Observable observable, Object data) {
        needsRepaint = true;
    }

    /**
     * Sets an AI solution path to visualize as glowing breadcrumbs on the grid.
     */
    public void setGhostPath(Grid grid, List<Direction> directions) {
        if (directions == null || directions.isEmpty() || grid == null) {
            clearGhostPath();
            return;
        }
        List<Entity> yous = grid.getEntitiesWithProperty(Property.YOU);
        if (yous.isEmpty()) {
            clearGhostPath();
            return;
        }

        List<Position> positions = new ArrayList<>();
        Position cursor = yous.get(0).getPosition();
        positions.add(cursor);
        for (Direction dir : directions) {
            cursor = cursor.move(dir);
            positions.add(cursor);
        }
        this.ghostPathPositions = positions;
        this.ghostDirections = List.copyOf(directions);
        this.needsRepaint = true;
    }

    public void clearGhostPath() {
        this.ghostPathPositions = List.of();
        this.ghostDirections = List.of();
        this.needsRepaint = true;
    }

    /**
     * Renders the grid to fit the given canvas dimensions cleanly and centered.
     */
    public void render(Grid grid, GraphicsContext gc, double canvasWidth, double canvasHeight) {
        GameSettings settings = GameSettings.getInstance();
        if (settings.isScanlinesEnabled()) {
            scanlineOffset = (scanlineOffset + 0.5) % 6.0;
        }

        int gridW = grid.getWidth();
        int gridH = grid.getHeight();
        double margin = settings.isGridCoordinatesEnabled() ? 22.0 : 8.0;

        double tileSize = Math.floor(Math.min(
                (canvasWidth - margin * 2) / gridW,
                (canvasHeight - margin * 2) / gridH
        ));
        tileSize = Math.max(20, Math.min(64, tileSize));

        double boardW = gridW * tileSize;
        double boardH = gridH * tileSize;
        double originX = Math.floor((canvasWidth - boardW) / 2.0);
        double originY = Math.floor((canvasHeight - boardH) / 2.0);

        // Void background
        gc.setFill(Color.rgb(10, 12, 16));
        gc.fillRect(0, 0, canvasWidth, canvasHeight);

        // Subtle board frame
        gc.setFill(Color.rgb(15, 18, 24));
        gc.fillRect(originX, originY, boardW, boardH);

        drawGridLines(gc, originX, originY, gridW, gridH, tileSize);

        if (settings.isGridCoordinatesEnabled()) {
            drawCoordinates(gc, originX, originY, gridW, gridH, tileSize);
        }

        // Layers
        renderLayer(grid, gc, GridLayer.BACKGROUND, originX, originY, tileSize);
        renderLayer(grid, gc, GridLayer.ENTITY, originX, originY, tileSize);
        renderLayer(grid, gc, GridLayer.TEXT, originX, originY, tileSize);

        // AI Ghost path overlay
        if (settings.isAiGhostPathEnabled() && !ghostPathPositions.isEmpty()) {
            drawGhostPath(gc, originX, originY, tileSize);
        }

        // Board neon border
        gc.setStroke(Color.rgb(0, 240, 255, 0.45));
        gc.setLineWidth(1.5);
        gc.strokeRect(originX, originY, boardW, boardH);

        // Optional CRT scanline overlay
        if (settings.isScanlinesEnabled()) {
            gc.setStroke(Color.rgb(0, 0, 0, 0.16));
            gc.setLineWidth(1.0);
            for (double y = scanlineOffset; y < canvasHeight; y += 4.0) {
                gc.strokeLine(0, y, canvasWidth, y);
            }
        }

        needsRepaint = false;
    }

    /**
     * Backward-compatible render overload.
     */
    public void render(Grid grid, GraphicsContext gc) {
        if (!needsRepaint) {
            return;
        }
        render(grid, gc, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());
    }

    private void renderLayer(Grid grid, GraphicsContext gc, GridLayer layer,
                             double originX, double originY, double tileSize) {
        for (int y = 0; y < grid.getHeight(); y++) {
            for (int x = 0; x < grid.getWidth(); x++) {
                Position pos = new Position(x, y);
                for (Entity entity : grid.getEntitiesAt(pos, layer)) {
                    if (!entity.hasProperty(Property.HIDE)) {
                        renderEntity(gc, entity, pos, originX, originY, tileSize);
                    }
                }
            }
        }
    }

    private void renderEntity(GraphicsContext gc, Entity entity, Position pos,
                              double originX, double originY, double tileSize) {
        double px = originX + pos.x() * tileSize;
        double py = originY + pos.y() * tileSize;

        if (entity instanceof TextBlock textBlock) {
            renderTextBlock(gc, textBlock, px, py, tileSize);
            return;
        }

        TileSprite sprite = spriteFactory.getSprite(entity.getType().name());
        if (sprite instanceof ConcreteTileSprite cts) {
            cts.renderAt(gc, px, py, tileSize);
        } else {
            sprite.render(gc, pos, scale);
        }
    }

    private void renderTextBlock(GraphicsContext gc, TextBlock tb, double px, double py, double tileSize) {
        boolean active = tb.isPartOfRule();
        boolean glow = GameSettings.getInstance().isRuleGlowEnabled();

        Color borderColor;
        Color fillColor;
        switch (tb.getTextType()) {
            case SUBJECT -> {
                borderColor = Color.rgb(0, 240, 255);
                fillColor = active ? Color.rgb(0, 125, 165, 0.95) : Color.rgb(12, 48, 62, 0.85);
            }
            case VERB -> {
                borderColor = Color.rgb(255, 0, 255);
                fillColor = active ? Color.rgb(155, 18, 165, 0.95) : Color.rgb(55, 16, 62, 0.85);
            }
            case PROPERTY -> {
                borderColor = Color.rgb(57, 255, 20);
                fillColor = active ? Color.rgb(30, 135, 30, 0.95) : Color.rgb(18, 52, 22, 0.85);
            }
            default -> {
                borderColor = Color.WHITE;
                fillColor = Color.DARKGRAY;
            }
        }

        double pad = Math.max(2.0, tileSize * 0.06);
        if (active && glow) {
            gc.setFill(Color.color(borderColor.getRed(), borderColor.getGreen(), borderColor.getBlue(), 0.25));
            gc.fillRoundRect(px, py, tileSize, tileSize, 8, 8);
        }

        gc.setFill(fillColor);
        gc.fillRoundRect(px + pad, py + pad, tileSize - 2 * pad, tileSize - 2 * pad, 6, 6);

        gc.setStroke(active ? borderColor : borderColor.deriveColor(0, 0.6, 0.7, 0.65));
        gc.setLineWidth(active ? 2.0 : 1.0);
        gc.strokeRoundRect(px + pad, py + pad, tileSize - 2 * pad, tileSize - 2 * pad, 6, 6);

        String text = tb.getText();
        double fontSize = text.length() <= 3 ? tileSize * 0.30
                : text.length() <= 5 ? tileSize * 0.23 : tileSize * 0.19;
        gc.setFont(Font.font("Monospaced", FontWeight.BOLD, Math.max(8, fontSize)));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFill(active ? Color.WHITE : Color.rgb(200, 210, 220, 0.85));
        gc.fillText(text, px + tileSize / 2.0, py + tileSize / 2.0 + fontSize * 0.36);
    }

    private void drawGhostPath(GraphicsContext gc, double originX, double originY, double tileSize) {
        if (ghostPathPositions.size() < 2) {
            return;
        }
        gc.setStroke(Color.rgb(255, 215, 0, 0.78));
        gc.setLineWidth(Math.max(2.0, tileSize * 0.08));

        for (int i = 0; i < ghostPathPositions.size() - 1; i++) {
            Position a = ghostPathPositions.get(i);
            Position b = ghostPathPositions.get(i + 1);
            double ax = originX + (a.x() + 0.5) * tileSize;
            double ay = originY + (a.y() + 0.5) * tileSize;
            double bx = originX + (b.x() + 0.5) * tileSize;
            double by = originY + (b.y() + 0.5) * tileSize;
            gc.strokeLine(ax, ay, bx, by);

            gc.setFill(Color.rgb(255, 215, 0, 0.9));
            double r = Math.max(2.5, tileSize * 0.08);
            gc.fillOval(bx - r, by - r, r * 2, r * 2);
        }

        // Step index badge on first move
        if (!ghostDirections.isEmpty()) {
            Position firstTarget = ghostPathPositions.get(1);
            double fx = originX + (firstTarget.x() + 0.5) * tileSize;
            double fy = originY + (firstTarget.y() + 0.5) * tileSize;
            gc.setStroke(Color.rgb(57, 255, 20));
            gc.setLineWidth(2.0);
            gc.strokeOval(fx - tileSize * 0.25, fy - tileSize * 0.25, tileSize * 0.5, tileSize * 0.5);
        }
    }

    private void drawGridLines(GraphicsContext gc, double originX, double originY,
                               int width, int height, double tileSize) {
        gc.setStroke(Color.rgb(28, 34, 44));
        gc.setLineWidth(1.0);
        for (int x = 0; x <= width; x++) {
            double xPos = originX + x * tileSize;
            gc.strokeLine(xPos, originY, xPos, originY + height * tileSize);
        }
        for (int y = 0; y <= height; y++) {
            double yPos = originY + y * tileSize;
            gc.strokeLine(originX, yPos, originX + width * tileSize, yPos);
        }

        gc.setStroke(Color.rgb(42, 52, 66));
        for (int x = 0; x <= width; x += 5) {
            double xPos = originX + x * tileSize;
            gc.strokeLine(xPos, originY, xPos, originY + height * tileSize);
        }
        for (int y = 0; y <= height; y += 5) {
            double yPos = originY + y * tileSize;
            gc.strokeLine(originX, yPos, originX + width * tileSize, yPos);
        }
    }

    private void drawCoordinates(GraphicsContext gc, double originX, double originY,
                                 int width, int height, double tileSize) {
        gc.setFont(Font.font("Monospaced", 10));
        gc.setFill(Color.rgb(100, 140, 165));
        gc.setTextAlign(TextAlignment.CENTER);
        for (int x = 0; x < width; x++) {
            gc.fillText(String.valueOf(x), originX + (x + 0.5) * tileSize, originY - 6);
        }
        gc.setTextAlign(TextAlignment.RIGHT);
        for (int y = 0; y < height; y++) {
            gc.fillText(String.valueOf(y), originX - 6, originY + (y + 0.5) * tileSize + 3);
        }
    }

    public void forceRepaint() {
        needsRepaint = true;
    }

    public int getScale() {
        return scale;
    }
}
