@echo off
echo ========================================
echo   Ejecutando Juego Matematicas
echo ========================================
echo.

REM Verificar Java
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java no está instalado o no está en el PATH.
    echo Por favor instala Java 11 o superior.
    pause
    exit /b 1
)

REM Buscar Gradle en la ubicación temporal
set GRADLE_BAT=%TEMP%\gradle-8.4\gradle-8.4\bin\gradle.bat

if exist "%GRADLE_BAT%" (
    echo Ejecutando con Gradle...
    call "%GRADLE_BAT%" run
    goto :end
)

REM Si no está en TEMP, intentar con gradlew.bat
if exist "gradlew.bat" (
    echo Ejecutando con Gradle Wrapper...
    call gradlew.bat run
    goto :end
)

echo ERROR: No se encontró Gradle.
echo Por favor ejecuta primero: setup-gradle.ps1
pause
exit /b 1

:end
if errorlevel 1 (
    echo.
    echo ERROR: No se pudo ejecutar el proyecto.
    pause
)

