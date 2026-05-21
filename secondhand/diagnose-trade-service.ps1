# Trade-Service Sa-Token 配置诊断脚本
# 用于诊断和解决订单接口 401 问题

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Trade-Service Sa-Token 配置诊断工具" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 1. 检查 trade-service 是否运行
Write-Host "[1/5] 检查 trade-service (端口 8083) 是否运行..." -ForegroundColor Yellow
$tradeService = Get-NetTCPConnection -LocalPort 8083 -ErrorAction SilentlyContinue
if ($tradeService) {
    Write-Host "✓ trade-service 正在运行 (PID: $($tradeService.OwningProcess))" -ForegroundColor Green
} else {
    Write-Host "✗ trade-service 未运行！请先启动 trade-service" -ForegroundColor Red
    Write-Host ""
    Write-Host "建议操作：" -ForegroundColor Yellow
    Write-Host "1. 在 IDE 中启动 TradeApplication" -ForegroundColor White
    Write-Host "2. 或使用 Maven 命令: mvn spring-boot:run" -ForegroundColor White
    exit 1
}

# 2. 检查配置文件
Write-Host ""
Write-Host "[2/5] 检查 application.yml 中的 Sa-Token 配置..." -ForegroundColor Yellow
$configPath = "D:\Downloaded Programs\xwechat_files\wxid_zk709rqqqgka22_e6e0\msg\file\2026-04\secondhand\03-service\trade-service\src\main\resources\application.yml"
if (Test-Path $configPath) {
    $configContent = Get-Content $configPath -Raw
    if ($configContent -match "sa-token:" -and 
        $configContent -match "token-name: Authorization" -and 
        $configContent -match "token-prefix: Bearer") {
        Write-Host "✓ Sa-Token 配置存在且正确" -ForegroundColor Green
        Write-Host "  - token-name: Authorization" -ForegroundColor Gray
        Write-Host "  - token-prefix: Bearer" -ForegroundColor Gray
        Write-Host "  - is-read-header: true" -ForegroundColor Gray
    } else {
        Write-Host "✗ Sa-Token 配置缺失或不正确" -ForegroundColor Red
        Write-Host "  请确保 application.yml 包含以下配置：" -ForegroundColor Yellow
        Write-Host @"
sa-token:
  token-name: Authorization
  token-prefix: Bearer
  is-read-header: true
  is-read-cookie: false
  timeout: 2592000
  is-concurrent: true
  is-share: true
  token-style: uuid
  is-log: false
  active-timeout: -1
"@ -ForegroundColor White
        exit 1
    }
} else {
    Write-Host "✗ 配置文件不存在: $configPath" -ForegroundColor Red
    exit 1
}

# 3. 检查 Nacos 配置
Write-Host ""
Write-Host "[3/5] 检查 Nacos 配置中心..." -ForegroundColor Yellow
Write-Host "提示: 如果使用了 Nacos 配置中心，需要检查 sh-trade.yaml 配置" -ForegroundColor Cyan
Write-Host "访问 Nacos 控制台: http://127.0.0.1:8848/nacos" -ForegroundColor White
Write-Host "Data ID: sh-trade.yaml" -ForegroundColor White
Write-Host "Group: DEFAULT_GROUP" -ForegroundColor White
Write-Host ""
$checkNacos = Read-Host "是否已在 Nacos 中检查配置? (y/n)"
if ($checkNacos -eq "y" -or $checkNacos -eq "Y") {
    Write-Host "✓ 请确保 Nacos 中的 sa-token 配置与本地配置一致" -ForegroundColor Green
} else {
    Write-Host "⚠ 建议检查 Nacos 配置，Nacos 配置会覆盖本地配置" -ForegroundColor Yellow
}

# 4. 测试订单接口
Write-Host ""
Write-Host "[4/5] 测试订单列表接口..." -ForegroundColor Yellow
Write-Host "请先在浏览器中登录，然后从浏览器开发者工具复制 token" -ForegroundColor Cyan
Write-Host ""
$token = Read-Host "请输入你的登录 Token (从浏览器 localStorage 或 Cookie 中获取)"

if ([string]::IsNullOrWhiteSpace($token)) {
    Write-Host "✗ Token 不能为空" -ForegroundColor Red
    exit 1
}

# 测试接口
Write-Host ""
Write-Host "正在测试 GET http://localhost:8083/order/list?pageNum=1&pageSize=10 ..." -ForegroundColor Gray
try {
    $headers = @{
        "Authorization" = "Bearer $token"
        "Content-Type" = "application/json"
    }
    
    $response = Invoke-RestMethod -Uri "http://localhost:8083/order/list?pageNum=1&pageSize=10" -Method Get -Headers $headers -ErrorAction Stop
    
    Write-Host "✓ 接口调用成功！" -ForegroundColor Green
    Write-Host "响应状态码: 200" -ForegroundColor Green
    Write-Host "响应内容:" -ForegroundColor Cyan
    $response | ConvertTo-Json -Depth 10 | Write-Host
    
} catch {
    $statusCode = $_.Exception.Response.StatusCode.value__
    $errorMsg = $_.Exception.Message
    
    Write-Host "✗ 接口调用失败" -ForegroundColor Red
    Write-Host "HTTP 状态码: $statusCode" -ForegroundColor Yellow
    
    if ($statusCode -eq 401) {
        Write-Host ""
        Write-Host "错误原因: 401 Unauthorized (未授权)" -ForegroundColor Red
        Write-Host ""
        Write-Host "可能的原因：" -ForegroundColor Yellow
        Write-Host "1. trade-service 未重启，配置未生效" -ForegroundColor White
        Write-Host "2. Nacos 配置覆盖了本地配置" -ForegroundColor White
        Write-Host "3. Token 格式不正确或已过期" -ForegroundColor White
        Write-Host "4. Redis 连接失败，无法验证 token" -ForegroundColor White
        Write-Host ""
        Write-Host "解决方案：" -ForegroundColor Cyan
        Write-Host "1. 重启 trade-service (必须！)" -ForegroundColor White
        Write-Host "2. 检查 Nacos 中的 sh-trade.yaml 配置" -ForegroundColor White
        Write-Host "3. 重新登录获取新 token" -ForegroundColor White
        Write-Host "4. 检查 Redis 是否正常运行" -ForegroundColor White
    } elseif ($statusCode -eq 502 -or $statusCode -eq 503) {
        Write-Host ""
        Write-Host "错误原因: 服务不可用" -ForegroundColor Red
        Write-Host "请检查 trade-service 是否正常启动" -ForegroundColor White
    } else {
        Write-Host ""
        Write-Host "错误信息: $errorMsg" -ForegroundColor Yellow
    }
}

# 5. 提供重启建议
Write-Host ""
Write-Host "[5/5] 完成诊断" -ForegroundColor Yellow
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "总结与建议" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "如果看到 401 错误，请按以下步骤操作：" -ForegroundColor Yellow
Write-Host ""
Write-Host "步骤 1: 重启 trade-service" -ForegroundColor White
Write-Host "  - 在 IDE 中停止并重新启动 TradeApplication" -ForegroundColor Gray
Write-Host "  - 等待服务完全启动（查看控制台日志）" -ForegroundColor Gray
Write-Host ""
Write-Host "步骤 2: 如果使用 Nacos，同步配置" -ForegroundColor White
Write-Host "  - 访问 http://127.0.0.1:8848/nacos" -ForegroundColor Gray
Write-Host "  - 找到 sh-trade.yaml 配置" -ForegroundColor Gray
Write-Host "  - 添加或更新 sa-token 配置（与 application.yml 一致）" -ForegroundColor Gray
Write-Host ""
Write-Host "步骤 3: 重新登录" -ForegroundColor White
Write-Host "  - 清除浏览器缓存和 Cookie" -ForegroundColor Gray
Write-Host "  - 重新登录获取新 token" -ForegroundColor Gray
Write-Host ""
Write-Host "步骤 4: 再次测试" -ForegroundColor White
Write-Host "  - 点击「我的订单」" -ForegroundColor Gray
Write-Host "  - 或在浏览器开发者工具 Network 中查看 /api/order/list 请求" -ForegroundColor Gray
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
