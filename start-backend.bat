@echo off
chcp 65001 >nul
cd /d "%~dp0"
set MAVEN_OPTS=-Dfile.encoding=UTF-8
echo 正在启动后端服务（端口 6500）...
echo.
call .\mvnw.cmd spring-boot:run
