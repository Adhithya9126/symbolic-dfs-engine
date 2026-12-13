package com.glitchgame;

import com.glitchgame.ui.MainMenuController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * Main application class for Glitch in the System.
 * Entry point for the JavaFX application.
 */
public class Main extends Application {
    private static final String TITLE = "SYMBOLIC DFS ENGINE // AI STATE-SPACE PUZZLE";
    private static final int WINDOW_WIDTH = 1280;
    private static final int WINDOW_HEIGHT = 760;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle(TITLE);

        MainMenuController mainMenu = new MainMenuController(primaryStage);
        Scene scene = new Scene(mainMenu.getRoot(), WINDOW_WIDTH, WINDOW_HEIGHT);
        scene.setFill(Color.rgb(10, 12, 16));

        try {
            var cssUrl = getClass().getResource("/styles/main.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
        } catch (Exception e) {
            System.err.println("Could not load stylesheet: " + e.getMessage());
        }

        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1120);
        primaryStage.setMinHeight(700);
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
