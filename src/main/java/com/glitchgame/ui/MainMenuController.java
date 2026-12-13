package com.glitchgame.ui;

import com.glitchgame.level.LevelManager;
import javafx.animation.AnimationTimer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

/**
 * Main menu controller with animated cyberpunk graph-search background.
 */
public class MainMenuController {
    private final StackPane root;
    private final Stage stage;
    private AnimationTimer bgTimer;

    public MainMenuController(Stage stage) {
        this.stage = stage;
        this.root = createMenuUI();
    }

    private StackPane createMenuUI() {
        StackPane container = new StackPane();
        container.setStyle("-fx-background-color: rgb(10, 12, 16);");

        Canvas bgCanvas = new Canvas(1280, 760);
        container.widthProperty().addListener((o, a, b) -> bgCanvas.setWidth(b.doubleValue()));
        container.heightProperty().addListener((o, a, b) -> bgCanvas.setHeight(b.doubleValue()));
        startBackgroundAnimation(bgCanvas);

        VBox menu = new VBox(16);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(30));

        Text badge = new Text("[ SYMBOLIC RULE INTERPRETER // DFS · BFS · A* SEARCH LAB ]");
        badge.setFont(Font.font("Monospaced", FontWeight.BOLD, 14));
        badge.setFill(Color.rgb(57, 255, 20));

        Text title = new Text("SYMBOLIC DFS ENGINE");
        title.setFont(Font.font("Monospaced", FontWeight.BOLD, 50));
        title.setFill(Color.rgb(0, 240, 255));
        title.setTextAlignment(TextAlignment.CENTER);

        Text subtitle = new Text("PHYSICAL LOGIC BLOCKS • DYNAMIC STATE GRAPHS • LIVE AI SEARCH");
        subtitle.setFont(Font.font("Monospaced", 15));
        subtitle.setFill(Color.rgb(255, 0, 255));
        subtitle.setTextAlignment(TextAlignment.CENTER);

        Button newGameBtn = createMenuButton("NEW_GAME (SECTOR 01)");
        newGameBtn.setOnAction(e -> {
            stopBg();
            LevelManager levelManager = new LevelManager();
            GameViewController gameView = new GameViewController(stage, levelManager);
            stage.getScene().setRoot(gameView.getRoot());
        });

        Button selectSectorBtn = createMenuButton("SELECT_SECTOR (8 LEVELS)");
        selectSectorBtn.setOnAction(e -> {
            stopBg();
            LevelSelectController selectView = new LevelSelectController(stage);
            stage.getScene().setRoot(selectView.getRoot());
        });

        Button levelEditorBtn = createMenuButton("LEVEL_EDITOR_&_DFS_LAB");
        levelEditorBtn.setOnAction(e -> {
            stopBg();
            LevelEditorController editor = new LevelEditorController(stage);
            stage.getScene().setRoot(editor.getRoot());
        });

        Button optionsBtn = createMenuButton("OPTIONS_&_AI_CONCEPTS");
        optionsBtn.setOnAction(e -> {
            stopBg();
            OptionsController options = new OptionsController(stage);
            stage.getScene().setRoot(options.getRoot());
        });

        Button exitBtn = createMenuButton("EXIT_SYSTEM");
        exitBtn.setOnAction(e -> System.exit(0));

        Label footer = new Label("Java 21 • JavaFX • Interpreter / Command / Flyweight / Observer / Factory • DFS / BFS / A*");
        footer.setStyle("-fx-text-fill: rgb(120, 150, 170); -fx-font-family: 'Monospaced'; -fx-font-size: 12px; -fx-padding: 18 0 0 0;");

        menu.getChildren().addAll(
                badge, title, subtitle, new Text(""),
                newGameBtn, selectSectorBtn, levelEditorBtn, optionsBtn, exitBtn,
                footer
        );

        container.getChildren().addAll(bgCanvas, menu);
        return container;
    }

    private void startBackgroundAnimation(Canvas canvas) {
        bgTimer = new AnimationTimer() {
            private double phase = 0;

            @Override
            public void handle(long now) {
                phase += 0.02;
                double w = canvas.getWidth();
                double h = canvas.getHeight();
                GraphicsContext gc = canvas.getGraphicsContext2D();

                gc.setFill(Color.rgb(10, 12, 16));
                gc.fillRect(0, 0, w, h);

                // Subtle cyber grid
                gc.setStroke(Color.rgb(0, 240, 255, 0.07));
                gc.setLineWidth(1);
                for (double x = 0; x < w; x += 48) {
                    gc.strokeLine(x, 0, x, h);
                }
                for (double y = 0; y < h; y += 48) {
                    gc.strokeLine(0, y, w, y);
                }

                // Animated search-node pulses along grid intersections
                for (int i = 0; i < 8; i++) {
                    double px = ((i * 192 + Math.sin(phase + i) * 48) % w + w) % w;
                    double py = ((i * 144 + Math.cos(phase * 0.8 + i) * 48) % h + h) % h;
                    gc.setFill(i % 2 == 0 ? Color.rgb(0, 240, 255, 0.22) : Color.rgb(255, 0, 255, 0.20));
                    gc.fillOval(px - 4, py - 4, 8, 8);
                }
            }
        };
        bgTimer.start();
    }

    private void stopBg() {
        if (bgTimer != null) {
            bgTimer.stop();
        }
    }

    private Button createMenuButton(String text) {
        Button button = new Button("> " + text);
        button.setPrefWidth(340);
        button.setFont(Font.font("Monospaced", FontWeight.BOLD, 17));
        button.setTextFill(Color.rgb(0, 255, 255));
        String idle = "-fx-background-color: rgba(13, 18, 26, 0.85); -fx-border-color: rgb(0, 240, 255); "
                + "-fx-border-width: 2px; -fx-padding: 10px 24px; -fx-cursor: hand;";
        String hover = "-fx-background-color: rgb(0, 240, 255); -fx-border-color: rgb(0, 240, 255); "
                + "-fx-border-width: 2px; -fx-padding: 10px 24px; -fx-cursor: hand;";
        button.setStyle(idle);

        button.setOnMouseEntered(e -> {
            button.setStyle(hover);
            button.setTextFill(Color.rgb(13, 13, 13));
        });
        button.setOnMouseExited(e -> {
            button.setStyle(idle);
            button.setTextFill(Color.rgb(0, 255, 255));
        });
        return button;
    }

    public StackPane getRoot() {
        return root;
    }
}
