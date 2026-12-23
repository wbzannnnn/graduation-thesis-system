@echo off
chcp 65001 >nul
echo ========================================
echo   检查服务状态
echo ========================================
echo.

echo [1] 检查后端服务（端口 8080）...
netstat -ano | findstr "LISTENING" | findstr ":8080"
if %errorlevel% == 0 (
    echo ✅ 后端服务正在运行
) else (
    echo ❌ 后端服务未运行
    echo    请运行: 启动后端.bat
)
echo.

echo [2] 检查前端服务（端口 5173）...
netstat -ano | findstr "LISTENING" | findstr ":5173"
if %errorlevel% == 0 (
    echo ✅ 前端服务正在运行
) else (
    echo ❌ 前端服务未运行
    echo    请运行: 启动前端.bat
)
echo.

echo ========================================
pause


