package com.example.mathgame;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    private Stage primary;

    @Override
    public void start(Stage primaryStage) {
        this.primary = primaryStage;
        MainMenu menu = new MainMenu();
        Scene scene = new Scene(menu.getView(this::startNewGame), 800, 600);
        scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());
        primaryStage.setTitle("Math Runner: Aprende Operaciones");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void startNewGame() {
        Game game = new Game(primary);
        Scene scene = game.getScene();
        scene.getStylesheets().add(getClass().getResource("/styles/game.css").toExternalForm());
        primary.setScene(scene);
        game.startGameLoop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
