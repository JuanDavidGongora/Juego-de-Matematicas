@echo off
echo Compilando proyecto...
echo.

REM Crear directorio de salida
if not exist "build\classes\java\main" mkdir "build\classes\java\main"
if not exist "build\libs" mkdir "build\libs"

REM Compilar código Java
javac -d "build\classes\java\main" -cp "build\classes\java\main" -sourcepath "src\main\java" "src\main\java\com\example\mathgame\*.java"

if errorlevel 1 (
    echo Error al compilar. Asegurate de tener JavaFX en el classpath.
    echo.
    echo Para ejecutar con Gradle (recomendado):
    echo   .\gradlew.bat run
    pause
    exit /b 1
)

echo.
echo Ejecutando aplicación...
echo.

REM Ejecutar la aplicación
java -cp "build\classes\java\main;src\main\resources" --module-path "build\libs" --add-modules javafx.controls,javafx.fxml com.example.mathgame.Main

pause

