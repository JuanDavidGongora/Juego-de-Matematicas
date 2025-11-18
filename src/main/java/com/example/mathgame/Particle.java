package com.example.mathgame;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Particle extends Circle {
    private double dx, dy;
    public Particle(double x, double y) {
        super(4, Color.rgb(255,215,0));
        dx = (Math.random()-0.5)*200;
        dy = (Math.random()-0.5)*200;
        setTranslateX(x);
        setTranslateY(y);
        setOpacity(1.0);
    }
    public void update(double dt) {
        setTranslateX(getTranslateX()+dx*dt);
        setTranslateY(getTranslateY()+dy*dt);
        setOpacity(getOpacity() - 1.5*dt);
    }
}
