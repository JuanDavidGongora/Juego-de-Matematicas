package com.example.mathgame;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class MainMenu {
    public Parent getView(Runnable startGame) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);

        Button start = new Button("Iniciar Juego");
        start.getStyleClass().add("button-option");
        start.setOnAction(e -> startGame.run());

        Button select = new Button("Seleccionar Mundo");
        select.getStyleClass().add("button-option");
        select.setOnAction(e -> {
            WorldSelectScreen w = new WorldSelectScreen();
            Parent view = w.getView(world -> {
                // in this simple menu we just start game (world selection not wired deeply)
                startGame.run();
            });
            root.getChildren().clear();
            root.getChildren().add(view);
        });

        Button exit = new Button("Salir");
        exit.getStyleClass().add("button-option");
        exit.setOnAction(e -> Platform.exit());

        root.getChildren().addAll(start, select, exit);
        return root;
    }
}
