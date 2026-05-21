@echo off
chcp 65001 >nul
title Infrastructure Starter - 基础设施启动器

REM 检查管理员权限
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo ========================================
    echo   请求管理员权限...
    echo ========================================
    powershell -Command "Start-Process PowerShell -ArgumentList '-ExecutionPolicy Bypass -File \"%~dp0start-infrastructure.ps1\"' -Verb RunAs"
    exit /b
)

REM 以管理员身份运行 PowerShell 脚本
powershell -ExecutionPolicy Bypass -File "%~dp0start-infrastructure.ps1"
