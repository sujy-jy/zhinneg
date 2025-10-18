@echo off
echo 正在启动智能垃圾分类助手项目...

echo 注意：如果遇到Maven依赖问题，请确保已正确配置Spring官方仓库
echo 或参考README.md中的解决方案

echo 启动后端服务...
start "后端服务" mvnw spring-boot:run

echo 等待后端服务启动...
timeout /t 10 /nobreak >nul

echo 启动前端服务...
cd frontend/garbage-sort
start "前端服务" npm run dev

echo 项目启动完成！
echo 后端服务地址: http://localhost:8080
echo 前端服务地址: http://localhost:3000
pause