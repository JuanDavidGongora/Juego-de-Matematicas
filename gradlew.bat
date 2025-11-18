@echo off
setlocal
rem ----------------------------------------------------------------------------
rem Gradle start up script for Windows (minimal wrapper)
rem ----------------------------------------------------------------------------
set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.

set WRAPPER_JAR=%DIRNAME%gradle\wrapper\gradle-wrapper.jar

if not exist "%WRAPPER_JAR%" (
	echo Gradle wrapper JAR not found: %WRAPPER_JAR%
	exit /b 1
)

java -jar "%WRAPPER_JAR%" %*
