@echo off
chcp 65001 >nul
title 自习室座位预约系统 - 演示模式打包

echo ============================================
echo  自习室座位预约系统 - 演示模式打包
echo ============================================
echo.

:: 步骤1：导出演示数据
echo [1/4] 导出演示数据到 H2 数据库...
cd /d "%~dp0.."
if not exist "src\main\resources" mkdir src\main\resources

mysql -u root -p050618 -e "USE seat_selection; SELECT COUNT(*) FROM seat;" >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo   - 正在导出座位数据...
    powershell -ExecutionPolicy Bypass -File "%~dp0export-demo-data.ps1" >nul 2>&1
    echo   - 数据导出完成！
) else (
    echo   [!] MySQL 未连接，使用默认演示数据
)

:: 步骤2：构建前端
echo [2/4] 构建前端页面...
cd /d "%~dp0..\..\frontend"
if not exist "node_modules" (
    echo   - 安装前端依赖...
    call npm install --legacy-peer-deps >nul 2>&1
)
call npm run build >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo   - 前端构建成功！
) else (
    echo   [!] 前端构建失败，请检查代码
    pause
    exit /b 1
)

:: 步骤3：复制前端到后端
echo [3/4] 整合前端文件到后端...
cd /d "%~dp0.."
if not exist "src\main\resources\static" mkdir src\main\resources\static
xcopy /E /Y "%~dp0..\..\frontend\dist\*" "src\main\resources\static\" >nul 2>&1
echo   - 文件整合完成！

:: 步骤4：打包 Spring Boot
echo [4/4] 打包 Spring Boot...
call mvn package -DskipTests -q >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo.
    echo ============================================
    echo  🎉 打包成功！
    echo ============================================
    echo.
    echo  输出文件：target\seat-selection-1.0.0.jar
    echo.
    echo  启动命令：
    echo  java -jar target\seat-selection-1.0.0.jar --spring.profiles.active=demo
    echo.
    echo  访问地址：http://localhost:8080
    echo.
    echo  测试账号：
    echo  管理员 - admin / admin123
    echo  学生   - 2024001 / student123
    echo.
) else (
    echo   [!] 打包失败，请检查代码
    pause
    exit /b 1
)

pause
