@echo off
chcp 65001 >nul
set MAVEN_OPTS=-Dfile.encoding=UTF-8
echo 正在构建并后台启动智能垃圾分类助手后端服务...
echo.
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
  echo 构建失败，请检查控制台输出。
  pause
  exit /b %errorlevel%
)
echo.
powershell -ExecutionPolicy Bypass -File "scripts/start_server.ps1"
echo.
echo 已尝试后台启动服务，日志请查看 logs/app.log
pause
