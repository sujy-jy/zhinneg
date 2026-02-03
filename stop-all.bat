@echo off
cd /d "%~dp0"
powershell -ExecutionPolicy Bypass -File "scripts/stop_all.ps1"
