package com.glitchgame.ui;

import com.glitchgame.solver.SearchTelemetry.SearchResult;
import com.glitchgame.solver.SearchTelemetry.SearchStep;
import com.glitchgame.solver.SearchTelemetry.StepKind;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.*;

/**
 * Interactive visual graph-search tree & DFS/BFS/A* trace renderer.
 * Displays node expansions, cycle pruning, defeat dead-ends, DFS backtracking, and the goal path.
 */
public class SearchTreeCanvas extends Canvas {
    private SearchResult currentResult;
    private int visibleSteps = 0;
    private Timeline animation;

    public SearchTreeCanvas(double width, double height) {
        super(width, height);
        renderEmpty();
    }

    public void setSearchResult(SearchResult result, boolean animate) {
        stopAnimation();
        this.currentResult = result;
        if (result == null || result.trace().isEmpty()) {
            this.visibleSteps = 0;
            renderEmpty();
            return;
        }

        if (!animate) {
            this.visibleSteps = result.trace().size();
            render();
            return;
        }

        this.visibleSteps = 1;
        int total = result.trace().size();
        int stepIncrement = Math.max(1, total / 60);
        this.animation = new Timeline(new KeyFrame(Duration.millis(24), e -> {
            visibleSteps = Math.min(total, visibleSteps + stepIncrement);
            render();
            if (visibleSteps >= total) {
                stopAnimation();
            }
        }));
        animation.setCycleCount(Timeline.INDEFINITE);
        animation.play();
    }

    public void stopAnimation() {
        if (animation != null) {
            animation.stop();
            animation = null;
        }
    }

    private void renderEmpty() {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();
        gc.setFill(Color.rgb(10, 14, 20));
        gc.fillRect(0, 0, w, h);
        gc.setStroke(Color.rgb(0, 240, 255, 0.35));
        gc.strokeRect(0.5, 0.5, w - 1, h - 1);

        gc.setFill(Color.rgb(110, 145, 165));
        gc.setFont(Font.font("Monospaced", 11));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText("RUN [DFS / BFS / A*] TO VISUALIZE", w / 2, h / 2 - 8);
        gc.fillText("SEARCH TREE, CYCLES & BACKTRACKING", w / 2, h / 2 + 10);
    }

    private void render() {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        gc.setFill(Color.rgb(10, 14, 20));
        gc.fillRect(0, 0, w, h);
        gc.setStroke(Color.rgb(0, 240, 255, 0.35));
        gc.strokeRect(0.5, 0.5, w - 1, h - 1);

        if (currentResult == null || currentResult.trace().isEmpty() || visibleSteps <= 0) {
            return;
        }

        List<SearchStep> steps = currentResult.trace().subList(0, Math.min(visibleSteps, currentResult.trace().size()));

        int maxDepth = 1;
        Map<Integer, List<SearchStep>> byDepth = new TreeMap<>();
        Map<Integer, SearchStep> byNodeId = new HashMap<>();

        for (SearchStep step : steps) {
            maxDepth = Math.max(maxDepth, step.depth());
            if (!byNodeId.containsKey(step.nodeId()) || step.kind() == StepKind.GOAL_FOUND) {
                byNodeId.put(step.nodeId(), step);
            }
            if (step.kind() != StepKind.BACKTRACK) {
                byDepth.computeIfAbsent(step.depth(), k -> new ArrayList<>()).add(step);
            }
        }

        double padX = 16;
        double padTop = 18;
        double padBottom = 24;
        double usableW = w - padX * 2;
        double usableH = h - padTop - padBottom;

        Map<Integer, double[]> coords = new HashMap<>();
        for (Map.Entry<Integer, List<SearchStep>> entry : byDepth.entrySet()) {
            int depth = entry.getKey();
            List<SearchStep> levelNodes = entry.getValue();
            double y = padTop + (maxDepth == 0 ? 0 : (depth / (double) maxDepth) * usableH);
            int count = levelNodes.size();
            for (int i = 0; i < count; i++) {
                double x = count == 1 ? w / 2.0 : padX + (i / (double) (count - 1)) * usableW;
                coords.putIfAbsent(levelNodes.get(i).nodeId(), new double[]{x, y});
            }
        }

        // Trace goal path if goal step is visible
        Set<Integer> goalPathNodes = new HashSet<>();
        SearchStep goalStep = null;
        for (SearchStep s : steps) {
            if (s.kind() == StepKind.GOAL_FOUND) {
                goalStep = s;
                break;
            }
        }
        if (goalStep != null) {
            int cursor = goalStep.nodeId();
            int guard = 0;
            while (cursor >= 0 && guard++ < 500) {
                goalPathNodes.add(cursor);
                SearchStep st = byNodeId.get(cursor);
                cursor = st != null ? st.parentId() : -1;
            }
        }

        // Draw edges
        for (SearchStep step : steps) {
            if (step.parentId() < 0) continue;
            double[] pCoord = coords.get(step.parentId());
            double[] cCoord = coords.get(step.nodeId());
            if (pCoord == null || cCoord == null) continue;

            boolean isGoalEdge = goalPathNodes.contains(step.nodeId()) && goalPathNodes.contains(step.parentId());
            if (isGoalEdge) {
                gc.setStroke(Color.rgb(57, 255, 20));
                gc.setLineWidth(2.2);
            } else {
                gc.setLineWidth(1.0);
                gc.setStroke(switch (step.kind()) {
                    case PRUNE_CYCLE -> Color.rgb(255, 191, 0, 0.45);
                    case PRUNE_DEFEAT, PRUNE_DEPTH -> Color.rgb(255, 45, 95, 0.55);
                    case BACKTRACK -> Color.rgb(255, 0, 255, 0.45);
                    default -> Color.rgb(0, 240, 255, 0.28);
                });
            }
            gc.strokeLine(pCoord[0], pCoord[1], cCoord[0], cCoord[1]);
        }

        // Draw nodes
        for (SearchStep step : steps) {
            double[] pt = coords.get(step.nodeId());
            if (pt == null) continue;

            boolean isGoal = goalPathNodes.contains(step.nodeId());
            double r = isGoal ? 3.5 : 2.2;
            Color c = isGoal ? Color.rgb(57, 255, 20) : switch (step.kind()) {
                case PRUNE_CYCLE -> Color.rgb(255, 191, 0);
                case PRUNE_DEFEAT, PRUNE_DEPTH -> Color.rgb(255, 45, 95);
                case BACKTRACK -> Color.rgb(255, 0, 255);
                case GOAL_FOUND -> Color.GOLD;
                default -> Color.rgb(0, 240, 255, 0.85);
            };
            gc.setFill(c);
            gc.fillOval(pt[0] - r, pt[1] - r, r * 2, r * 2);
        }

        // Live trace telemetry overlay
        SearchStep latest = steps.get(steps.size() - 1);
        gc.setFont(Font.font("Monospaced", 9.5));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.rgb(185, 220, 235, 0.9));
        gc.fillText(String.format("%s | STEP %d/%d | DEPTH %d | FRONTIER %d",
                currentResult.algorithm() == com.glitchgame.solver.SearchTelemetry.SearchAlgorithm.A_STAR
                        ? "A*" : currentResult.algorithm().name(),
                visibleSteps, currentResult.trace().size(), latest.depth(), latest.frontierSize()),
                8, 12);

        // Footer legend
        gc.setFont(Font.font("Monospaced", 9.5));
        gc.setTextAlign(TextAlignment.LEFT);
        double ly = h - 7;
        gc.setFill(Color.rgb(0, 240, 255));
        gc.fillText("●EXP", 8, ly);
        gc.setFill(Color.rgb(255, 191, 0));
        gc.fillText("●CYCLE", 58, ly);
        gc.setFill(Color.rgb(255, 45, 95));
        gc.fillText("●DEAD", 118, ly);
        gc.setFill(Color.rgb(255, 0, 255));
        gc.fillText("●BACK", 168, ly);
        gc.setFill(Color.rgb(57, 255, 20));
        gc.fillText("●GOAL", 220, ly);
    }
}
