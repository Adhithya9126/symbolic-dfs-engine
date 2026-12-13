package com.glitchgame.ui;

import com.glitchgame.level.LevelManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

/**
 * Victory screen controller.
 * Displays move efficiency vs optimal par, rank badge, and progression controls.
 */
public class VictoryScreenController {
    private final VBox root;
    private final Stage stage;
    private final LevelManager levelManager;

    public VictoryScreenController(Stage stage, LevelManager levelManager, int moves, int parMoves,
                                   Runnable onRetry, Runnable onMenu, Runnable onNextLevel) {
        this.stage = stage;
        this.levelManager = levelManager;
        this.root = createVictoryUI(moves, parMoves, onRetry, onMenu, onNextLevel);
    }

    private VBox createVictoryUI(int moves, int parMoves, Runnable onRetry, Runnable onMenu, Runnable onNextLevel) {
        VBox victory = new VBox(18);
        victory.setAlignment(Pos.CENTER);
        victory.setPadding(new Insets(30));
        victory.setStyle("-fx-background-color: rgb(10, 12, 16);");

        int levelNumber = levelManager.getCurrentLevel();
        boolean isLastLevel = levelManager.isLastLevel();

        Text title = new Text(isLastLevel ? "SYSTEM RESTORED" : "SECTOR CLEARED");
        title.setFont(Font.font("Monospaced", FontWeight.BOLD, 54));
        title.setFill(Color.rgb(255, 215, 0));
        title.setTextAlignment(TextAlignment.CENTER);

        Text subtitle = new Text(String.format("SECTOR %02d LOGIC INTEGRITY: 100%%", levelNumber));
        subtitle.setFont(Font.font("Monospaced", 20));
        subtitle.setFill(Color.rgb(0, 240, 255));
        subtitle.setTextAlignment(TextAlignment.CENTER);

        String rank = moves <= parMoves ? "S (OPTIMAL)" : moves <= parMoves + 6 ? "A (EFFICIENT)" : "B (SOLVED)";
        String stars = moves <= parMoves ? "★★★★★" : moves <= parMoves + 6 ? "★★★★☆" : "★★★☆☆";

        VBox statsCard = new VBox(8);
        statsCard.setAlignment(Pos.CENTER);
        statsCard.setMaxWidth(420);
        statsCard.setPadding(new Insets(16, 24, 16, 24));
        statsCard.setStyle("-fx-background-color: rgba(0, 240, 255, 0.06); -fx-border-color: #00F0FF; -fx-border-width: 1.5px;");

        Text movesText = new Text(String.format("MOVES EXECUTED : %03d  (PAR: %03d)", moves, parMoves));
        movesText.setFont(Font.font("Monospaced", FontWeight.BOLD, 16));
        movesText.setFill(Color.rgb(57, 255, 20));

        Text rankText = new Text("AI EFFICIENCY  : " + stars + "  [" + rank + "]");
        rankText.setFont(Font.font("Monospaced", FontWeight.BOLD, 16));
        rankText.setFill(Color.rgb(255, 215, 0));

        statsCard.getChildren().addAll(movesText, rankText);

        HBox buttonRow = new HBox(14);
        buttonRow.setAlignment(Pos.CENTER);

        if (!isLastLevel) {
            Button nextLevelBtn = createButton("NEXT_SECTOR", Color.rgb(57, 255, 20));
            nextLevelBtn.setOnAction(e -> onNextLevel.run());
            buttonRow.getChildren().add(nextLevelBtn);
        }

        Button retryBtn = createButton("RETRY", Color.rgb(255, 215, 0));
        retryBtn.setOnAction(e -> onRetry.run());

        Button selectBtn = createButton("SECTORS", Color.rgb(0, 240, 255));
        selectBtn.setOnAction(e -> {
            LevelSelectController select = new LevelSelectController(stage);
            stage.getScene().setRoot(select.getRoot());
        });

        Button menuBtn = createButton("MAIN_MENU", Color.rgb(255, 0, 255));
        menuBtn.setOnAction(e -> onMenu.run());

        buttonRow.getChildren().addAll(retryBtn, selectBtn, menuBtn);

        victory.getChildren().addAll(title, subtitle, statsCard, buttonRow);
        return victory;
    }

    private Button createButton(String text, Color accent) {
        String rgb = String.format("rgb(%d,%d,%d)",
                (int) (accent.getRed() * 255), (int) (accent.getGreen() * 255), (int) (accent.getBlue() * 255));
        Button button = new Button("[ " + text + " ]");
        button.setFont(Font.font("Monospaced", FontWeight.BOLD, 15));
        button.setTextFill(accent);
        String idle = "-fx-background-color: transparent; -fx-border-color: " + rgb
                + "; -fx-border-width: 2px; -fx-padding: 9px 18px; -fx-cursor: hand;";
        String hover = "-fx-background-color: " + rgb + "; -fx-border-color: " + rgb
                + "; -fx-border-width: 2px; -fx-padding: 9px 18px; -fx-cursor: hand;";
        button.setStyle(idle);
        button.setOnMouseEntered(e -> {
            button.setStyle(hover);
            button.setTextFill(Color.rgb(13, 13, 13));
        });
        button.setOnMouseExited(e -> {
            button.setStyle(idle);
            button.setTextFill(accent);
        });
        return button;
    }

    public VBox getRoot() {
        return root;
    }
}
