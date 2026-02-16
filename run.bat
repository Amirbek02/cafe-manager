@echo off
cd /d "%~dp0"
echo Starting Cafe Manager...
call mvn -q javafx:run
if errorlevel 1 pause
