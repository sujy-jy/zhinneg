@echo off
chcp 65001 >nul
echo 正在解决 Maven 编译器插件错误...
echo.

REM 创建必要的配置文件
if not exist .mvn mkdir .mvn
echo -Dfile.encoding=UTF-8 > .mvn/jvm.config
echo -Dmaven.compiler.source=17 > .mvn/maven.config
echo -Dmaven.compiler.target=17 >> .mvn/maven.config

echo 正在清理项目...
call mvn clean

echo.
echo 正在编译项目...
call mvn compile

echo.
echo 如果编译成功，你现在可以运行应用程序:
echo 双击 run-app.bat 或在命令行运行: mvn spring-boot:run
echo.

pause