@echo off
chcp 65001 >nul
set JAVA_HOME=C:\Program Files\Java\jdk-17.0.1
set MAVEN_OPTS=-Dfile.encoding=UTF-8
echo 正在执行 mvn compile...
call mvnw compile
echo 命令执行完成。
pause