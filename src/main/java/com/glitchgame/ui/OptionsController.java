package com.glitchgame.ui;

import com.glitchgame.util.GameSettings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Options & AI Concepts reference screen.
 */
public class OptionsController {
    private final BorderPane root;
    private final Stage stage;

    public OptionsController(Stage stage) {
        this.stage = stage;
        this.root = createUI();
    }

    private BorderPane createUI() {
        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(28));
        layout.setStyle("-fx-background-color: rgb(10, 12, 16);");

        Text title = new Text("SYSTEM OPTIONS & AI ARCHITECTURE");
        title.setFont(Font.font("Monospaced", FontWeight.BOLD, 30));
        title.setFill(Color.rgb(0, 240, 255));
        BorderPane.setAlignment(title, Pos.CENTER);
        layout.setTop(title);

        GameSettings settings = GameSettings.getInstance();

        VBox settingsBox = new VBox(14);
        settingsBox.setPadding(new Insets(20));
        settingsBox.setPrefWidth(460);
        settingsBox.setStyle("-fx-background-color: rgb(15, 20, 28); -fx-border-color: rgba(0,240,255,0.4);");

        Label sec1 = new Label("> VISUAL & GAMEPLAY SETTINGS");
        sec1.setStyle("-fx-text-fill: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-size: 15px; -fx-font-weight: bold;");

        CheckBox scanlines = styledCheck("CRT Scanline Overlay", settings.isScanlinesEnabled());
        scanlines.selectedProperty().addListener((o, a, b) -> settings.setScanlinesEnabled(b));

        CheckBox coords = styledCheck("Show Grid Coordinates (x,y)", settings.isGridCoordinatesEnabled());
        coords.selectedProperty().addListener((o, a, b) -> settings.setGridCoordinatesEnabled(b));

        CheckBox ghost = styledCheck("Render AI Solution Ghost Path", settings.isAiGhostPathEnabled());
        ghost.selectedProperty().addListener((o, a, b) -> settings.setAiGhostPathEnabled(b));

        CheckBox glow = styledCheck("Highlight Active Rule Sentences", settings.isRuleGlowEnabled());
        glow.selectedProperty().addListener((o, a, b) -> settings.setRuleGlowEnabled(b));

        CheckBox autoUndo = styledCheck("Auto-Undo Last Move on Defeat", settings.isAutoUndoOnDefeat());
        autoUndo.selectedProperty().addListener((o, a, b) -> settings.setAutoUndoOnDefeat(b));

        HBox speedRow = new HBox(12);
        speedRow.setAlignment(Pos.CENTER_LEFT);
        Label speedLabel = new Label("AI Auto-Play Step Speed:");
        speedLabel.setStyle("-fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 13px;");
        ComboBox<String> speedBox = new ComboBox<>();
        speedBox.getItems().addAll("Fast (90ms)", "Normal (180ms)", "Slow (350ms)");
        speedBox.setValue(settings.getAiStepDelayMs() <= 100 ? "Fast (90ms)"
                : settings.getAiStepDelayMs() >= 300 ? "Slow (350ms)" : "Normal (180ms)");
        speedBox.setOnAction(e -> {
            String val = speedBox.getValue();
            if (val.startsWith("Fast")) settings.setAiStepDelayMs(90);
            else if (val.startsWith("Slow")) settings.setAiStepDelayMs(350);
            else settings.setAiStepDelayMs(180);
        });
        speedRow.getChildren().addAll(speedLabel, speedBox);

        settingsBox.getChildren().addAll(sec1, scanlines, coords, ghost, glow, autoUndo, speedRow);

        VBox conceptsBox = new VBox(12);
        conceptsBox.setPadding(new Insets(20));
        conceptsBox.setPrefWidth(540);
        conceptsBox.setStyle("-fx-background-color: rgb(15, 20, 28); -fx-border-color: rgba(255,0,255,0.4);");

        Label sec2 = new Label("> AI & GRAPH SEARCH CONCEPTS IN THIS GAME");
        sec2.setStyle("-fx-text-fill: #FF00FF; -fx-font-family: 'Monospaced'; -fx-font-size: 15px; -fx-font-weight: bold;");

        Label info = new Label(
                "1. STATE SPACE MODEL (S, A, T, G):\n"
                + "   • State S: Multi-layer Grid (ENTITY, TEXT, BACKGROUND) + Active Rules.\n"
                + "   • Actions A: {UP, DOWN, LEFT, RIGHT} triggering atomic pushes & rule mutations.\n"
                + "   • Transition T(s, a): MovementSystem + two-phase RuleEngine.\n"
                + "   • Goal G: Any YOU entity overlapping any WIN entity.\n\n"
                + "2. DEPTH-FIRST SEARCH (DFS):\n"
                + "   • Dives deep along a single branch before backtracking (magenta trace).\n"
                + "   • Uses a closed-set state hash to prune cycles (amber) & defeat dead-ends (red).\n"
                + "   • Low stack memory, fast level validation, not guaranteed shortest path.\n\n"
                + "3. BREADTH-FIRST SEARCH (BFS):\n"
                + "   • FIFO queue explores states layer-by-layer by move depth.\n"
                + "   • Guaranteed to find the shortest optimal move sequence.\n\n"
                + "4. A* HEURISTIC SEARCH:\n"
                + "   • Minimizes f(n) = g(n) + h(n) where h(n) is Manhattan distance to WIN.\n"
                + "   • Explores far fewer states than BFS while preserving optimality!"
        );
        info.setWrapText(true);
        info.setStyle("-fx-text-fill: rgb(210, 225, 235); -fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        conceptsBox.getChildren().addAll(sec2, info);

        HBox center = new HBox(24, settingsBox, conceptsBox);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(24));
        layout.setCenter(center);

        Button backBtn = new Button("< SAVE & RETURN TO MENU");
        backBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #00F0FF; -fx-border-width: 2px; "
                + "-fx-text-fill: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-size: 14px; -fx-padding: 8 22; -fx-cursor: hand;");
        backBtn.setOnAction(e -> {
            MainMenuController menu = new MainMenuController(stage);
            stage.getScene().setRoot(menu.getRoot());
        });
        HBox footer = new HBox(backBtn);
        footer.setAlignment(Pos.CENTER);
        layout.setBottom(footer);

        return layout;
    }

    private CheckBox styledCheck(String text, boolean initial) {
        CheckBox cb = new CheckBox(text);
        cb.setSelected(initial);
        cb.setStyle("-fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 13px; -fx-cursor: hand;");
        return cb;
    }

    public BorderPane getRoot() {
        return root;
    }
}
