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

REM Intentar usar Gradle Wrapper primero
if exist "gradlew.bat" (
    echo Ejecutando con Gradle Wrapper...
    call gradlew.bat run
    goto :end
)

REM Si el wrapper no funciona, intentar con Gradle local
if exist ".gradle\gradle-8.4\bin\gradle.bat" (
    echo Ejecutando con Gradle local...
    call .\.gradle\gradle-8.4\bin\gradle.bat run
    goto :end
)

REM Última opción: usar el script de PowerShell para instalar Gradle
echo Gradle no encontrado. Descargando e instalando...
powershell -ExecutionPolicy Bypass -File "setup-gradle.ps1"

:end
if errorlevel 1 (
    echo.
    echo ERROR: No se pudo ejecutar el proyecto.
    echo.
    echo Soluciones posibles:
    echo 1. Verifica que Java 11 o superior esté instalado
    echo 2. Ejecuta: gradlew.bat build
    echo 3. Luego ejecuta: gradlew.bat run
)
pause

