package com.example.mathgame;

import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.Consumer;

public class WorldSelectScreen {
    public Parent getView(Consumer<String> onWorldSelected) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);

        Button sumas = new Button("Mundo 1: Sumas");
        Button restas = new Button("Mundo 2: Restas");
        Button mult = new Button("Mundo 3: Multiplicaciones");
        Button div = new Button("Mundo 4: Divisiones");

        List<Button> buttons = List.of(sumas, restas, mult, div);
        buttons.forEach(b -> b.getStyleClass().add("button-option"));

        sumas.setOnAction(e -> onWorldSelected.accept("SUMAS"));
        restas.setOnAction(e -> onWorldSelected.accept("RESTAS"));
        mult.setOnAction(e -> onWorldSelected.accept("MULTIPLICACION"));
        div.setOnAction(e -> onWorldSelected.accept("DIVISION"));

        root.getChildren().addAll(buttons);
        return root;
    }
}
