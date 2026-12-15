package com.glitchgame.ui;

import com.glitchgame.core.grid.Direction;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.level.LevelData;
import com.glitchgame.level.LevelLoader;
import com.glitchgame.level.LevelManager;
import com.glitchgame.movement.MoveCommand;
import com.glitchgame.movement.MovementSystem;
import com.glitchgame.rendering.GridRenderer;
import com.glitchgame.rules.RuleEngine;
import com.glitchgame.solver.HintProvider;
import com.glitchgame.solver.SearchTelemetry.SearchAlgorithm;
import com.glitchgame.solver.SearchTelemetry.SearchResult;
import com.glitchgame.util.GameSettings;
import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;

/**
 * Main gameplay view controller with integrated AI & DFS/BFS/A* Graph Search Inspector.
 */
public class GameViewController {
    private final BorderPane root;
    private final Stage stage;
    private final Canvas canvas;
    private final Grid grid;
    private final GridRenderer renderer;
    private final MovementSystem movementSystem;
    private final RuleEngine ruleEngine;
    private final HistoryManagerWrapper history;
    private final HintProvider hintProvider;
    private final LevelManager levelManager;
    private final LevelData levelData;
    private final boolean customMode;
    private final Runnable customBackAction;

    private final Text sectorText;
    private final Text moveCountText;
    private final Text statusText;
    private final Text rulesText;
    private final Label aiConceptLabel;
    private final Label aiTelemetryLabel;
    private final Label aiComparisonLabel;
    private final SearchTreeCanvas searchTreeCanvas;

    private AnimationTimer gameLoopTimer;
    private Timeline aiPlaybackTimeline;
    private SearchAlgorithm selectedAlgorithm = SearchAlgorithm.DFS;
    private SearchResult lastSearchResult;
    private boolean isPaused;
    private boolean defeatPending;

    public GameViewController(Stage stage, LevelManager levelManager) {
        this(stage, levelManager, null, null, null, null);
    }

    /**
     * Constructor for launching a custom grid directly (e.g., from Level Editor Test Play).
     */
    public GameViewController(Stage stage, Grid customGrid, String title, String conceptTag, Runnable onBack) {
        this(stage, new LevelManager(), customGrid, title, conceptTag, onBack);
    }

    private GameViewController(Stage stage, LevelManager levelManager, Grid customGrid,
                               String customTitle, String customConcept, Runnable customBackAction) {
        this.stage = stage;
        this.levelManager = levelManager;
        this.customMode = customGrid != null;
        this.customBackAction = customBackAction;
        this.isPaused = false;
        this.defeatPending = false;

        if (customGrid != null) {
            this.grid = customGrid.deepCopy();
            this.levelData = new LevelData(0, customTitle != null ? customTitle : "Custom Sector",
                    "Custom level test run", this.grid.getWidth(), this.grid.getHeight(),
                    List.of(), List.of(), 20, customConcept != null ? customConcept : "Custom DFS Lab", null);
        } else {
            LevelLoader loader = levelManager.getLevelLoader();
            LevelData loadedData = loader.loadLevel(levelManager.getCurrentLevel());
            Grid loadedGrid = loadedData != null ? loader.createGridFromLevel(loadedData) : null;
            if (loadedGrid == null) {
                this.grid = createFallbackLevel();
                this.levelData = new LevelData(levelManager.getCurrentLevel(), "Fallback Sector",
                        "Fallback test grid", 15, 10, List.of(), List.of());
            } else {
                this.grid = loadedGrid;
                this.levelData = loadedData;
            }
        }

        this.canvas = new Canvas(860, 580);
        this.renderer = new GridRenderer(2);
        this.movementSystem = new MovementSystem(grid);
        this.ruleEngine = new RuleEngine(grid);
        this.history = new HistoryManagerWrapper();
        this.hintProvider = new HintProvider();

        grid.addObserver(renderer);
        ruleEngine.updateRules();

        String sectorLabel = customMode
                ? "CUSTOM // " + levelData.name().toUpperCase()
                : String.format("SECTOR %02d // %s", levelManager.getCurrentLevel(), levelData.name().toUpperCase());
        this.sectorText = createHUDText(sectorLabel, Color.rgb(0, 240, 255));
        this.moveCountText = createHUDText("MOVES: 000 / PAR: " + String.format("%03d", levelData.effectiveParMoves()), Color.rgb(57, 255, 20));
        this.statusText = createHUDText("STATUS: SOLVING", Color.rgb(0, 255, 255));
        this.rulesText = createHUDText("ACTIVE_RULES: ", Color.rgb(240, 240, 240));

        this.aiConceptLabel = new Label(selectedAlgorithm.getConceptSummary());
        this.aiTelemetryLabel = new Label("Ready. Press [RUN AI] or [H] for Hint.");
        this.aiComparisonLabel = new Label("Click [COMPARE ALL] to benchmark DFS vs BFS vs A*.");
        this.searchTreeCanvas = new SearchTreeCanvas(328, 175);

        this.root = createGameLayout();
        updateHUD();
        setupInputHandling();
        startGameLoop();
    }

    private Grid createFallbackLevel() {
        Grid testGrid = new Grid(15, 10);
        for (int x = 0; x < 15; x++) {
            testGrid.addEntity(com.glitchgame.core.entity.EntityFactory.createEntity(
                    com.glitchgame.core.entity.EntityType.WALL, new com.glitchgame.core.grid.Position(x, 0)));
            testGrid.addEntity(com.glitchgame.core.entity.EntityFactory.createEntity(
                    com.glitchgame.core.entity.EntityType.WALL, new com.glitchgame.core.grid.Position(x, 9)));
        }
        for (int y = 1; y < 9; y++) {
            testGrid.addEntity(com.glitchgame.core.entity.EntityFactory.createEntity(
                    com.glitchgame.core.entity.EntityType.WALL, new com.glitchgame.core.grid.Position(0, y)));
            testGrid.addEntity(com.glitchgame.core.entity.EntityFactory.createEntity(
                    com.glitchgame.core.entity.EntityType.WALL, new com.glitchgame.core.grid.Position(14, y)));
        }
        testGrid.addEntity(com.glitchgame.core.entity.EntityFactory.createEntity(
                com.glitchgame.core.entity.EntityType.PLAYER, new com.glitchgame.core.grid.Position(2, 2)));
        testGrid.addEntity(com.glitchgame.core.entity.EntityFactory.createEntity(
                com.glitchgame.core.entity.EntityType.FLAG, new com.glitchgame.core.grid.Position(12, 7)));
        return testGrid;
    }

    private BorderPane createGameLayout() {
        BorderPane layout = new BorderPane();
        layout.setStyle("-fx-background-color: rgb(10, 12, 16);");

        // Top Telemetry Bar
        HBox topHUD = new HBox(18);
        topHUD.setAlignment(Pos.CENTER_LEFT);
        topHUD.setPadding(new Insets(10, 16, 10, 16));
        topHUD.setStyle("-fx-background-color: rgb(14, 18, 24); -fx-border-color: rgba(0,240,255,0.35); -fx-border-width: 0 0 1 0;");

        Label conceptPill = new Label("AI CONCEPT: " + levelData.effectiveConceptTag());
        conceptPill.setStyle("-fx-text-fill: #FF00FF; -fx-font-family: 'Monospaced'; -fx-font-size: 12px; "
                + "-fx-border-color: rgba(255,0,255,0.5); -fx-padding: 3 8; -fx-background-color: rgba(255,0,255,0.08);");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button undoBtn = createCompactButton("UNDO [Z]", e -> performUndo());
        Button redoBtn = createCompactButton("REDO [Y]", e -> performRedo());
        Button resetBtn = createCompactButton("RESET [R]", e -> restartLevel());
        Button backBtn = createCompactButton(customMode ? "EDITOR [ESC]" : "MENU [ESC]", e -> returnToMenu());

        topHUD.getChildren().addAll(sectorText, conceptPill, moveCountText, statusText, spacer, undoBtn, redoBtn, resetBtn, backBtn);

        // Center Canvas Pane (dynamically scales with available area)
        StackPane centerPane = new StackPane(canvas);
        centerPane.setStyle("-fx-background-color: rgb(10, 12, 16);");
        centerPane.widthProperty().addListener((obs, oldV, newV) -> {
            if (newV.doubleValue() > 100) {
                canvas.setWidth(newV.doubleValue() - 12);
                renderer.forceRepaint();
            }
        });
        centerPane.heightProperty().addListener((obs, oldV, newV) -> {
            if (newV.doubleValue() > 100) {
                canvas.setHeight(newV.doubleValue() - 12);
                renderer.forceRepaint();
            }
        });

        // Right Sidebar: AI & DFS/BFS/A* Inspector
        VBox aiSidebar = createAISidebar();
        ScrollPane sidebarScroll = new ScrollPane(aiSidebar);
        sidebarScroll.setFitToWidth(true);
        sidebarScroll.setFocusTraversable(false);
        sidebarScroll.setPrefWidth(365);
        sidebarScroll.setStyle("-fx-background: rgb(13, 17, 23); -fx-background-color: rgb(13, 17, 23); "
                + "-fx-border-color: rgba(0,240,255,0.35); -fx-border-width: 0 0 0 1;");

        // Bottom HUD (active rules + mission hint + controls)
        VBox bottomHUD = new VBox(4);
        bottomHUD.setPadding(new Insets(8, 16, 8, 16));
        bottomHUD.setStyle("-fx-background-color: rgb(14, 18, 24); -fx-border-color: rgba(0,240,255,0.35); -fx-border-width: 1 0 0 0;");

        Label missionDesc = new Label("OBJECTIVE: " + levelData.description()
                + "   |   CONTROLS: WASD/Arrows Move • Z/Y Undo/Redo • H Hint • R Reset • ESC Exit");
        missionDesc.setStyle("-fx-text-fill: rgb(145, 175, 195); -fx-font-family: 'Monospaced'; -fx-font-size: 11.5px;");
        rulesText.setFont(Font.font("Monospaced", FontWeight.BOLD, 13));
        bottomHUD.getChildren().addAll(rulesText, missionDesc);

        layout.setTop(topHUD);
        layout.setCenter(centerPane);
        layout.setRight(sidebarScroll);
        layout.setBottom(bottomHUD);

        return layout;
    }

    private VBox createAISidebar() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(12));
        panel.setStyle("-fx-background-color: rgb(13, 17, 23);");

        Label header = new Label("> AI & GRAPH SEARCH INSPECTOR");
        header.setStyle("-fx-text-fill: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-size: 14px; -fx-font-weight: bold;");

        // Algorithm Selector
        ToggleGroup algoGroup = new ToggleGroup();
        ToggleButton dfsBtn = createAlgoToggle("DFS", SearchAlgorithm.DFS, algoGroup, true);
        ToggleButton bfsBtn = createAlgoToggle("BFS", SearchAlgorithm.BFS, algoGroup, false);
        ToggleButton aStarBtn = createAlgoToggle("A*", SearchAlgorithm.A_STAR, algoGroup, false);
        HBox algoBar = new HBox(6, dfsBtn, bfsBtn, aStarBtn);

        aiConceptLabel.setWrapText(true);
        aiConceptLabel.setStyle("-fx-text-fill: rgb(175, 205, 220); -fx-font-family: 'Monospaced'; -fx-font-size: 11px; "
                + "-fx-background-color: rgba(0,240,255,0.06); -fx-padding: 6; -fx-border-color: rgba(0,240,255,0.22);");

        // Primary AI Actions
        Button hintBtn = createCompactButton("HINT [H]", e -> requestHint());
        Button solveBtn = createCompactButton("SOLVE & TRACE", e -> runSelectedSolver());
        Button playAiBtn = createCompactButton("PLAY AI", e -> playAISolution());
        Button clearPathBtn = createCompactButton("CLEAR", e -> clearAIOverlay());

        HBox actionRow1 = new HBox(6, hintBtn, solveBtn);
        HBox actionRow2 = new HBox(6, playAiBtn, clearPathBtn);
        HBox.setHgrow(hintBtn, Priority.ALWAYS);
        HBox.setHgrow(solveBtn, Priority.ALWAYS);
        HBox.setHgrow(playAiBtn, Priority.ALWAYS);
        HBox.setHgrow(clearPathBtn, Priority.ALWAYS);
        hintBtn.setMaxWidth(Double.MAX_VALUE);
        solveBtn.setMaxWidth(Double.MAX_VALUE);
        playAiBtn.setMaxWidth(Double.MAX_VALUE);
        clearPathBtn.setMaxWidth(Double.MAX_VALUE);

        Label treeHeader = new Label("SEARCH TREE / BACKTRACKING TRACE");
        treeHeader.setStyle("-fx-text-fill: #FF00FF; -fx-font-family: 'Monospaced'; -fx-font-size: 11px; -fx-font-weight: bold;");

        aiTelemetryLabel.setWrapText(true);
        aiTelemetryLabel.setStyle("-fx-text-fill: #39FF14; -fx-font-family: 'Monospaced'; -fx-font-size: 11px; "
                + "-fx-background-color: rgba(10, 14, 20, 0.9); -fx-padding: 8; -fx-border-color: rgba(57,255,20,0.3);");

        Button compareBtn = createCompactButton("COMPARE DFS vs BFS vs A*", e -> runAlgorithmComparison());
        compareBtn.setMaxWidth(Double.MAX_VALUE);

        Button guideBtn = createCompactButton("CONCEPT GUIDE [?]", e -> showConceptGuide());
        guideBtn.setMaxWidth(Double.MAX_VALUE);

        aiComparisonLabel.setWrapText(true);
        aiComparisonLabel.setStyle("-fx-text-fill: rgb(220, 230, 240); -fx-font-family: 'Monospaced'; -fx-font-size: 10.5px; "
                + "-fx-background-color: rgba(10, 14, 20, 0.9); -fx-padding: 8; -fx-border-color: rgba(255,215,0,0.3);");

        panel.getChildren().addAll(
                header, algoBar, aiConceptLabel,
                actionRow1, actionRow2,
                treeHeader, searchTreeCanvas,
                aiTelemetryLabel,
                compareBtn, guideBtn, aiComparisonLabel
        );
        return panel;
    }

    private ToggleButton createAlgoToggle(String label, SearchAlgorithm algo, ToggleGroup group, boolean selected) {
        ToggleButton btn = new ToggleButton(label);
        btn.setToggleGroup(group);
        btn.setSelected(selected);
        btn.setFocusTraversable(false);
        btn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btn, Priority.ALWAYS);
        applyToggleStyle(btn, selected);

        btn.selectedProperty().addListener((obs, was, isNow) -> {
            applyToggleStyle(btn, isNow);
            if (isNow) {
                selectedAlgorithm = algo;
                aiConceptLabel.setText(algo.getConceptSummary());
                root.requestFocus();
            }
        });
        return btn;
    }

    private void applyToggleStyle(ToggleButton btn, boolean selected) {
        if (selected) {
            btn.setStyle("-fx-background-color: #00F0FF; -fx-text-fill: #0D0D0D; -fx-font-family: 'Monospaced'; "
                    + "-fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 6 10; -fx-cursor: hand;");
        } else {
            btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #00F0FF; -fx-border-color: #00F0FF; "
                    + "-fx-font-family: 'Monospaced'; -fx-font-size: 12px; -fx-padding: 6 10; -fx-cursor: hand;");
        }
    }

    private Button createCompactButton(String text, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button btn = new Button(text);
        btn.setFocusTraversable(false);
        btn.setStyle("-fx-background-color: rgba(0, 240, 255, 0.08); -fx-border-color: #00F0FF; -fx-border-width: 1px; "
                + "-fx-text-fill: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-size: 11px; -fx-padding: 5 9; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #00F0FF; -fx-border-color: #00F0FF; -fx-border-width: 1px; "
                + "-fx-text-fill: #0D0D0D; -fx-font-family: 'Monospaced'; -fx-font-size: 11px; -fx-padding: 5 9; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: rgba(0, 240, 255, 0.08); -fx-border-color: #00F0FF; -fx-border-width: 1px; "
                + "-fx-text-fill: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-size: 11px; -fx-padding: 5 9; -fx-cursor: hand;"));
        btn.setOnAction(e -> {
            action.handle(e);
            root.requestFocus();
        });
        return btn;
    }

    private Text createHUDText(String text, Color color) {
        Text hudText = new Text(text);
        hudText.setFont(Font.font("Monospaced", FontWeight.BOLD, 14));
        hudText.setFill(color);
        return hudText;
    }

    private void setupInputHandling() {
        root.setOnKeyPressed(event -> {
            if (isPaused || defeatPending) {
                if (event.getCode() == KeyCode.ESCAPE) {
                    returnToMenu();
                }
                return;
            }

            Direction direction = null;
            KeyCode code = event.getCode();
            if (code == KeyCode.UP || code == KeyCode.W) direction = Direction.UP;
            else if (code == KeyCode.DOWN || code == KeyCode.S) direction = Direction.DOWN;
            else if (code == KeyCode.LEFT || code == KeyCode.A) direction = Direction.LEFT;
            else if (code == KeyCode.RIGHT || code == KeyCode.D) direction = Direction.RIGHT;
            else if (code == KeyCode.Z) {
                performUndo();
                return;
            } else if (code == KeyCode.Y) {
                performRedo();
                return;
            } else if (code == KeyCode.R) {
                restartLevel();
                return;
            } else if (code == KeyCode.H) {
                requestHint();
                return;
            } else if (code == KeyCode.ESCAPE) {
                returnToMenu();
                return;
            }

            if (direction != null) {
                stopAIPlayback();
                executePlayerMove(direction);
            }
        });

        root.setFocusTraversable(true);
        Platform.runLater(root::requestFocus);
    }

    private void executePlayerMove(Direction direction) {
        MoveCommand cmd = new MoveCommand(grid, direction, movementSystem, ruleEngine);
        history.manager.executeCommand(cmd);
        if (!cmd.isEffective()) {
            return;
        }
        renderer.clearGhostPath();
        updateHUD();

        if (grid.isVictoryConditionMet()) {
            handleVictory();
        } else if (grid.isDefeatConditionMet() || !grid.hasControllableEntities()) {
            handleDefeat();
        }
    }

    private void performUndo() {
        stopAIPlayback();
        if (history.manager.undo()) {
            renderer.clearGhostPath();
            statusText.setText("STATUS: SOLVING");
            statusText.setFill(Color.rgb(0, 255, 255));
            updateHUD();
        }
    }

    private void performRedo() {
        stopAIPlayback();
        if (history.manager.redo()) {
            renderer.clearGhostPath();
            updateHUD();
        }
    }

    private void requestHint() {
        aiTelemetryLabel.setText("Computing optimal BFS hint...");
        hintProvider.solveWith(grid, SearchAlgorithm.BFS).thenAccept(result -> Platform.runLater(() -> {
            this.lastSearchResult = result;
            searchTreeCanvas.setSearchResult(result, true);
            if (result.solvable() && !result.solution().isEmpty()) {
                Direction nextDir = result.solution().get(0);
                renderer.setGhostPath(grid, result.solution());
                aiTelemetryLabel.setText(String.format(
                        "HINT: Move %s\nOptimal remaining: %d moves\nConcept Tip: %s",
                        nextDir, result.solutionLength(), levelData.effectiveAiHint()));
            } else {
                renderer.clearGhostPath();
                aiTelemetryLabel.setText("UNSOLVABLE from current state! Press [Z] to Undo or [R] to Reset.");
            }
        }));
    }

    private void runSelectedSolver() {
        aiTelemetryLabel.setText("Running " + selectedAlgorithm.getDisplayName() + "...");
        hintProvider.solveWith(grid, selectedAlgorithm).thenAccept(result -> Platform.runLater(() -> {
            this.lastSearchResult = result;
            searchTreeCanvas.setSearchResult(result, true);
            if (result.solvable()) {
                renderer.setGhostPath(grid, result.solution());
                aiTelemetryLabel.setText(formatTelemetry(result));
            } else {
                renderer.clearGhostPath();
                aiTelemetryLabel.setText(String.format(
                        "%s: No solution found.\nStates: %d | Cycles pruned: %d | Dead ends: %d\nTry [Z] Undo!",
                        result.algorithm().name(), result.statesExplored(),
                        result.cyclesPruned(), result.deadEndsPruned()));
            }
        }));
    }

    private void playAISolution() {
        stopAIPlayback();
        aiTelemetryLabel.setText("Computing path for " + selectedAlgorithm.name() + " auto-play...");
        hintProvider.solveWith(grid, selectedAlgorithm).thenAccept(result -> Platform.runLater(() -> {
            this.lastSearchResult = result;
            searchTreeCanvas.setSearchResult(result, false);
            if (!result.solvable() || result.solution().isEmpty()) {
                aiTelemetryLabel.setText("Cannot auto-play: state appears unsolvable.");
                return;
            }
            renderer.setGhostPath(grid, result.solution());
            aiTelemetryLabel.setText(formatTelemetry(result));

            List<Direction> moves = result.solution();
            final int[] idx = {0};
            int delay = GameSettings.getInstance().getAiStepDelayMs();
            aiPlaybackTimeline = new Timeline(new KeyFrame(Duration.millis(delay), e -> {
                if (idx[0] < moves.size() && !isPaused) {
                    executePlayerMove(moves.get(idx[0]++));
                } else {
                    stopAIPlayback();
                }
            }));
            aiPlaybackTimeline.setCycleCount(moves.size());
            aiPlaybackTimeline.play();
        }));
    }

    private void runAlgorithmComparison() {
        aiComparisonLabel.setText("Benchmarking DFS vs BFS vs A*...");
        hintProvider.compareAlgorithms(grid).thenAccept(results -> Platform.runLater(() -> {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%-6s %-6s %-7s %-6s %-5s\n", "ALGO", "MOVES", "STATES", "CYCLE", "TIME"));
            sb.append("------------------------------------\n");
            for (SearchResult r : results) {
                String movesStr = r.solvable() ? String.valueOf(r.solutionLength()) : "FAIL";
                sb.append(String.format("%-6s %-6s %-7d %-6d %dms\n",
                        r.algorithm() == SearchAlgorithm.A_STAR ? "A*" : r.algorithm().name(),
                        movesStr, r.statesExplored(), r.cyclesPruned(), r.elapsedMs()));
            }
            aiComparisonLabel.setText(sb.toString().trim());
        }));
    }

    private String formatTelemetry(SearchResult r) {
        StringBuilder pathPreview = new StringBuilder();
        int limit = Math.min(8, r.solution().size());
        for (int i = 0; i < limit; i++) {
            if (i > 0) pathPreview.append("→");
            pathPreview.append(r.solution().get(i).name().charAt(0));
        }
        if (r.solution().size() > limit) pathPreview.append("…");

        return String.format(
                "%s SOLVED in %d moves (%dms)\nStates: %d | MaxDepth: %d | MaxFrontier: %d\nCycles Pruned: %d | Dead Ends: %d\nPath: %s",
                r.algorithm().name(), r.solutionLength(), r.elapsedMs(),
                r.statesExplored(), r.maxDepthReached(), r.maxFrontierSize(),
                r.cyclesPruned(), r.deadEndsPruned(), pathPreview);
    }

    private void clearAIOverlay() {
        stopAIPlayback();
        renderer.clearGhostPath();
        searchTreeCanvas.setSearchResult(null, false);
        aiTelemetryLabel.setText("Overlay cleared.");
    }

    private void showConceptGuide() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("AI & Graph Search Concept Guide");
        alert.setHeaderText(String.format("Sector %02d: %s — %s",
                levelData.levelNumber(), levelData.name(), levelData.effectiveConceptTag()));
        alert.setContentText(
                "MISSION STRATEGY:\n" + levelData.effectiveAiHint() + "\n\n"
                + "HOW THE ENGINE MODELS THIS PUZZLE:\n"
                + "• State (S): Grid entity positions + active parsed rules.\n"
                + "• Actions (A): UP, DOWN, LEFT, RIGHT (atomic multi-layer push).\n"
                + "• Cycle Pruning: Canonical state hashing skips repeated states.\n"
                + "• DFS (IDDFS): Explores deep branches first with stack backtracking.\n"
                + "• BFS: Level-order FIFO queue guaranteeing minimum moves.\n"
                + "• A*: Minimizes f(n) = g(n) + Manhattan(YOU, WIN/Target)."
        );
        alert.initOwner(stage);
        alert.showAndWait();
        root.requestFocus();
    }

    private void startGameLoop() {
        this.gameLoopTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                GraphicsContext gc = canvas.getGraphicsContext2D();
                renderer.render(grid, gc, canvas.getWidth(), canvas.getHeight());
            }
        };
        gameLoopTimer.start();
    }

    private void cleanupTimers() {
        stopAIPlayback();
        searchTreeCanvas.stopAnimation();
        if (gameLoopTimer != null) {
            gameLoopTimer.stop();
        }
    }

    private void stopAIPlayback() {
        if (aiPlaybackTimeline != null) {
            aiPlaybackTimeline.stop();
            aiPlaybackTimeline = null;
        }
    }

    private void updateHUD() {
        moveCountText.setText(String.format("MOVES: %03d / PAR: %03d",
                grid.getMoveCount(), levelData.effectiveParMoves()));

        StringBuilder rulesStr = new StringBuilder("ACTIVE_RULES: ");
        if (grid.getActiveRules().isEmpty()) {
            rulesStr.append("[NONE]");
        } else {
            grid.getActiveRules().forEach(rule -> rulesStr.append("[").append(rule).append("] "));
        }
        rulesText.setText(rulesStr.toString().trim());
    }

    private void handleVictory() {
        isPaused = true;
        stopAIPlayback();
        statusText.setText("STATUS: VICTORY!");
        statusText.setFill(Color.rgb(57, 255, 20));

        PauseTransition delay = new PauseTransition(Duration.millis(750));
        delay.setOnFinished(e -> {
            cleanupTimers();
            hintProvider.shutdown();
            if (customMode) {
                if (customBackAction != null) {
                    customBackAction.run();
                } else {
                    returnToMenu();
                }
            } else {
                VictoryScreenController victoryScreen = new VictoryScreenController(
                        stage, levelManager, grid.getMoveCount(), levelData.effectiveParMoves(),
                        this::restartLevel, this::returnToMenu, this::nextLevel);
                stage.getScene().setRoot(victoryScreen.getRoot());
            }
        });
        delay.play();
    }

    private void handleDefeat() {
        if (defeatPending) return;
        defeatPending = true;
        stopAIPlayback();
        statusText.setText("STATUS: CORRUPTED (DEFEAT)");
        statusText.setFill(Color.rgb(255, 45, 95));

        if (!GameSettings.getInstance().isAutoUndoOnDefeat()) {
            defeatPending = false;
            return;
        }

        PauseTransition delay = new PauseTransition(Duration.millis(550));
        delay.setOnFinished(e -> {
            if (history.manager.canUndo()) {
                history.manager.undo();
                statusText.setText("STATUS: SOLVING");
                statusText.setFill(Color.rgb(0, 255, 255));
                updateHUD();
            }
            defeatPending = false;
        });
        delay.play();
    }

    private void restartLevel() {
        cleanupTimers();
        hintProvider.shutdown();
        if (customMode && customBackAction != null) {
            customBackAction.run();
            return;
        }
        GameViewController newGameView = new GameViewController(stage, levelManager);
        stage.getScene().setRoot(newGameView.getRoot());
    }

    private void nextLevel() {
        cleanupTimers();
        hintProvider.shutdown();
        if (levelManager.nextLevel()) {
            GameViewController newGameView = new GameViewController(stage, levelManager);
            stage.getScene().setRoot(newGameView.getRoot());
        } else {
            returnToMenu();
        }
    }

    private void returnToMenu() {
        cleanupTimers();
        hintProvider.shutdown();
        if (customMode && customBackAction != null) {
            customBackAction.run();
            return;
        }
        MainMenuController mainMenu = new MainMenuController(stage);
        stage.getScene().setRoot(mainMenu.getRoot());
    }

    public BorderPane getRoot() {
        return root;
    }

    private static final class HistoryManagerWrapper {
        final com.glitchgame.history.HistoryManager manager = new com.glitchgame.history.HistoryManager();
    }
}
