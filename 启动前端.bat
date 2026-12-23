@echo off
chcp 65001 >nul
echo ========================================
echo   启动毕业论文选题系统前端服务
echo ========================================
echo.

cd graduation-thesis-frontend
echo 正在启动前端服务（端口 5173）...
echo 启动后会自动打开浏览器
echo.

npm run dev

pause

