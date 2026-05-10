@echo off
chcp 65001 >nul
echo ===============================================
echo      企业内部闲置物品交易市场 - 停止脚本
echo ===============================================
echo.

:: 停止Java进程（后端服务）
echo [1/3] 停止后端服务...
taskkill /f /im java.exe >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ 后端服务已停止
) else (
    echo - 未找到Java进程
)

:: 停止Node.js进程（前端服务）
echo [2/3] 停止前端服务...
taskkill /f /im node.exe >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ 前端服务已停止
) else (
    echo - 未找到Node.js进程
)

:: 停止Redis（如果运行中）
echo [3/3] 停止Redis服务...
taskkill /f /im redis-server.exe >nul 2>&1
if %errorlevel% equ 0 (
    echo ✓ Redis服务已停止
) else (
    echo - 未找到Redis进程
)

echo.
echo ===============================================
echo              服务已全部停止！
echo ===============================================
echo.
echo 按任意键退出...
pause >nul