@echo off
chcp 65001 >nul
echo ===============================================
echo      企业内部闲置物品交易市场 - 启动脚本
echo ===============================================
echo.

:: 检查Java版本
echo [1/5] 检查Java环境...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到Java环境，请安装JDK 1.8或更高版本
    pause
    exit /b 1
)
echo ✓ Java环境检查通过

:: 检查Maven
echo [2/5] 检查Maven环境...
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到Maven，请安装Maven并配置环境变量
    pause
    exit /b 1
)
echo ✓ Maven环境检查通过

:: 检查Node.js
echo [3/5] 检查Node.js环境...
node -v >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到Node.js，请安装Node.js
    pause
    exit /b 1
)
echo ✓ Node.js环境检查通过

:: 启动后端服务
echo [4/5] 启动后端服务...
start "后端服务" cmd /k "cd backend && mvn spring-boot:run"
echo 后端服务已启动，正在初始化...
timeout /t 15 /nobreak >nul

:: 启动前端服务
echo [5/5] 启动前端服务...
start "前端服务" cmd /k "npm run dev"
echo 前端服务已启动...

echo.
echo ===============================================
echo              服务启动完成！
echo ===============================================
echo.
echo 访问地址：
echo   - 前端首页: http://localhost:5173
echo   - 后端API:  http://localhost:8080
echo   - Swagger:  http://localhost:8080/swagger-ui.html
echo.
echo 按任意键退出...
pause >nul