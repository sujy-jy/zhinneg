@echo off
chcp 65001 >nul
echo ==========================================
echo       Smart Garbage Classification
echo          Build & Package Script
echo ==========================================

echo [1/3] Cleaning target directory...
call mvn clean

echo [2/3] Packaging application (Skipping Tests)...
call mvn package -DskipTests

if %errorlevel% neq 0 (
    echo Build Failed!
    pause
    exit /b %errorlevel%
)

echo [3/3] Build Success! JAR is in target/
echo.
echo You can now run 'start-server.bat'
pause
