# 智能垃圾分类助手部署指南 (Windows/Linux)

本指南介绍如何在 Windows 环境下原生部署本项目，以及如何配置 Gitee 自动化构建。

## 1. 环境准备

确保服务器安装了以下软件：
- **JDK 17+**: 运行 `java -version` 检查。
- **Maven 3.6+**: 运行 `mvn -v` 检查。
- **MySQL 8.0**: 确保服务已启动。
- **Redis**: 确保服务已启动。
- **Node.js 18+** (可选，如果需要构建前端)。

## 2. 快速部署 (Windows)

我们提供了优化后的批处理脚本，支持一键构建和后台运行。

### 步骤 1: 构建项目
双击运行根目录下的 `build-package.bat`。
该脚本会执行 `mvn clean package`，并在 `target/` 目录下生成可执行 JAR 包。

### 步骤 2: 启动服务
双击运行 `start-server.bat`。
- 服务将在后台启动。
- 日志文件位于 `logs/app.log`。
- 进程 ID 将保存在 `app.pid` 文件中。

### 步骤 3: 停止服务
双击运行 `stop-server.bat`。
- 脚本会自动读取 PID 并优雅关闭服务。

## 3. 手动部署 (Linux/Generic)

如果您在 Linux 环境下部署：

```bash
# 构建
mvn clean package -DskipTests

# 启动 (后台运行)
nohup java -jar target/zhinenglajifenleizhushousheji-0.0.1-SNAPSHOT.jar > app.log 2>&1 &
echo $! > app.pid

# 停止
kill $(cat app.pid)
```

## 4. 数据库配置

请修改 `src/main/resources/application.yml` 中的数据库配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/zhinenglajifenleizhushousheji?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8
    username: root
    password: your_password
```

## 5. Gitee Go (CI/CD) 配置

如果您使用 Gitee 托管代码，可以启用 Gitee Go 流水线。
请参考 Gitee 官方文档配置 Maven 构建任务，构建命令同上。

推荐的 `.gitee-go.yml` 配置示例：

```yaml
version: '1.0'
name: maven-build
displayName: Maven构建
triggers:
  push:
    branches:
      - master
stages:
  - name: compile
    displayName: 编译打包
    steps:
      - step: mavenbuild@1
        name: maven-build
        displayName: Maven构建
        inputs:
          goals: |
            clean
            package
            -DskipTests
          mavenVersion: 3.6.3
          jdkVersion: 17
```
