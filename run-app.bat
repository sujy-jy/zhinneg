@echo off
chcp 65001 >nul
set MAVEN_OPTS=-Dfile.encoding=UTF-8
echo 正在启动智能垃圾分类助手应用程序...
echo.
call mvn spring-boot:run
pause