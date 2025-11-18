# Script para descargar e instalar Gradle si no está disponible
$ErrorActionPreference = 'Stop'

Write-Host "Verificando instalación de Gradle..." -ForegroundColor Cyan

# Verificar si Gradle ya está instalado
$gradleInstalled = $false
try {
    $gradleVersion = & gradle --version 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Gradle ya está instalado:" -ForegroundColor Green
        $gradleVersion | Select-Object -First 3
        $gradleInstalled = $true
    }
} catch {
    $gradleInstalled = $false
}

if (-not $gradleInstalled) {
    Write-Host "Gradle no está instalado. Descargando Gradle 8.4..." -ForegroundColor Yellow
    
    $gradleVersion = "8.4"
    $gradleUrl = "https://services.gradle.org/distributions/gradle-${gradleVersion}-bin.zip"
    $tempDir = "$env:TEMP\gradle-setup"
    $zipFile = "$tempDir\gradle.zip"
    $extractDir = "$tempDir\gradle"
    $gradleHome = "$PSScriptRoot\.gradle\gradle-$gradleVersion"
    
    # Crear directorios temporales
    New-Item -ItemType Directory -Force -Path $tempDir | Out-Null
    New-Item -ItemType Directory -Force -Path $extractDir | Out-Null
    
    try {
        # Descargar Gradle
        Write-Host "Descargando desde $gradleUrl..." -ForegroundColor Yellow
        Invoke-WebRequest -Uri $gradleUrl -OutFile $zipFile -UseBasicParsing
        
        # Extraer
        Write-Host "Extrayendo..." -ForegroundColor Yellow
        Expand-Archive -Path $zipFile -DestinationPath $extractDir -Force
        
        # Mover a la ubicación final
        $extractedGradle = Get-ChildItem -Path $extractDir -Directory | Select-Object -First 1
        if (Test-Path $gradleHome) {
            Remove-Item $gradleHome -Recurse -Force
        }
        Move-Item -Path $extractedGradle.FullName -Destination $gradleHome -Force
        
        Write-Host "Gradle instalado en: $gradleHome" -ForegroundColor Green
        
        # Limpiar
        Remove-Item $tempDir -Recurse -Force
        
        # Ejecutar con Gradle local
        $gradleCmd = "$gradleHome\bin\gradle.bat"
        Write-Host "`nEjecutando proyecto..." -ForegroundColor Cyan
        & $gradleCmd run
        
    } catch {
        Write-Host "Error: $_" -ForegroundColor Red
        exit 1
    }
} else {
    Write-Host "`nEjecutando proyecto..." -ForegroundColor Cyan
    & gradle run
}

