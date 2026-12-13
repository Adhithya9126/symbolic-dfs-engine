package com.glitchgame.ui;

import com.glitchgame.level.LevelData;
import com.glitchgame.level.LevelManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.List;

/**
 * Sector selection screen displaying all 8 campaign levels, AI concept tags, and par targets.
 */
public class LevelSelectController {
    private final BorderPane root;
    private final Stage stage;
    private final LevelManager levelManager;

    public LevelSelectController(Stage stage) {
        this.stage = stage;
        this.levelManager = new LevelManager();
        this.root = createUI();
    }

    private BorderPane createUI() {
        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(24));
        layout.setStyle("-fx-background-color: rgb(10, 12, 16);");

        VBox header = new VBox(6);
        header.setAlignment(Pos.CENTER);
        Text title = new Text("SELECT SECTOR // AI CAMPAIGN");
        title.setFont(Font.font("Monospaced", FontWeight.BOLD, 32));
        title.setFill(Color.rgb(0, 240, 255));

        Text sub = new Text("Each sector introduces a core Rules-as-Objects mechanic & AI Graph-Search concept");
        sub.setFont(Font.font("Monospaced", 13));
        sub.setFill(Color.rgb(255, 0, 255));
        header.getChildren().addAll(title, sub);
        layout.setTop(header);

        GridPane gridPane = new GridPane();
        gridPane.setHgap(16);
        gridPane.setVgap(16);
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setPadding(new Insets(20));

        List<LevelData> levels = levelManager.loadAllLevels();
        for (int i = 0; i < levels.size(); i++) {
            LevelData data = levels.get(i);
            VBox card = createLevelCard(data);
            gridPane.add(card, i % 4, i / 4);
        }

        ScrollPane scroll = new ScrollPane(gridPane);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: rgb(10, 12, 16); -fx-background-color: rgb(10, 12, 16);");
        layout.setCenter(scroll);

        HBox footer = new HBox(14);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(10, 0, 0, 0));
        Button backBtn = new Button("< RETURN TO MAINFRAME");
        backBtn.setStyle("-fx-background-color: transparent; -fx-border-color: #00F0FF; -fx-border-width: 2px; "
                + "-fx-text-fill: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-size: 14px; -fx-padding: 8 20; -fx-cursor: hand;");
        backBtn.setOnAction(e -> {
            MainMenuController menu = new MainMenuController(stage);
            stage.getScene().setRoot(menu.getRoot());
        });
        footer.getChildren().add(backBtn);
        layout.setBottom(footer);

        return layout;
    }

    private VBox createLevelCard(LevelData data) {
        VBox card = new VBox(8);
        card.setPrefSize(270, 195);
        card.setPadding(new Insets(14));
        card.setStyle("-fx-background-color: rgb(15, 20, 28); -fx-border-color: rgba(0,240,255,0.45); -fx-border-width: 1.5px;");

        Label numLabel = new Label(String.format("SECTOR %02d", data.levelNumber()));
        numLabel.setStyle("-fx-text-fill: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-size: 12px; -fx-font-weight: bold;");

        Label nameLabel = new Label(data.name().toUpperCase());
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-family: 'Monospaced'; -fx-font-size: 16px; -fx-font-weight: bold;");

        Label conceptLabel = new Label("AI: " + data.effectiveConceptTag());
        conceptLabel.setWrapText(true);
        conceptLabel.setStyle("-fx-text-fill: #FF00FF; -fx-font-family: 'Monospaced'; -fx-font-size: 11px;");

        Label descLabel = new Label(data.description());
        descLabel.setWrapText(true);
        descLabel.setStyle("-fx-text-fill: rgb(170,190,210); -fx-font-family: 'Monospaced'; -fx-font-size: 11px;");

        Label metaLabel = new Label(String.format("GRID: %dx%d  |  PAR: %d", data.width(), data.height(), data.effectiveParMoves()));
        metaLabel.setStyle("-fx-text-fill: #39FF14; -fx-font-family: 'Monospaced'; -fx-font-size: 11px;");

        Button launchBtn = new Button("> DEPLOY");
        launchBtn.setMaxWidth(Double.MAX_VALUE);
        launchBtn.setStyle("-fx-background-color: rgba(0,240,255,0.12); -fx-border-color: #00F0FF; "
                + "-fx-text-fill: #00F0FF; -fx-font-family: 'Monospaced'; -fx-font-weight: bold; -fx-cursor: hand;");
        launchBtn.setOnAction(e -> {
            levelManager.setLevel(data.levelNumber());
            GameViewController game = new GameViewController(stage, levelManager);
            stage.getScene().setRoot(game.getRoot());
        });

        card.getChildren().addAll(numLabel, nameLabel, conceptLabel, descLabel, metaLabel, launchBtn);
        return card;
    }

    public BorderPane getRoot() {
        return root;
    }
}
