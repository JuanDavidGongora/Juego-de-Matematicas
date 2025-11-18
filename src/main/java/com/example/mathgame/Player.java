package com.example.mathgame;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Player {
    private final ImageView sprite;
    private double vx = 0;
    private double vy = 0;
    private boolean canJump = true;

    // animation
    private Image[] runFrames;
    private int frameIndex = 0;
    private long lastFrameTime = 0;

    public Player(double x, double y) {
        // load idle sprite
        Image idle = new Image(getClass().getResourceAsStream("/images/player_idle.png"));
        sprite = new ImageView(idle);
        sprite.setFitWidth(40);
        sprite.setFitHeight(40);
        sprite.setTranslateX(x);
        sprite.setTranslateY(y);

        loadAnimations();
    }

    private void loadAnimations() {
        try {
            runFrames = new Image[] {
                    new Image(getClass().getResourceAsStream("/images/player_run1.png")),
                    new Image(getClass().getResourceAsStream("/images/player_run2.png"))
            };
        } catch (Exception e) {
            runFrames = null;
        }
    }

    public ImageView getView() { return sprite; }

    public void moveLeft(double dt) {
        vx = -200;
        sprite.setTranslateX(sprite.getTranslateX() + vx * dt);
        // flip if needed
        sprite.setScaleX(-1);
    }

    public void moveRight(double dt) {
        vx = 200;
        sprite.setTranslateX(sprite.getTranslateX() + vx * dt);
        sprite.setScaleX(1);
    }

    public void jump() {
        if (canJump) {
            vy = -420;
            canJump = false;
        }
    }

    public void applyPhysics(double dt) {
        vy += 900 * dt;
        sprite.setTranslateY(sprite.getTranslateY() + vy * dt);

        double groundY = 450;
        if (sprite.getTranslateY() > groundY) {
            sprite.setTranslateY(groundY);
            vy = 0;
            canJump = true;
        }

        vx *= 0.8;
    }

    public void updateAnimation(long now) {
        if (runFrames == null) return;
        if (now - lastFrameTime > 120_000_000) {
            frameIndex = (frameIndex + 1) % runFrames.length;
            sprite.setImage(runFrames[frameIndex]);
            lastFrameTime = now;
        }
    }
}
