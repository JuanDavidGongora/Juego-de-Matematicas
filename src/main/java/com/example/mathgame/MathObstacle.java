package com.example.mathgame;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.concurrent.ThreadLocalRandom;

public class MathObstacle {
    private final Group view;
    private final Rectangle timerBar;
    private double speed = 1.0;
    private final Level level;
    private final String questionText;
    private final int answer;
    
    // Temporizador: tiempo límite para responder (en segundos)
    private static final double TIME_LIMIT = 15.0; // 15 segundos para responder
    private double timeRemaining = TIME_LIMIT;
    private boolean timeExpired = false;
    
    // Movimiento en zig zag
    private double initialY; // Posición Y inicial
    private double zigZagTime = 0; // Tiempo acumulado para el zig zag
    private double zigZagAmplitude = 30; // Amplitud del zig zag (cuánto sube/baja)
    private double zigZagFrequency = 2.0; // Frecuencia del zig zag (qué tan rápido oscila)
    
    // Dirección de movimiento: true = desde izquierda hacia derecha, false = desde derecha hacia izquierda
    private boolean movingRight = false;

    public MathObstacle(double x, double y, Level level, boolean fromRight) {
        this.level = level;
        this.movingRight = !fromRight; // Si viene de la derecha, se mueve hacia la izquierda (false)

        // generate question
        int[] terms = new int[level.getTerms()];
        for (int i = 0; i < terms.length; i++) {
            terms[i] = ThreadLocalRandom.current().nextInt(level.getMin(), level.getMax()+1);
        }

        StringBuilder sb = new StringBuilder();
        int res = 0;
        if (level.getOp() == Level.Operation.SUM) {
            res = 0;
            for (int i=0;i<terms.length;i++) {
                res += terms[i];
                sb.append(terms[i]);
                if (i<terms.length-1) sb.append(" + ");
            }
        } else if (level.getOp() == Level.Operation.SUB) {
            res = terms[0];
            sb.append(terms[0]);
            for (int i=1;i<terms.length;i++) {
                res -= terms[i];
                sb.append(" - ").append(terms[i]);
            }
        } else if (level.getOp() == Level.Operation.MUL) {
            res = 1;
            for (int i=0;i<terms.length;i++) {
                res *= terms[i];
                sb.append(terms[i]);
                if (i<terms.length-1) sb.append(" × ");
            }
        } else {
            // fallback
            res = terms[0];
            sb.append(terms[0]);
        }

        questionText = sb.toString();
        answer = res;

        // Crear nave espacial/extraterrestre
        Group spaceship = createSpaceship();
        spaceship.setTranslateX(x);
        spaceship.setTranslateY(y - 60);

        // Texto de la pregunta - tamaño reducido pero visible
        Text label = new Text(questionText);
        label.setFont(Font.font("Arial Black", FontWeight.BOLD, 20)); // Tamaño reducido
        label.setFill(Color.WHITE);
        label.setStroke(Color.BLACK);
        label.setStrokeWidth(1);
        label.setTranslateX(x - 20);
        label.setTranslateY(y - 65);

        // Barra de tiempo visual
        timerBar = new Rectangle(50, 5);
        timerBar.setFill(Color.LIME);
        timerBar.setTranslateX(x);
        timerBar.setTranslateY(y - 55);

        view = new Group(spaceship, label, timerBar);
        view.setUserData("obstacle");
        
        // Guardar posición Y inicial para el zig zag
        initialY = y - 60;
    }

    private Group createSpaceship() {
        Group ship = new Group();
        
        // Cuerpo principal de la nave (forma de platillo) - tamaño reducido
        Circle body = new Circle(25, 0, 15);
        body.setFill(Color.DARKBLUE);
        body.setStroke(Color.CYAN);
        body.setStrokeWidth(2);
        
        // Cúpula superior
        Circle dome = new Circle(25, -8, 9);
        dome.setFill(Color.DARKCYAN);
        dome.setStroke(Color.CYAN);
        dome.setStrokeWidth(1.5);
        
        // Alas laterales
        Polygon leftWing = new Polygon();
        leftWing.getPoints().addAll(
            10.0, 5.0,
            5.0, 12.0,
            12.0, 15.0,
            15.0, 8.0
        );
        leftWing.setFill(Color.NAVY);
        leftWing.setStroke(Color.CYAN);
        leftWing.setStrokeWidth(1.5);
        
        Polygon rightWing = new Polygon();
        rightWing.getPoints().addAll(
            40.0, 5.0,
            45.0, 12.0,
            38.0, 15.0,
            35.0, 8.0
        );
        rightWing.setFill(Color.NAVY);
        rightWing.setStroke(Color.CYAN);
        rightWing.setStrokeWidth(1.5);
        
        // Ventanas (ojos de extraterrestre)
        Circle window1 = new Circle(20, -6, 2.5);
        window1.setFill(Color.LIME);
        
        Circle window2 = new Circle(30, -6, 2.5);
        window2.setFill(Color.LIME);
        
        // Propulsores
        Rectangle thruster1 = new Rectangle(18, 15, 6, 4);
        thruster1.setFill(Color.ORANGE);
        thruster1.setStroke(Color.RED);
        
        Rectangle thruster2 = new Rectangle(26, 15, 6, 4);
        thruster2.setFill(Color.ORANGE);
        thruster2.setStroke(Color.RED);
        
        ship.getChildren().addAll(body, dome, leftWing, rightWing, window1, window2, thruster1, thruster2);
        return ship;
    }

    public Group getView() { return view; }
    public void setSpeed(double s) { this.speed = s; }
    public String getQuestionText() { return questionText; }
    public int getAnswer() { return answer; }
    public boolean isTimeExpired() { return timeExpired; }
    public double getTimeRemaining() { return timeRemaining; }

    public void update(double dt) {
        // Actualizar temporizador
        if (!timeExpired) {
            timeRemaining -= dt;
            if (timeRemaining <= 0) {
                timeRemaining = 0;
                timeExpired = true;
            }
            
            // Actualizar barra de tiempo visual
            double progress = timeRemaining / TIME_LIMIT;
            timerBar.setWidth(50 * progress);
            
            // Cambiar color según el tiempo restante
            if (progress > 0.5) {
                timerBar.setFill(Color.LIME);
            } else if (progress > 0.25) {
                timerBar.setFill(Color.YELLOW);
            } else {
                timerBar.setFill(Color.RED);
            }
        }
        
        // Mover obstáculo horizontalmente según la dirección
        double nx;
        if (movingRight) {
            // Moverse hacia la derecha (desde la izquierda)
            nx = view.getTranslateX() + speed * 100 * dt;
        } else {
            // Moverse hacia la izquierda (desde la derecha)
            nx = view.getTranslateX() - speed * 100 * dt;
        }
        view.setTranslateX(nx);
        
        // Movimiento en zig zag (solo cuando cruza la pantalla)
        // El zig zag se activa cuando la nave está en el centro de la pantalla
        double currentX = view.getTranslateX();
        if (currentX < 600 && currentX > 200) { // Zig zag cuando está en el centro de la pantalla
            zigZagTime += dt * zigZagFrequency;
            // Usar función seno para crear movimiento ondulatorio
            double zigZagOffset = Math.sin(zigZagTime) * zigZagAmplitude;
            view.setTranslateY(initialY + zigZagOffset);
        } else {
            // Mantener posición Y inicial cuando no está en el área de zig zag
            view.setTranslateY(initialY);
        }
        
        // Los hijos se mueven automáticamente con el grupo padre
    }
}
