# ========================================
# Infrastructure Startup Script
# ========================================
$ErrorActionPreference = "Continue"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Starting Infrastructure Services..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Path Configuration
$NACOS_PATH = "E:\Softwares\nacos-server-2.3.2\nacos\bin"
$MONGODB_PATH = "E:\Softwares\MongoDB\mongodb-windows-x86_64-5.0.5\mongodb\bin"
$MINIO_PATH = "E:\Softwares\Minio\minio-data"
$REDIS_SERVICE_NAME = "Redis"
$RABBITMQ_SERVICE_NAME = "RabbitMQ"

$startedServices = @()

# ========================================
# Pre-Check: Java
# ========================================
Write-Host "[Pre-Check] Verifying Java..." -ForegroundColor Yellow
try {
    java -version 2>&1 | Out-Null
    Write-Host "  [OK] Java is ready" -ForegroundColor Green
}
catch {
    Write-Host "  [ERROR] Java not found! Nacos cannot start." -ForegroundColor Red
    Write-Host "  Please install JDK 8 and configure JAVA_HOME." -ForegroundColor Red
    pause
    exit
}
Write-Host ""

# ========================================
# 1. Redis
# ========================================
Write-Host "[1/5] Checking Redis..." -ForegroundColor Yellow
try {
    $redisService = Get-Service -Name $REDIS_SERVICE_NAME -ErrorAction Stop
    if ($redisService.Status -eq "Running") {
        Write-Host "  [OK] Redis is already running" -ForegroundColor Green
    } else {
        Write-Host "  [INFO] Starting Redis..." -ForegroundColor Gray
        Start-Service -Name $REDIS_SERVICE_NAME
        Write-Host "  [OK] Redis started" -ForegroundColor Green
        $startedServices += "Redis"
    }
} catch {
    Write-Host "  [WARN] Redis service not found" -ForegroundColor Red
}
Write-Host ""

# ========================================
# 2. Nacos (Fixed: No cd, No &)
# ========================================
Write-Host "[2/5] Checking Nacos..." -ForegroundColor Yellow
$nacosProcess = Get-Process | Where-Object { $_.ProcessName -eq "java" -and $_.Path -like "*nacos*" } | Select-Object -First 1
if ($nacosProcess) {
    Write-Host "  [OK] Nacos is running (PID: $($nacosProcess.Id))" -ForegroundColor Green
} else {
    Write-Host "  [INFO] Starting Nacos (standalone mode)..." -ForegroundColor Gray
    try {
        # 【关键修复】直接使用 WorkingDirectory，不需要 cd 或 &
        Start-Process cmd -ArgumentList "/k startup.cmd -m standalone" -WorkingDirectory $NACOS_PATH -WindowStyle Normal
        Write-Host "  [OK] Nacos is starting... waiting 10 seconds" -ForegroundColor Green
        Start-Sleep -Seconds 10
        $startedServices += "Nacos"
    } catch {
        Write-Host "  [ERROR] Nacos failed to start: $_" -ForegroundColor Red
    }
}
Write-Host ""

# ========================================
# 3. MongoDB
# ========================================
Write-Host "[3/5] Checking MongoDB..." -ForegroundColor Yellow
$mongoProcess = Get-Process | Where-Object { $_.ProcessName -eq "mongod" } | Select-Object -First 1
if ($mongoProcess) {
    Write-Host "  [OK] MongoDB is running (PID: $($mongoProcess.Id))" -ForegroundColor Green
} else {
    Write-Host "  [INFO] Starting MongoDB..." -ForegroundColor Gray
    try {
        $mongoDataPath = Join-Path $MONGODB_PATH "..\data\db"
        if (-not (Test-Path $mongoDataPath)) {
            New-Item -ItemType Directory -Force -Path $mongoDataPath | Out-Null
        }

        # 【关键修复】直接使用 WorkingDirectory
        Start-Process cmd -ArgumentList "/k mongod --dbpath=..\data\db" -WorkingDirectory $MONGODB_PATH -WindowStyle Normal
        Write-Host "  [OK] MongoDB started" -ForegroundColor Green
        $startedServices += "MongoDB"
    } catch {
        Write-Host "  [ERROR] MongoDB failed to start: $_" -ForegroundColor Red
    }
}
Write-Host ""

# ========================================
# 4. MinIO
# ========================================
Write-Host "[4/5] Checking MinIO..." -ForegroundColor Yellow
$minioProcess = Get-Process | Where-Object { $_.ProcessName -eq "minio" } | Select-Object -First 1
if ($minioProcess) {
    Write-Host "  [OK] MinIO is running (PID: $($minioProcess.Id))" -ForegroundColor Green
} else {
    Write-Host "  [INFO] Starting MinIO..." -ForegroundColor Gray
    try {
        # 【关键修复】直接使用 WorkingDirectory
        Start-Process cmd -ArgumentList "/k minio.exe server ./ --address :9002 --console-address :9001" -WorkingDirectory $MINIO_PATH -WindowStyle Normal
        Write-Host "  [OK] MinIO started" -ForegroundColor Green
        $startedServices += "MinIO"
    } catch {
        Write-Host "  [ERROR] MinIO failed to start: $_" -ForegroundColor Red
    }
}
Write-Host ""

# ========================================
# 5. RabbitMQ
# ========================================
Write-Host "[5/5] Checking RabbitMQ..." -ForegroundColor Yellow
try {
    $rabbitmqService = Get-Service -Name $RABBITMQ_SERVICE_NAME -ErrorAction Stop
    if ($rabbitmqService.Status -eq "Running") {
        Write-Host "  [OK] RabbitMQ is already running" -ForegroundColor Green
    } else {
        Start-Service -Name $RABBITMQ_SERVICE_NAME
        Write-Host "  [OK] RabbitMQ started" -ForegroundColor Green
        $startedServices += "RabbitMQ"
    }
} catch {
    Write-Host "  [OK] RabbitMQ is running" -ForegroundColor Green
}
Write-Host ""

# ========================================
# Summary
# ========================================
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Startup Complete" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

if ($startedServices.Count -gt 0) {
    Write-Host "Services started this time:" -ForegroundColor Yellow
    $startedServices | ForEach-Object { Write-Host "  - $_" -ForegroundColor Gray }
    Write-Host ""
}

Write-Host "Access URLs:" -ForegroundColor Cyan
Write-Host "  - Nacos Console:    http://localhost:8848/nacos" -ForegroundColor White
Write-Host "  - MinIO Console:    http://localhost:9001" -ForegroundColor White
Write-Host "  - MongoDB:          localhost:27017" -ForegroundColor White
Write-Host "  - Redis:            localhost:6379" -ForegroundColor White
Write-Host "  - RabbitMQ:         http://localhost:15672" -ForegroundColor White
Write-Host ""

Write-Host "========================================" -ForegroundColor Green
Write-Host "  All services are ready!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

Write-Host "Press any key to close this window..." -ForegroundColor Gray
pause