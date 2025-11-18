# Juego de Matemáticas

Un juego educativo de matemáticas desarrollado en Java con JavaFX.

## Descripción

Juego interactivo donde el jugador debe resolver problemas matemáticos disparando a naves extraterrestres. Las naves aparecen desde ambos lados de la pantalla y el jugador debe responder correctamente para destruirlas.

## Características

- **Niveles progresivos**: Sumas, restas y multiplicaciones
- **Naves extraterrestres**: Aparecen aleatoriamente desde ambos lados de la pantalla
- **Movimiento en zigzag**: Las naves se mueven en patrones ondulatorios
- **Sistema de puntuación**: Gana puntos por respuestas correctas
- **Fondo estrellado**: Ambiente espacial inmersivo
- **Feedback visual**: Mensajes grandes de "CORRECTO" o "ERROR"

## Requisitos

- Java 11 o superior
- Gradle 8.4 o superior

## Cómo ejecutar

### Windows
```bash
.\ejecutar-simple.bat
```

### Linux/Mac
```bash
./gradlew run
```

## Estructura del Proyecto

```
src/main/java/com/example/mathgame/
├── Main.java           # Punto de entrada
├── Game.java           # Lógica principal del juego
├── MathObstacle.java   # Naves extraterrestres con preguntas
├── Level.java          # Definición de niveles
├── Player.java         # Jugador
└── Particle.java       # Efectos visuales
```

## Tecnologías

- Java 11
- JavaFX 17.0.1
- Gradle

## Autor

JuanDavidGongora

