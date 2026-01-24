@echo off
cd /d "%~dp0"

echo Cleaning old .class files...
del /s /q *.class 2>nul

echo Building for Java 8 (--release 8)...
javac --release 8 Main.java

if %ERRORLEVEL% neq 0 (
    echo Build failed.
    exit /b 1
)

echo Build OK. Run with:  java Main
