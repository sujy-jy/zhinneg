@echo off
chcp 65001 >nul
cd /d "%~dp0frontend\garbage-sort"
echo 正在启动前端服务（端口 5176）...
echo.
npm run dev -- --host 0.0.0.0 --port 5176
