# 同时启动前端和后端
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  毕业论文选题系统 - 启动脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 启动后端（在新窗口中）
Write-Host "正在启动后端服务 (端口 8080)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\graduation-thesis-backend'; mvn spring-boot:run"

# 等待后端启动
Write-Host "等待后端启动..." -ForegroundColor Yellow
Start-Sleep -Seconds 5

# 启动前端（在新窗口中）
Write-Host "正在启动前端服务 (端口 5173)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$PSScriptRoot\graduation-thesis-frontend'; npm run dev"

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "启动完成！" -ForegroundColor Green
Write-Host "后端地址: http://localhost:8080" -ForegroundColor Green
Write-Host "前端地址: http://localhost:5173" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "提示: 两个服务已在新的 PowerShell 窗口中运行" -ForegroundColor Yellow
Write-Host "按任意键退出此脚本（服务将继续运行）..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")


