@echo off
chcp 65001 > nul
cd /d "%~dp0"
call mvn -q compile
if errorlevel 1 (
    echo Compilation failed. Check Java 21 and Maven.
    pause
    exit /b 1
)
java -cp target/classes catalog.Main
pause
