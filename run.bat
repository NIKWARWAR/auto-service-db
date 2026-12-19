@echo off
cd /d "%~dp0"
java -cp "app\auto-service-1.0.jar;lib\*" sto.Main
pause
