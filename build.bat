@echo off
setlocal
cd /d "%~dp0"

echo Cleaning output directory...
if exist out (
  rmdir /s /q out
)
mkdir out

echo Compiling with Java --release 8...
javac --release 8 -d out Main.java combat\*.java game\*.java item\*.java monster\*.java player\*.java
if errorlevel 1 (
  echo Build failed.
  exit /b 1
)

echo Build OK. Launching game...
java -cp out Main
exit /b 0
