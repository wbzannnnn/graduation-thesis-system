@echo off
chcp 65001 >nul
echo ========================================
echo   启动毕业论文选题系统后端服务
echo ========================================
echo.

cd graduation-thesis-backend
echo 正在启动后端服务（端口 8080）...
echo.

mvn spring-boot:run

pause

