package com.glitchgame.rendering;

import com.glitchgame.core.grid.Position;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * Concrete implementation of TileSprite (Flyweight Pattern).
 * Renders either loaded image textures or crisp procedural cyberpunk vector sprites.
 */
public class ConcreteTileSprite implements TileSprite {
    private final String name;
    private final Image image;
    private final Color fallbackColor;

    public ConcreteTileSprite(String name, Image image) {
        this.name = name;
        this.image = image;
        this.fallbackColor = null;
    }

    public ConcreteTileSprite(String name, Color color) {
        this.name = name;
        this.image = null;
        this.fallbackColor = color;
    }

    @Override
    public void render(GraphicsContext gc, Position pos, int scale) {
        renderAt(gc, pos.x() * 32.0 * scale, pos.y() * 32.0 * scale, 32.0 * scale);
    }

    /**
     * Renders the sprite at explicit pixel coordinates and tile size (supports responsive scaling).
     */
    public void renderAt(GraphicsContext gc, double x, double y, double size) {
        if (image != null && !image.isError()) {
            gc.drawImage(image, x, y, size, size);
            return;
        }

        Color base = fallbackColor != null ? fallbackColor : Color.GRAY;
        double pad = Math.max(1.5, size * 0.08);

        switch (name) {
            case "PLAYER" -> drawPlayer(gc, x, y, size, pad, base);
            case "WALL" -> drawWall(gc, x, y, size, base);
            case "ROCK" -> drawRock(gc, x, y, size, pad, base);
            case "FLAG" -> drawFlag(gc, x, y, size, pad, base);
            case "KEY" -> drawKey(gc, x, y, size, pad, base);
            case "DOOR" -> drawDoor(gc, x, y, size, pad, base);
            case "WATER" -> drawWater(gc, x, y, size, base);
            case "LAVA" -> drawLava(gc, x, y, size, base);
            default -> drawDefaultBlock(gc, x, y, size, pad, base);
        }
    }

    private void drawPlayer(GraphicsContext gc, double x, double y, double size, double pad, Color base) {
        // Glowing cyber node with visor eyes
        gc.setFill(Color.rgb(0, 240, 255, 0.22));
        gc.fillRoundRect(x + 1, y + 1, size - 2, size - 2, 8, 8);

        gc.setFill(base);
        gc.fillRoundRect(x + pad, y + pad, size - 2 * pad, size - 2 * pad, 7, 7);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(x + pad, y + pad, size - 2 * pad, size - 2 * pad, 7, 7);

        // Visor eyes
        gc.setFill(Color.rgb(10, 15, 25));
        double eyeY = y + size * 0.36;
        double eyeH = Math.max(2.5, size * 0.16);
        double eyeW = Math.max(2.5, size * 0.16);
        gc.fillRect(x + size * 0.26, eyeY, eyeW, eyeH);
        gc.fillRect(x + size * 0.58, eyeY, eyeW, eyeH);
    }

    private void drawWall(GraphicsContext gc, double x, double y, double size, Color base) {
        gc.setFill(base);
        gc.fillRect(x + 1, y + 1, size - 2, size - 2);
        gc.setStroke(Color.rgb(70, 88, 105));
        gc.setLineWidth(1.2);
        gc.strokeRect(x + 1.5, y + 1.5, size - 3, size - 3);
        // Inner circuit bevel
        gc.setStroke(Color.rgb(0, 240, 255, 0.18));
        gc.strokeLine(x + 4, y + size * 0.5, x + size - 4, y + size * 0.5);
    }

    private void drawRock(GraphicsContext gc, double x, double y, double size, double pad, Color base) {
        gc.setFill(base);
        gc.fillRoundRect(x + pad, y + pad, size - 2 * pad, size - 2 * pad, 10, 10);
        gc.setStroke(Color.rgb(255, 190, 90));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(x + pad, y + pad, size - 2 * pad, size - 2 * pad, 10, 10);
        // Inner diamond glyph
        double cx = x + size * 0.5;
        double cy = y + size * 0.5;
        double r = size * 0.22;
        gc.strokePolygon(
                new double[]{cx, cx + r, cx, cx - r},
                new double[]{cy - r, cy, cy + r, cy},
                4
        );
    }

    private void drawFlag(GraphicsContext gc, double x, double y, double size, double pad, Color base) {
        // Golden halo
        gc.setFill(Color.rgb(255, 215, 0, 0.18));
        gc.fillOval(x + 2, y + 2, size - 4, size - 4);

        // Pole
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2.0);
        double poleX = x + size * 0.3;
        gc.strokeLine(poleX, y + pad * 1.4, poleX, y + size - pad * 1.4);

        // Pennant triangle
        gc.setFill(base);
        gc.fillPolygon(
                new double[]{poleX, x + size - pad * 1.6, poleX},
                new double[]{y + pad * 1.5, y + size * 0.35, y + size * 0.56},
                3
        );
    }

    private void drawKey(GraphicsContext gc, double x, double y, double size, double pad, Color base) {
        gc.setStroke(base);
        gc.setLineWidth(Math.max(2.0, size * 0.08));
        double r = size * 0.18;
        gc.strokeOval(x + size * 0.22, y + size * 0.5 - r, r * 2, r * 2);
        gc.strokeLine(x + size * 0.22 + r * 2, y + size * 0.5, x + size - pad * 1.5, y + size * 0.5);
        gc.strokeLine(x + size * 0.72, y + size * 0.5, x + size * 0.72, y + size * 0.66);
        gc.strokeLine(x + size * 0.84, y + size * 0.5, x + size * 0.84, y + size * 0.64);
    }

    private void drawDoor(GraphicsContext gc, double x, double y, double size, double pad, Color base) {
        gc.setFill(Color.rgb(75, 18, 55));
        gc.fillRect(x + pad, y + pad, size - 2 * pad, size - 2 * pad);
        gc.setStroke(base);
        gc.setLineWidth(2.0);
        gc.strokeRect(x + pad, y + pad, size - 2 * pad, size - 2 * pad);
        // Firewall bars
        gc.strokeLine(x + size * 0.36, y + pad, x + size * 0.36, y + size - pad);
        gc.strokeLine(x + size * 0.64, y + pad, x + size * 0.64, y + size - pad);
        gc.setFill(Color.GOLD);
        gc.fillOval(x + size * 0.44, y + size * 0.44, size * 0.12, size * 0.12);
    }

    private void drawWater(GraphicsContext gc, double x, double y, double size, Color base) {
        gc.setFill(Color.rgb(0, 95, 195, 0.85));
        gc.fillRect(x + 1, y + 1, size - 2, size - 2);
        gc.setStroke(Color.rgb(90, 210, 255));
        gc.setLineWidth(1.4);
        gc.strokeLine(x + size * 0.18, y + size * 0.35, x + size * 0.48, y + size * 0.35);
        gc.strokeLine(x + size * 0.5, y + size * 0.65, x + size * 0.82, y + size * 0.65);
    }

    private void drawLava(GraphicsContext gc, double x, double y, double size, Color base) {
        gc.setFill(Color.rgb(175, 32, 18, 0.9));
        gc.fillRect(x + 1, y + 1, size - 2, size - 2);
        gc.setStroke(Color.rgb(255, 120, 40));
        gc.setLineWidth(1.5);
        gc.strokeRect(x + 2, y + 2, size - 4, size - 4);
        gc.strokeLine(x + size * 0.25, y + size * 0.25, x + size * 0.75, y + size * 0.75);
        gc.strokeLine(x + size * 0.75, y + size * 0.25, x + size * 0.25, y + size * 0.75);
    }

    private void drawDefaultBlock(GraphicsContext gc, double x, double y, double size, double pad, Color base) {
        gc.setFill(base);
        gc.fillRoundRect(x + pad, y + pad, size - 2 * pad, size - 2 * pad, 6, 6);
        gc.setStroke(Color.rgb(255, 255, 255, 0.7));
        gc.setLineWidth(1.2);
        gc.strokeRoundRect(x + pad, y + pad, size - 2 * pad, size - 2 * pad, 6, 6);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "TileSprite[" + name + "]";
    }
}
