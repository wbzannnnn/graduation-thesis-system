# 重启前后端服务脚本
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  重启毕业论文选题系统服务" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 停止后端服务（端口 8080）
Write-Host "正在停止后端服务..." -ForegroundColor Yellow
$backendProcess = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique
if ($backendProcess) {
    Stop-Process -Id $backendProcess -Force -ErrorAction SilentlyContinue
    Write-Host "已停止后端服务" -ForegroundColor Green
    Start-Sleep -Seconds 2
} else {
    Write-Host "后端服务未运行" -ForegroundColor Gray
}

# 停止前端服务（端口 5173）
Write-Host "正在停止前端服务..." -ForegroundColor Yellow
$frontendProcess = Get-NetTCPConnection -LocalPort 5173 -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique
if ($frontendProcess) {
    Stop-Process -Id $frontendProcess -Force -ErrorAction SilentlyContinue
    Write-Host "已停止前端服务" -ForegroundColor Green
    Start-Sleep -Seconds 2
} else {
    Write-Host "前端服务未运行" -ForegroundColor Gray
}

Write-Host ""
Write-Host "等待服务完全停止..." -ForegroundColor Yellow
Start-Sleep -Seconds 3

# 获取脚本所在目录
$scriptPath = Split-Path -Parent $MyInvocation.MyCommand.Path

# 启动后端
Write-Host "正在启动后端服务 (端口 8080)..." -ForegroundColor Green
$backendPath = Join-Path $scriptPath "graduation-thesis-backend"
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$backendPath'; Write-Host '后端服务启动中...' -ForegroundColor Green; mvn spring-boot:run"

# 等待后端启动
Write-Host "等待后端启动..." -ForegroundColor Yellow
Start-Sleep -Seconds 5

# 启动前端
Write-Host "正在启动前端服务 (端口 5173)..." -ForegroundColor Green
$frontendPath = Join-Path $scriptPath "graduation-thesis-frontend"
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$frontendPath'; Write-Host '前端服务启动中...' -ForegroundColor Green; npm run dev"

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "重启完成！" -ForegroundColor Green
Write-Host "后端地址: http://localhost:8080" -ForegroundColor Green
Write-Host "前端地址: http://localhost:5173" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "提示: 两个服务已在新的 PowerShell 窗口中运行" -ForegroundColor Yellow
Write-Host "按任意键退出..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")


