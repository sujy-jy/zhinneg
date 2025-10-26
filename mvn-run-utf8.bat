@echo off
chcp 65001 >nul
set JAVA_OPTS=-Dfile.encoding=UTF-8
echo 正在执行 mvn spring-boot:run...
call mvnw spring-boot:run
echo 命令执行完成。
pause