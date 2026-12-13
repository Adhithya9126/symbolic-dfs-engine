package com.glitchgame.ui;

import com.glitchgame.core.entity.Entity;
import com.glitchgame.core.entity.EntityFactory;
import com.glitchgame.core.entity.EntityType;
import com.glitchgame.core.grid.Grid;
import com.glitchgame.core.grid.GridLayer;
import com.glitchgame.core.grid.Position;
import com.glitchgame.level.LevelData;
import com.glitchgame.level.LevelLoader;
import com.glitchgame.rendering.GridRenderer;
import com.glitchgame.rules.RuleEngine;
import com.glitchgame.solver.HintProvider;
import com.glitchgame.solver.SearchTelemetry.SearchAlgorithm;
import com.glitchgame.solver.SearchTelemetry.SearchResult;
import com.glitchgame.util.GameSettings;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

/**
 * Interactive Level Editor & Live DFS/BFS Solvability Lab.
 */
public class LevelEditorController {
    private final BorderPane root;
    private final Stage stage;
    private Grid grid;
    private final GridRenderer renderer;
    private RuleEngine ruleEngine;
    private final HintProvider hintProvider;
    private final Canvas canvas;
    private final SearchTreeCanvas treeCanvas;
    private final Label statusLabel;
    private final Label rulesLabel;

    private EntityType selectedBrush = EntityType.PLAYER;
    private boolean eraseMode = false;
    private Button activePaletteButton;

    public LevelEditorController(Stage stage) {
        this.stage = stage;
        this.grid = new Grid(15, 10);
        this.renderer = new GridRenderer(2);
        this.ruleEngine = new RuleEngine(grid);
        this.hintProvider = new HintProvider();
        this.canvas = new Canvas(660, 480);
        this.treeCanvas = new SearchTreeCanvas(290, 165);
        this.statusLabel = new Label("Paint tiles on the grid, then click [VALIDATE DFS].");
        this.rulesLabel = new Label("ACTIVE_RULES: [NONE]");

        seedStarterTemplate();
        this.root = createUI();
        renderBoard();
    }

    private void seedStarterTemplate() {
        grid.clear();
        for (int x = 0; x < grid.getWidth(); x++) {
            grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(x, 0)));
            grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(x, grid.getHeight() - 1)));
        }
        for (int y = 1; y < grid.getHeight() - 1; y++) {
            grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(0, y)));
            grid.addEntity(EntityFactory.createEntity(EntityType.WALL, new Position(grid.getWidth() - 1, y)));
        }
        grid.addEntity(EntityFactory.createEntity(EntityType.PLAYER, new Position(2, 2)));
        grid.addEntity(EntityFactory.createEntity(EntityType.FLAG, new Position(12, 7)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_PLAYER, new Position(2, 5)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(3, 5)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_YOU, new Position(4, 5)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_FLAG, new Position(8, 8)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_IS, new Position(9, 8)));
        grid.addEntity(EntityFactory.createEntity(EntityType.TEXT_WIN, new Position(10, 8)));
        ruleEngine.updateRules();
    }

    private BorderPane createUI() {
        BorderPane layout = new BorderPane();
        layout.setStyle("-fx-background-color: rgb(10, 12, 16);");

        // Top Bar
        HBox topBar = new HBox(12);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 16, 10, 16));
        topBar.setStyle("-fx-background-color: rgb(14, 18, 24); -fx-border-color: rgba(0,240,255,0.35); -fx-border-width: 0 0 1 0;");

        Label title = new Label("LEVEL EDITOR & DFS SOLVABILITY LAB");
        title.setStyle("-fx-text-fill: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        ComboBox<String> sizeSelector = new ComboBox<>();
        sizeSelector.getItems().addAll("12x9", "15x10", "18x12");
        sizeSelector.setValue("15x10");
        sizeSelector.setStyle("-fx-background-color: rgba(0,240,255,0.08); -fx-border-color: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-size: 11px;");
        sizeSelector.setOnAction(e -> {
            String[] parts = sizeSelector.getValue().split("x");
            resizeGrid(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
        });

        Button borderBtn = actionButton("BORDER WALLS", e -> {
            addBorderWalls();
            ruleEngine.updateRules();
            renderBoard();
        });
        Button clearBtn = actionButton("CLEAR", e -> {
            grid.clear();
            renderer.clearGhostPath();
            ruleEngine.updateRules();
            renderBoard();
        });
        Button templateBtn = actionButton("TEMPLATE", e -> {
            renderer.clearGhostPath();
            seedStarterTemplate();
            renderBoard();
        });
        Button importBtn = actionButton("IMPORT JSON", e -> importJson());
        Button exportBtn = actionButton("EXPORT JSON", e -> exportJson());
        Button playBtn = actionButton("TEST PLAY >", e -> testPlay());
        Button menuBtn = actionButton("MENU", e -> {
            hintProvider.shutdown();
            MainMenuController menu = new MainMenuController(stage);
            stage.getScene().setRoot(menu.getRoot());
        });

        topBar.getChildren().addAll(title, spacer, sizeSelector, borderBtn, templateBtn, clearBtn, importBtn, exportBtn, playBtn, menuBtn);

        // Left Palette
        VBox palette = createPalette();
        ScrollPane paletteScroll = new ScrollPane(palette);
        paletteScroll.setFitToWidth(true);
        paletteScroll.setPrefWidth(235);
        paletteScroll.setStyle("-fx-background: rgb(13, 17, 23); -fx-background-color: rgb(13, 17, 23); "
                + "-fx-border-color: rgba(0,240,255,0.35); -fx-border-width: 0 1 0 0;");

        // Center Canvas
        StackPane centerPane = new StackPane(canvas);
        centerPane.setStyle("-fx-background-color: rgb(10, 12, 16);");
        centerPane.widthProperty().addListener((o, a, b) -> {
            if (b.doubleValue() > 80) {
                canvas.setWidth(b.doubleValue() - 10);
                renderBoard();
            }
        });
        centerPane.heightProperty().addListener((o, a, b) -> {
            if (b.doubleValue() > 80) {
                canvas.setHeight(b.doubleValue() - 10);
                renderBoard();
            }
        });

        canvas.setOnMousePressed(e -> handleCanvasClick(e.getX(), e.getY(), e.getButton() == MouseButton.SECONDARY));
        canvas.setOnMouseDragged(e -> handleCanvasClick(e.getX(), e.getY(), e.getButton() == MouseButton.SECONDARY));

        // Right DFS Lab
        VBox labPanel = createDfsLabPanel();
        labPanel.setPrefWidth(320);

        // Bottom Rules Bar
        HBox bottomBar = new HBox(12);
        bottomBar.setPadding(new Insets(8, 16, 8, 16));
        bottomBar.setStyle("-fx-background-color: rgb(14, 18, 24); -fx-border-color: rgba(0,240,255,0.35); -fx-border-width: 1 0 0 0;");
        rulesLabel.setStyle("-fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        bottomBar.getChildren().add(rulesLabel);

        layout.setTop(topBar);
        layout.setLeft(paletteScroll);
        layout.setCenter(centerPane);
        layout.setRight(labPanel);
        layout.setBottom(bottomBar);
        return layout;
    }

    private VBox createPalette() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(12));
        box.setStyle("-fx-background-color: rgb(13, 17, 23);");

        Button eraserBtn = new Button("[X] ERASER");
        eraserBtn.setMaxWidth(Double.MAX_VALUE);
        stylePaletteBtn(eraserBtn, false, "#FF1493");
        eraserBtn.setOnAction(e -> {
            eraseMode = true;
            highlightPaletteButton(eraserBtn, "#FF1493");
        });

        Label entHdr = new Label("ENTITIES");
        entHdr.setStyle("-fx-text-fill: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-weight: bold;");
        FlowPane entFlow = new FlowPane(6, 6);
        EntityType[] entities = {
                EntityType.PLAYER, EntityType.WALL, EntityType.ROCK, EntityType.FLAG,
                EntityType.KEY, EntityType.DOOR, EntityType.WATER, EntityType.LAVA
        };
        for (EntityType type : entities) {
            Button b = createTileBrushButton(type.name(), type, "#00F0FF");
            if (type == EntityType.PLAYER) {
                activePaletteButton = b;
                stylePaletteBtn(b, true, "#00F0FF");
            }
            entFlow.getChildren().add(b);
        }

        Label textHdr = new Label("TEXT BLOCKS (RULES)");
        textHdr.setStyle("-fx-text-fill: #FF00FF; -fx-font-family: 'Monospaced'; -fx-font-weight: bold;");
        FlowPane textFlow = new FlowPane(6, 6);
        for (EntityType type : EntityType.values()) {
            if (type.isText()) {
                String accent = (type == EntityType.TEXT_IS || type == EntityType.TEXT_HAS || type == EntityType.TEXT_MAKE)
                        ? "#FF00FF" : "#39FF14";
                textFlow.getChildren().add(createTileBrushButton(type.getBaseName(), type, accent));
            }
        }

        box.getChildren().addAll(eraserBtn, entHdr, entFlow, textHdr, textFlow);
        return box;
    }

    private Button createTileBrushButton(String label, EntityType type, String accent) {
        Button btn = new Button(label);
        stylePaletteBtn(btn, false, accent);
        btn.setOnAction(e -> {
            eraseMode = false;
            selectedBrush = type;
            highlightPaletteButton(btn, accent);
        });
        return btn;
    }

    private void highlightPaletteButton(Button btn, String accent) {
        if (activePaletteButton != null) {
            stylePaletteBtn(activePaletteButton, false, "#00F0FF");
        }
        activePaletteButton = btn;
        stylePaletteBtn(btn, true, accent);
    }

    private void stylePaletteBtn(Button btn, boolean selected, String accent) {
        if (selected) {
            btn.setStyle("-fx-background-color: " + accent + "; -fx-text-fill: #0D0D0D; -fx-font-family: 'Monospaced'; "
                    + "-fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4 8; -fx-cursor: hand;");
        } else {
            btn.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-border-color: " + accent + "; "
                    + "-fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 11px; -fx-padding: 4 8; -fx-cursor: hand;");
        }
    }

    private VBox createDfsLabPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(12));
        panel.setStyle("-fx-background-color: rgb(13, 17, 23); -fx-border-color: rgba(0,240,255,0.35); -fx-border-width: 0 0 0 1;");

        Label hdr = new Label("> DFS / BFS VALIDATION LAB");
        hdr.setStyle("-fx-text-fill: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-size: 13px; -fx-font-weight: bold;");

        Button dfsBtn = actionButton("VALIDATE WITH DFS", e -> runValidation(SearchAlgorithm.DFS));
        Button bfsBtn = actionButton("OPTIMAL PATH (BFS)", e -> runValidation(SearchAlgorithm.BFS));
        dfsBtn.setMaxWidth(Double.MAX_VALUE);
        bfsBtn.setMaxWidth(Double.MAX_VALUE);

        statusLabel.setWrapText(true);
        statusLabel.setStyle("-fx-text-fill: #39FF14; -fx-font-family: 'Monospaced'; -fx-font-size: 11px; "
                + "-fx-background-color: rgb(10,14,20); -fx-padding: 8; -fx-border-color: rgba(57,255,20,0.3);");

        Label help = new Label("Left-click/drag on grid to place.\nRight/Eraser removes top layer.\nTest solvability live before exporting!");
        help.setWrapText(true);
        help.setStyle("-fx-text-fill: rgb(160,185,205); -fx-font-family: 'Monospaced'; -fx-font-size: 11px;");

        panel.getChildren().addAll(hdr, dfsBtn, bfsBtn, treeCanvas, statusLabel, help);
        return panel;
    }

    private void resizeGrid(int newWidth, int newHeight) {
        Grid resized = new Grid(newWidth, newHeight);
        for (Entity entity : grid.getAllEntities()) {
            Position p = entity.getPosition();
            if (resized.isValidPosition(p)) {
                resized.addEntity(entity.copy());
            }
        }
        this.grid = resized;
        this.ruleEngine = new RuleEngine(this.grid);
        this.ruleEngine.updateRules();
        renderer.clearGhostPath();
        renderBoard();
        statusLabel.setText("Resized grid to " + newWidth + "x" + newHeight + ".");
    }

    private void addBorderWalls() {
        for (int x = 0; x < grid.getWidth(); x++) {
            placeWallIfEmpty(new Position(x, 0));
            placeWallIfEmpty(new Position(x, grid.getHeight() - 1));
        }
        for (int y = 1; y < grid.getHeight() - 1; y++) {
            placeWallIfEmpty(new Position(0, y));
            placeWallIfEmpty(new Position(grid.getWidth() - 1, y));
        }
    }

    private void placeWallIfEmpty(Position pos) {
        if (grid.getEntitiesAt(pos, GridLayer.ENTITY).isEmpty()) {
            grid.addEntity(EntityFactory.createEntity(EntityType.WALL, pos));
        }
    }

    private void handleCanvasClick(double mouseX, double mouseY, boolean forceErase) {
        double canvasW = canvas.getWidth();
        double canvasH = canvas.getHeight();
        double margin = GameSettings.getInstance().isGridCoordinatesEnabled() ? 22.0 : 8.0;
        double tileSize = Math.floor(Math.min(
                (canvasW - margin * 2) / grid.getWidth(),
                (canvasH - margin * 2) / grid.getHeight()
        ));
        tileSize = Math.max(20, Math.min(64, tileSize));
        double originX = Math.floor((canvasW - grid.getWidth() * tileSize) / 2.0);
        double originY = Math.floor((canvasH - grid.getHeight() * tileSize) / 2.0);

        int gx = (int) Math.floor((mouseX - originX) / tileSize);
        int gy = (int) Math.floor((mouseY - originY) / tileSize);
        Position pos = new Position(gx, gy);
        if (!grid.isValidPosition(pos)) {
            return;
        }

        if (eraseMode || forceErase) {
            for (Entity text : grid.getEntitiesAt(pos, GridLayer.TEXT)) {
                grid.removeEntity(text);
            }
            for (Entity ent : grid.getEntitiesAt(pos, GridLayer.ENTITY)) {
                grid.removeEntity(ent);
            }
        } else {
            Entity created = EntityFactory.createEntity(selectedBrush, pos);
            for (Entity existing : grid.getEntitiesAt(pos, created.getLayer())) {
                grid.removeEntity(existing);
            }
            grid.addEntity(created);
        }

        renderer.clearGhostPath();
        ruleEngine.updateRules();
        renderBoard();
    }

    private void runValidation(SearchAlgorithm algo) {
        statusLabel.setText("Running " + algo.name() + " state-space search...");
        hintProvider.solveWith(grid, algo).thenAccept(res -> Platform.runLater(() -> {
            treeCanvas.setSearchResult(res, true);
            if (res.solvable()) {
                renderer.setGhostPath(grid, res.solution());
                statusLabel.setText(String.format(
                        "SOLVABLE (%s)!\nMoves: %d | States: %d\nCycles pruned: %d | Time: %dms",
                        algo.name(), res.solutionLength(), res.statesExplored(), res.cyclesPruned(), res.elapsedMs()));
            } else {
                renderer.clearGhostPath();
                statusLabel.setText(String.format(
                        "UNSOLVABLE within limit (%s).\nStates explored: %d | Cycles: %d | Dead ends: %d",
                        algo.name(), res.statesExplored(), res.cyclesPruned(), res.deadEndsPruned()));
            }
            renderBoard();
        }));
    }

    private void testPlay() {
        hintProvider.shutdown();
        treeCanvas.stopAnimation();
        GameViewController playView = new GameViewController(
                stage, grid, "Custom Lab Level", "Custom DFS Lab",
                () -> {
                    LevelEditorController backEditor = new LevelEditorController(stage);
                    stage.getScene().setRoot(backEditor.getRoot());
                });
        stage.getScene().setRoot(playView.getRoot());
    }

    private void exportJson() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Level JSON");
        chooser.setInitialFileName("custom_level.json");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        File file = chooser.showSaveDialog(stage);
        if (file != null) {
            try {
                LevelLoader loader = new LevelLoader();
                LevelData data = loader.exportGridToLevelData(grid, 99, "Custom Level", "Created in DFS Lab");
                loader.saveLevel(data, file.toPath());
                statusLabel.setText("Saved level to:\n" + file.getName());
            } catch (Exception ex) {
                statusLabel.setText("Export failed: " + ex.getMessage());
            }
        }
    }

    private void importJson() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Import Level JSON");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        File file = chooser.showOpenDialog(stage);
        if (file != null) {
            try {
                LevelLoader loader = new LevelLoader();
                LevelData data = loader.loadLevelFromFile(file.toPath());
                Grid loaded = loader.createGridFromLevel(data);
                grid.clear();
                for (Entity e : loaded.getAllEntities()) {
                    grid.addEntity(e);
                }
                ruleEngine.updateRules();
                renderer.clearGhostPath();
                renderBoard();
                statusLabel.setText("Loaded: " + data.name());
            } catch (Exception ex) {
                statusLabel.setText("Import failed: " + ex.getMessage());
            }
        }
    }

    private void renderBoard() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        renderer.forceRepaint();
        renderer.render(grid, gc, canvas.getWidth(), canvas.getHeight());

        StringBuilder sb = new StringBuilder("ACTIVE_RULES: ");
        if (grid.getActiveRules().isEmpty()) {
            sb.append("[NONE]");
        } else {
            grid.getActiveRules().forEach(r -> sb.append("[").append(r).append("] "));
        }
        rulesLabel.setText(sb.toString().trim());
    }

    private Button actionButton(String text, javafx.event.EventHandler<javafx.event.ActionEvent> handler) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: rgba(0,240,255,0.08); -fx-border-color: #00F0FF; "
                + "-fx-text-fill: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-size: 11px; -fx-padding: 6 10; -fx-cursor: hand;");
        b.setOnAction(handler);
        return b;
    }

    public BorderPane getRoot() {
        return root;
    }
}
