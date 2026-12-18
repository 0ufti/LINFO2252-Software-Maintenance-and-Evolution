@echo off
cd /d "%~dp0"
if errorlevel 1 exit /b 1
if not exist out mkdir out
javac -encoding UTF-8 -sourcepath src -d out src\Main.java src\features\*.java
if errorlevel 1 (
    pause
    exit /b 1
)
java -cp out Main %*
pause
