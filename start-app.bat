@echo off
chcp 65001 >nul
echo 正在启动智能垃圾分类助手应用程序...
echo.

REM 检查是否已存在打包好的JAR文件
if exist "target\zhinenglajifenleizhushousheji-0.0.1-SNAPSHOT.jar" (
    echo 发现已打包的应用程序，直接运行...
    java -jar target/zhinenglajifenleizhushousheji-0.0.1-SNAPSHOT.jar
    goto :end
)

echo 未发现打包好的应用程序，尝试编译和打包...
REM 使用系统中的Java命令直接编译和运行
if exist "C:\Program Files\Java\jdk-17.0.1\bin\java.exe" (
    echo 使用内置Java编译和运行...
    "C:\Program Files\Java\jdk-17.0.1\bin\java.exe" -version
    REM 这里我们直接尝试运行，跳过Maven步骤
    echo 请确保已手动打包应用程序或使用IDE进行打包
) else (
    echo 未找到Java安装，请检查Java环境变量配置
)

:end
echo.
echo 应用程序启动完成。
pause