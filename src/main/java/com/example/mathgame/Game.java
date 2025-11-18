package com.example.mathgame;

import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

public class Game {
    private final Stage stage;
    private final Scene scene;
    private final Group playfield = new Group();
    private final BorderPane root = new BorderPane();

    private final Player player;
    private final Label scoreLabel = new Label();
    private final Label livesLabel = new Label();
    private final Label levelLabel = new Label();

    private final List<MathObstacle> obstacles = new ArrayList<>();
    private final List<Level> levels = new ArrayList<>();
    private int currentLevelIndex = 0;

    private int score = 0;
    private int lives = 3;
    
    // Multiplicador de velocidad que aumenta con cada nivel completado
    private double speedMultiplier = 1.0;

    private final Set<KeyCode> pressed = new HashSet<>();

    private AnimationTimer gameLoop;

    private final List<Particle> particles = new ArrayList<>();
    private final List<Line> shotEffects = new ArrayList<>(); // Efectos de disparo
    
    // Variable para rastrear si hay una pregunta activa
    private MathObstacle currentQuestionObstacle = null;
    private boolean isQuestionActive = false;
    
    // Nave espacial del jugador (siempre visible en la parte inferior)
    private Group playerShip;
    private TextField answerField;
    private Label questionDisplay;
    private VBox shipPanel;
    private Label feedbackLabel; // Label para mostrar ERROR/CORRECTO
    
    // Sistema de generación continua de naves
    private double timeSinceLastSpawn = 0;
    private static final double SPAWN_INTERVAL = 2.0; // Segundos entre cada nave
    private int destroyedCount = 0; // Contador de naves destruidas
    private static final int DESTROYED_PER_LEVEL = 10; // Naves destruidas para cambiar de nivel

    public Game(Stage stage) {
        this.stage = stage;
        setupUI();
        
        // Crear fondo con estrellas
        createStarBackground();

        player = new Player(50, 450);
        playfield.getChildren().add(player.getView());
        
        // Crear nave espacial del jugador en la parte inferior central
        createPlayerShip();

        loadLevels();
        // No cargar nivel inicial, las naves se generan continuamente

        scene = new Scene(root, 800, 600);
        scene.setFill(Color.BLACK); // Fondo negro para el espacio
        
        // Hacer el juego responsive - ajustar cuando cambia el tamaño de la ventana
        root.prefWidthProperty().bind(scene.widthProperty());
        root.prefHeightProperty().bind(scene.heightProperty());
        playfield.scaleXProperty().bind(scene.widthProperty().divide(800.0));
        playfield.scaleYProperty().bind(scene.heightProperty().divide(600.0));
        
        setupInputHandling();
    }
    
    private void createPlayerShip() {
        // Panel de la nave espacial en la parte inferior central - ocupando todo el ancho central
        shipPanel = new VBox(10);
        shipPanel.setStyle("-fx-background-color: rgba(0,0,0,0.85); -fx-padding: 20px; -fx-background-radius: 10;");
        shipPanel.setAlignment(Pos.CENTER);
        shipPanel.setTranslateX(150); // Más ancho, centrado
        shipPanel.setTranslateY(350); // Movido más arriba para mejor visibilidad
        shipPanel.setPrefWidth(500);
        
        // Nave espacial visual
        playerShip = createPlayerShipVisual();
        
        // Display de pregunta actual - MUY GRANDE Y EN NEGRILLA
        questionDisplay = new Label("Esperando pregunta...");
        questionDisplay.setStyle("-fx-text-fill: white; -fx-font-size: 32px; -fx-font-weight: bold; -fx-font-family: 'Arial Black', Arial, sans-serif;");
        questionDisplay.setWrapText(true);
        questionDisplay.setAlignment(Pos.CENTER);
        
        // Campo de texto estilo digital integrado en la nave - más grande
        answerField = new TextField();
        answerField.setPromptText("Escribe la respuesta y haz doble click o presiona Enter");
        answerField.setStyle("-fx-font-size: 30px; -fx-padding: 15px; -fx-background-color: #000000; -fx-text-fill: #00ff00; -fx-border-color: #00ff00; -fx-border-width: 4px; -fx-background-radius: 5px; -fx-font-family: 'Courier New', monospace; -fx-font-weight: bold;");
        answerField.setPrefWidth(450);
        answerField.setPrefHeight(55);
        
        // Validar que solo se ingresen números
        answerField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                answerField.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
        
        // Manejar doble click para disparar
        answerField.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                fireAnswer();
            }
        });
        
        // También mantener Enter como alternativa
        answerField.setOnAction(e -> fireAnswer());
        
        shipPanel.getChildren().addAll(playerShip, questionDisplay, answerField);
        playfield.getChildren().add(shipPanel);
        
        // Label para mostrar feedback (ERROR/CORRECTO) en el centro de la pantalla - MUY GRANDE
        feedbackLabel = new Label();
        feedbackLabel.setStyle("-fx-font-size: 96px; -fx-font-weight: bold; -fx-font-family: 'Arial Black', Arial, sans-serif;");
        feedbackLabel.setAlignment(Pos.CENTER);
        feedbackLabel.setPrefWidth(800); // Ancho completo para centrar el texto
        feedbackLabel.setPrefHeight(300); // Altura para ocupar la mitad de la pantalla
        feedbackLabel.setTranslateX(0); // Comenzar desde la izquierda
        feedbackLabel.setTranslateY(150); // Mitad superior de la pantalla (600/2 = 300, centrado en 150)
        feedbackLabel.setVisible(false);
        playfield.getChildren().add(feedbackLabel);
        
        // Enfocar el campo de texto
        Platform.runLater(() -> answerField.requestFocus());
    }
    
    private Group createPlayerShipVisual() {
        Group ship = new Group();
        
        // Cuerpo principal de la nave (triángulo hacia arriba)
        Polygon body = new Polygon();
        body.getPoints().addAll(
            0.0, 30.0,    // Punta superior
            -25.0, 0.0,   // Esquina inferior izquierda
            25.0, 0.0     // Esquina inferior derecha
        );
        body.setFill(Color.rgb(0, 150, 255));
        body.setStroke(Color.CYAN);
        body.setStrokeWidth(2);
        
        // Ala izquierda
        Polygon leftWing = new Polygon();
        leftWing.getPoints().addAll(
            -25.0, 0.0,
            -35.0, -10.0,
            -20.0, -5.0
        );
        leftWing.setFill(Color.rgb(0, 100, 200));
        leftWing.setStroke(Color.CYAN);
        leftWing.setStrokeWidth(1.5);
        
        // Ala derecha
        Polygon rightWing = new Polygon();
        rightWing.getPoints().addAll(
            25.0, 0.0,
            35.0, -10.0,
            20.0, -5.0
        );
        rightWing.setFill(Color.rgb(0, 100, 200));
        rightWing.setStroke(Color.CYAN);
        rightWing.setStrokeWidth(1.5);
        
        // Propulsores
        Circle thruster1 = new Circle(-10, 5, 4);
        thruster1.setFill(Color.ORANGE);
        thruster1.setStroke(Color.RED);
        
        Circle thruster2 = new Circle(10, 5, 4);
        thruster2.setFill(Color.ORANGE);
        thruster2.setStroke(Color.RED);
        
        // Ventana/cockpit
        Circle cockpit = new Circle(0, 15, 6);
        cockpit.setFill(Color.rgb(100, 200, 255));
        cockpit.setStroke(Color.CYAN);
        
        ship.getChildren().addAll(body, leftWing, rightWing, thruster1, thruster2, cockpit);
        return ship;
    }
    
    private void fireAnswer() {
        if (answerField.getText().trim().isEmpty() || currentQuestionObstacle == null) {
            return;
        }
        
        try {
            int userAnswer = Integer.parseInt(answerField.getText().trim());
            int correctAnswer = currentQuestionObstacle.getAnswer();
            
            // Crear efecto visual de disparo (línea desde la nave del jugador hacia la nave objetivo)
            createShotEffect(currentQuestionObstacle);
            
            if (userAnswer == correctAnswer) {
                // Disparo correcto - destruir la nave
                playCorrectSound();
                score += 100;
                destroyedCount++;
                spawnParticles(currentQuestionObstacle.getView().getTranslateX(), currentQuestionObstacle.getView().getTranslateY());
                playfield.getChildren().remove(currentQuestionObstacle.getView());
                obstacles.remove(currentQuestionObstacle);
                currentQuestionObstacle = null;
                questionDisplay.setText("Esperando pregunta...");
                answerField.clear();
                updateHUD();
                
                // Mostrar mensaje "CORRECTO" en verde grande en el centro
                showFeedbackMessage("CORRECTO", Color.GREEN);
                
                // Cambiar de nivel después de destruir cierta cantidad de naves
                if (destroyedCount >= DESTROYED_PER_LEVEL) {
                    destroyedCount = 0;
                    speedMultiplier += 0.15;
                    currentLevelIndex = (currentLevelIndex + 1) % levels.size();
                    showSpeedIncreaseMessage();
                }
            } else {
                // Disparo incorrecto
                playIncorrectSound();
                answerField.setStyle("-fx-font-size: 30px; -fx-padding: 15px; -fx-background-color: #000000; -fx-text-fill: #ff0000; -fx-border-color: #ff0000; -fx-border-width: 4px; -fx-background-radius: 5px; -fx-font-family: 'Courier New', monospace; -fx-font-weight: bold;");
                
                // Mostrar mensaje "ERROR" en rojo grande en el centro
                showFeedbackMessage("ERROR", Color.RED);
                
                Timer t = new Timer();
                t.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        Platform.runLater(() -> {
                            answerField.setStyle("-fx-font-size: 30px; -fx-padding: 15px; -fx-background-color: #000000; -fx-text-fill: #00ff00; -fx-border-color: #00ff00; -fx-border-width: 4px; -fx-background-radius: 5px; -fx-font-family: 'Courier New', monospace; -fx-font-weight: bold;");
                            answerField.clear();
                        });
                    }
                }, 1000);
            }
            answerField.requestFocus();
        } catch (NumberFormatException ex) {
            // No debería pasar
        }
    }
    
    private void createShotEffect(MathObstacle target) {
        // Posición de la nave del jugador (centro inferior de la pantalla)
        double playerX = 400; // Centro horizontal (800/2)
        double playerY = 350; // Posición Y del shipPanel
        
        // Posición de la nave objetivo
        double targetX = target.getView().getTranslateX();
        double targetY = target.getView().getTranslateY();
        
        // Crear línea de disparo (amarilla/cyan brillante)
        Line shot = new Line();
        shot.setStartX(playerX);
        shot.setStartY(playerY);
        shot.setEndX(targetX);
        shot.setEndY(targetY);
        shot.setStroke(Color.CYAN);
        shot.setStrokeWidth(3);
        shot.getStrokeDashArray().addAll(5.0, 5.0); // Línea punteada para efecto de energía
        
        // Agregar brillo adicional
        shot.setOpacity(0.9);
        
        playfield.getChildren().add(shot);
        shotEffects.add(shot);
        
        // Eliminar el efecto después de 200ms
        Timer t = new Timer();
        t.schedule(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    playfield.getChildren().remove(shot);
                    shotEffects.remove(shot);
                });
            }
        }, 200);
    }
    
    private void createStarBackground() {
        Random rnd = ThreadLocalRandom.current();
        // Crear 100 estrellas aleatorias
        for (int i = 0; i < 100; i++) {
            Circle star = new Circle(rnd.nextDouble() * 800, rnd.nextDouble() * 600, rnd.nextDouble() * 2 + 0.5);
            star.setFill(Color.WHITE);
            playfield.getChildren().add(0, star); // Agregar al fondo
        }
    }

    public Scene getScene() { return scene; }

    private void setupUI() {
        scoreLabel.setFont(new Font(18));
        livesLabel.setFont(new Font(18));
        levelLabel.setFont(new Font(18));

        scoreLabel.getStyleClass().add("hud-label");
        livesLabel.getStyleClass().add("hud-label");
        levelLabel.getStyleClass().add("hud-label");

        HBox topBar = new HBox(20, scoreLabel, livesLabel, levelLabel);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);

        Button saveBtn = new Button("Guardar progreso");
        saveBtn.setOnAction(e -> SaveManager.saveProgress(currentLevelIndex, score, lives));

        Button loadBtn = new Button("Cargar progreso");
        loadBtn.setOnAction(e -> {
            SaveManager.Progress p = SaveManager.loadProgress();
            if (p != null) {
                this.currentLevelIndex = Math.min(p.levelIndex, levels.size()-1);
                this.score = p.score;
                this.lives = p.lives;
                loadLevel(currentLevelIndex);
                updateHUD();
            }
        });

        HBox bottomBar = new HBox(10, saveBtn, loadBtn);
        bottomBar.setPadding(new Insets(10));
        bottomBar.setAlignment(Pos.CENTER_LEFT);

        root.setTop(topBar);
        root.setCenter(playfield);
        root.setBottom(bottomBar);

        updateHUD();
    }

    private void updateHUD() {
        scoreLabel.setText("Puntaje: " + score);
        livesLabel.setText("Vidas: " + lives);
        levelLabel.setText("Nivel: " + (currentLevelIndex + 1) + " (Vel: " + String.format("%.1f", speedMultiplier) + "x)");
    }

    private void setupInputHandling() {
        scene.setOnKeyPressed(e -> pressed.add(e.getCode()));
        scene.setOnKeyReleased(e -> pressed.remove(e.getCode()));
    }

    private void loadLevels() {
        levels.clear();
        // Nivel 1: Solo Sumas, Nivel 2: Solo Restas, Nivel 3: Solo Multiplicación
        // Velocidades más lentas para que las naves lleguen al centro de la pantalla
        levels.add(new Level("Sumas - Nivel 1", Level.Operation.SUM, 2, 1, 10, 0.25));
        levels.add(new Level("Restas - Nivel 2", Level.Operation.SUB, 2, 1, 20, 0.3));
        levels.add(new Level("Multiplicación - Nivel 3", Level.Operation.MUL, 2, 1, 10, 0.35));
    }

    private void loadLevel(int index) {
        obstacles.clear();
        playfield.getChildren().removeIf(node -> node instanceof Rectangle && node != player.getView());
        // remove obstacles groups
        playfield.getChildren().removeIf(node -> node.getUserData()!=null && node.getUserData().equals("obstacle"));

        Level level = levels.get(index);
        spawnObstaclesForLevel(level);
        updateHUD();

        // fade in transition
        FadeTransition ft = new FadeTransition(Duration.seconds(0.6), playfield);
        playfield.setOpacity(0);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    private void spawnObstaclesForLevel(Level level) {
        int obstacleCount = 6;
        for (int i = 0; i < obstacleCount; i++) {
            // Usar constructor con fromRight = true (desde la derecha) para compatibilidad
            MathObstacle mo = new MathObstacle(900 + i * 200, 460, level, true);
            // Velocidad reducida, con pequeña variación aleatoria
            double baseSpeed = level.getBaseSpeed() * speedMultiplier;
            double randomVariation = ThreadLocalRandom.current().nextDouble() * 0.1;
            mo.setSpeed(baseSpeed + randomVariation);
            obstacles.add(mo);
            playfield.getChildren().add(mo.getView());
        }
    }
    
    private void spawnContinuousObstacle() {
        Level currentLevel = levels.get(currentLevelIndex);
        // Generar nave aleatoriamente en toda la pantalla (0-600px de alto)
        double yPos = ThreadLocalRandom.current().nextDouble() * 550 + 25; // Entre 25 y 575 (evitar bordes)
        
        // Decidir aleatoriamente si aparece desde la izquierda o desde la derecha
        boolean fromRight = ThreadLocalRandom.current().nextBoolean();
        double xPos;
        if (fromRight) {
            // Aparecer desde la derecha (X = 850)
            xPos = 850;
        } else {
            // Aparecer desde la izquierda (X = -50 para que esté fuera de la pantalla)
            xPos = -50;
        }
        
        MathObstacle mo = new MathObstacle(xPos, yPos, currentLevel, fromRight);
        double baseSpeed = currentLevel.getBaseSpeed() * speedMultiplier;
        double randomVariation = ThreadLocalRandom.current().nextDouble() * 0.1;
        mo.setSpeed(baseSpeed + randomVariation);
        obstacles.add(mo);
        // Agregar después de las estrellas para que estén encima
        playfield.getChildren().add(mo.getView());
    }

    public void startGameLoop() {
        gameLoop = new AnimationTimer() {
            long last = 0;
            @Override
            public void handle(long now) {
                if (last == 0) last = now;
                double delta = (now - last) / 1e9;
                last = now;

                update(delta, now);
            }
        };
        gameLoop.start();
    }

    private void update(double delta, long now) {
        // player controls
        if (pressed.contains(KeyCode.LEFT)) player.moveLeft(delta);
        if (pressed.contains(KeyCode.RIGHT)) player.moveRight(delta);
        if (pressed.contains(KeyCode.SPACE)) player.jump();

        player.applyPhysics(delta);
        player.updateAnimation(now);

        // Generación continua de naves extraterrestres
        timeSinceLastSpawn += delta;
        if (timeSinceLastSpawn >= SPAWN_INTERVAL) {
            spawnContinuousObstacle();
            timeSinceLastSpawn = 0;
        }

        // update obstacles - las naves cruzan completamente la pantalla
        Iterator<MathObstacle> it = obstacles.iterator();
        while (it.hasNext()) {
            MathObstacle mo = it.next();
            mo.update(delta);
            
            // Actualizar pregunta actual cuando una nave llega al centro de la pantalla
            // Centro de pantalla: X = 400 (pantalla de 800px de ancho)
            double shipX = mo.getView().getTranslateX();
            if (currentQuestionObstacle == null && shipX <= 450 && shipX >= 350) {
                currentQuestionObstacle = mo;
                Platform.runLater(() -> {
                    questionDisplay.setText("Dispara: " + mo.getQuestionText() + " = ?");
                });
            }
            
            // Si la nave sale completamente de la pantalla por cualquier lado, eliminarla
            if (mo.getView().getTranslateX() < -100 || mo.getView().getTranslateX() > 900) {
                // Si era la pregunta actual, limpiar
                if (currentQuestionObstacle == mo) {
                    currentQuestionObstacle = null;
                    Platform.runLater(() -> {
                        questionDisplay.setText("Esperando pregunta...");
                    });
                }
                playfield.getChildren().remove(mo.getView());
                it.remove();
            }
        }

        // update particles
        Iterator<Particle> pit = particles.iterator();
        while (pit.hasNext()) {
            Particle p = pit.next();
            p.update(delta);
            if (p.getOpacity() <= 0) {
                playfield.getChildren().remove(p);
                pit.remove();
            }
        }
        
        // Los efectos de disparo se eliminan automáticamente por Timer, no necesitan actualización
        
        // Aumentar velocidad progresivamente (más lento)
        speedMultiplier += 0.0005 * delta; // Aumento muy gradual y lento
    }


    private Group createGunPanel() {
        Group gun = new Group();
        
        // Cuerpo principal de la pistola (tamaño visible)
        Rectangle body = new Rectangle(100, 25);
        body.setFill(Color.rgb(60, 60, 60));
        body.setStroke(Color.rgb(100, 100, 100));
        body.setStrokeWidth(2);
        body.setArcWidth(5);
        body.setArcHeight(5);
        body.setTranslateX(0);
        body.setTranslateY(0);
        
        // Cañón de la pistola
        Rectangle barrel = new Rectangle(60, 12);
        barrel.setFill(Color.rgb(80, 80, 80));
        barrel.setStroke(Color.rgb(120, 120, 120));
        barrel.setStrokeWidth(2);
        barrel.setArcWidth(3);
        barrel.setArcHeight(3);
        barrel.setTranslateX(100);
        barrel.setTranslateY(6.5);
        
        // Boca del cañón (efecto de disparo)
        Circle muzzle = new Circle(6);
        muzzle.setFill(Color.rgb(200, 100, 0));
        muzzle.setStroke(Color.rgb(255, 150, 0));
        muzzle.setStrokeWidth(1);
        muzzle.setTranslateX(160);
        muzzle.setTranslateY(12.5);
        
        // Gatillo
        javafx.scene.shape.Polygon trigger = new javafx.scene.shape.Polygon();
        trigger.getPoints().addAll(
            15.0, 25.0,
            10.0, 35.0,
            25.0, 35.0,
            22.0, 30.0
        );
        trigger.setFill(Color.rgb(120, 0, 0));
        trigger.setStroke(Color.rgb(180, 0, 0));
        trigger.setStrokeWidth(1.5);
        
        // Empuñadura
        Rectangle grip = new Rectangle(20, 35);
        grip.setFill(Color.rgb(50, 50, 50));
        grip.setStroke(Color.rgb(80, 80, 80));
        grip.setStrokeWidth(2);
        grip.setArcWidth(8);
        grip.setArcHeight(8);
        grip.setTranslateX(10);
        grip.setTranslateY(25);
        
        // Detalles de la empuñadura (ranuras)
        for (int i = 0; i < 3; i++) {
            Rectangle groove = new Rectangle(15, 2);
            groove.setFill(Color.rgb(30, 30, 30));
            groove.setTranslateX(12);
            groove.setTranslateY(30 + i * 6);
            gun.getChildren().add(groove);
        }
        
        // Mira delantera (más visible)
        javafx.scene.shape.Polygon frontSight = new javafx.scene.shape.Polygon();
        frontSight.getPoints().addAll(
            160.0, 2.0,
            156.0, 10.0,
            164.0, 10.0
        );
        frontSight.setFill(Color.RED);
        frontSight.setStroke(Color.DARKRED);
        frontSight.setStrokeWidth(1);
        
        // Mira trasera
        Rectangle rearSight = new Rectangle(8, 2);
        rearSight.setFill(Color.rgb(200, 200, 200));
        rearSight.setStroke(Color.WHITE);
        rearSight.setStrokeWidth(1);
        rearSight.setTranslateX(88);
        rearSight.setTranslateY(2);
        
        // Detalles decorativos en el cuerpo
        Rectangle detail1 = new Rectangle(70, 2);
        detail1.setFill(Color.rgb(100, 100, 100));
        detail1.setTranslateX(15);
        detail1.setTranslateY(8);
        
        Rectangle detail2 = new Rectangle(70, 2);
        detail2.setFill(Color.rgb(100, 100, 100));
        detail2.setTranslateX(15);
        detail2.setTranslateY(15);
        
        gun.getChildren().addAll(body, barrel, muzzle, trigger, grip, frontSight, rearSight, detail1, detail2);
        return gun;
    }

    private void hintFor(String question, int correct) {
        Label lbl = new Label("Respuesta correcta: " + correct + " — Revisa el procedimiento.");
        lbl.setStyle("-fx-background-color: rgba(0,0,0,0.7); -fx-text-fill: white; -fx-padding: 10px;");
        lbl.setTranslateX(200);
        lbl.setTranslateY(120);
        playfield.getChildren().add(lbl);

        Timer t = new Timer();
        t.schedule(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> playfield.getChildren().remove(lbl));
            }
        }, 2000);
    }

    private void showTimeExpiredMessage(double x, double y) {
        Label lbl = new Label("¡Tiempo agotado! -50 puntos");
        lbl.setStyle("-fx-background-color: rgba(255,0,0,0.8); -fx-text-fill: white; -fx-padding: 8px; -fx-font-size: 14px;");
        lbl.setTranslateX(x - 50);
        lbl.setTranslateY(y - 80);
        playfield.getChildren().add(lbl);

        Timer t = new Timer();
        t.schedule(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> playfield.getChildren().remove(lbl));
            }
        }, 2000);
    }

    private void showSpeedIncreaseMessage() {
        Label lbl = new Label("¡Velocidad aumentada! Nivel " + (currentLevelIndex + 1));
        lbl.setStyle("-fx-background-color: rgba(0,255,0,0.8); -fx-text-fill: white; -fx-padding: 15px; -fx-font-size: 20px; -fx-font-weight: bold;");
        lbl.setTranslateX(250);
        lbl.setTranslateY(250);
        playfield.getChildren().add(lbl);

        Timer t = new Timer();
        t.schedule(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> playfield.getChildren().remove(lbl));
            }
        }, 3000);
    }
    
    private void showFeedbackMessage(String message, Color color) {
        Platform.runLater(() -> {
            feedbackLabel.setText(message);
            feedbackLabel.setTextFill(color);
            feedbackLabel.setVisible(true);
            
            // Ocultar después de 1.5 segundos
            Timer t = new Timer();
            t.schedule(new TimerTask() {
                @Override
                public void run() {
                    Platform.runLater(() -> {
                        feedbackLabel.setVisible(false);
                    });
                }
            }, 1500);
        });
    }

    private void playCorrectSound() {
        try {
            AudioClip clip = new AudioClip(getClass().getResource("/sounds/correct.wav").toString());
            clip.play();
        } catch (Exception ignored) {}
    }

    private void playIncorrectSound() {
        try {
            AudioClip clip = new AudioClip(getClass().getResource("/sounds/error.wav").toString());
            clip.play();
        } catch (Exception ignored) {}
    }

    private void spawnParticles(double x, double y) {
        for (int i = 0; i < 12; i++) {
            Particle p = new Particle(x + 20, y + 20);
            particles.add(p);
            playfield.getChildren().add(p);
        }
    }

    private void gameOver() {
        gameLoop.stop();
        Label over = new Label("Juego terminado. Puntaje: " + score);
        over.setFont(new Font(36));
        over.setTextFill(Color.RED);
        over.setTranslateX(200);
        over.setTranslateY(200);
        playfield.getChildren().add(over);
    }

    private void victory() {
        gameLoop.stop();
        Label win = new Label("¡Completaste los niveles! Puntaje: " + score);
        win.setFont(new Font(30));
        win.setTextFill(Color.LIMEGREEN);
        win.setTranslateX(150);
        win.setTranslateY(200);
        playfield.getChildren().add(win);
    }
}

