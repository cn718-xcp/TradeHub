# 快速重启 trade-service 并验证配置
# 用于解决订单接口 401 问题

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "快速重启 trade-service" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 查找并停止 trade-service 进程
Write-Host "[1/3] 查找运行中的 trade-service..." -ForegroundColor Yellow
$processes = Get-Process | Where-Object {
    $_.MainWindowTitle -like "*TradeApplication*" -or 
    $_.CommandLine -like "*trade-service*" -or
    (Get-NetTCPConnection -OwningProcess $_.Id -LocalPort 8083 -ErrorAction SilentlyContinue)
} -ErrorAction SilentlyContinue

if ($processes) {
    Write-Host "找到 trade-service 进程，正在停止..." -ForegroundColor Yellow
    foreach ($proc in $processes) {
        Write-Host "  - 停止进程 PID: $($proc.Id) ($($proc.ProcessName))" -ForegroundColor Gray
        Stop-Process -Id $proc.Id -Force -ErrorAction SilentlyContinue
    }
    Start-Sleep -Seconds 3
    Write-Host "✓ trade-service 已停止" -ForegroundColor Green
} else {
    Write-Host "⚠ 未找到运行中的 trade-service" -ForegroundColor Yellow
}

# 等待端口释放
Write-Host ""
Write-Host "[2/3] 等待端口 8083 释放..." -ForegroundColor Yellow
$maxWait = 10
$waited = 0
while ($waited -lt $maxWait) {
    $portInUse = Get-NetTCPConnection -LocalPort 8083 -ErrorAction SilentlyContinue
    if (-not $portInUse) {
        Write-Host "✓ 端口 8083 已释放" -ForegroundColor Green
        break
    }
    Start-Sleep -Seconds 1
    $waited++
    Write-Host "  等待中... ($waited/$maxWait)" -ForegroundColor Gray
}

if ($waited -eq $maxWait) {
    Write-Host "✗ 端口 8083 仍未释放，可能需要手动检查" -ForegroundColor Red
}

# 提示用户启动服务
Write-Host ""
Write-Host "[3/3] 请手动启动 trade-service" -ForegroundColor Cyan
Write-Host ""
Write-Host "启动方式（选择一种）：" -ForegroundColor Yellow
Write-Host ""
Write-Host "方式 1: 在 IDE 中启动" -ForegroundColor White
Write-Host "  1. 打开 IntelliJ IDEA 或 Eclipse" -ForegroundColor Gray
Write-Host "  2. 找到 TradeApplication.java" -ForegroundColor Gray
Write-Host "  3. 右键 -> Run 'TradeApplication'" -ForegroundColor Gray
Write-Host ""
Write-Host "方式 2: 使用 Maven 命令" -ForegroundColor White
Write-Host "  cd 'D:\Downloaded Programs\xwechat_files\wxid_zk709rqqqgka22_e6e0\msg\file\2026-04\secondhand\03-service\trade-service'" -ForegroundColor Gray
Write-Host "  mvn spring-boot:run" -ForegroundColor Gray
Write-Host ""

$continue = Read-Host "服务启动完成后，按 Enter 继续验证..."

# 验证服务是否启动
Write-Host ""
Write-Host "验证 trade-service 启动状态..." -ForegroundColor Yellow
$maxWait = 30
$waited = 0
$started = $false

while ($waited -lt $maxWait) {
    try {
        $response = Invoke-RestMethod -Uri "http://localhost:8083/actuator/health" -Method Get -TimeoutSec 2 -ErrorAction Stop
        Write-Host "✓ trade-service 已成功启动！" -ForegroundColor Green
        $started = $true
        break
    } catch {
        $portCheck = Get-NetTCPConnection -LocalPort 8083 -ErrorAction SilentlyContinue
        if ($portCheck) {
            Write-Host "  服务正在启动... ($waited/$maxWait)" -ForegroundColor Gray
            Start-Sleep -Seconds 2
            $waited += 2
        } else {
            Write-Host "  等待服务启动... ($waited/$maxWait)" -ForegroundColor Gray
            Start-Sleep -Seconds 2
            $waited += 2
        }
    }
}

if (-not $started) {
    Write-Host ""
    Write-Host "⚠ 未能自动检测到服务启动，但不代表启动失败" -ForegroundColor Yellow
    Write-Host "  请查看 IDE 控制台或终端输出确认服务状态" -ForegroundColor Gray
}

# 测试订单接口
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试订单接口" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$testNow = Read-Host "是否现在测试订单接口? (需要输入 token) (y/n)"
if ($testNow -eq "y" -or $testNow -eq "Y") {
    & "D:\Downloaded Programs\xwechat_files\wxid_zk709rqqqgka22_e6e0\msg\file\2026-04\secondhand\diagnose-trade-service.ps1"
} else {
    Write-Host ""
    Write-Host "稍后可以运行诊断脚本进行测试：" -ForegroundColor Cyan
    Write-Host ".\diagnose-trade-service.ps1" -ForegroundColor White
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "完成！" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步操作：" -ForegroundColor Yellow
Write-Host "1. 如果之前前端已经清除了 token，请重新登录" -ForegroundColor White
Write-Host "2. 点击「我的订单」测试是否正常" -ForegroundColor White
Write-Host "3. 如果仍有问题，查看浏览器开发者工具 Network 面板中的请求详情" -ForegroundColor White
Write-Host ""
