@echo off
chcp 936 >nul
title Study Room Launcher
cd /d "%~dp0"

set "PORT=8080"
set "JAR=backend\target\study-room-security-1.0.0.jar"
set "LOG=logs\backend.log"

echo.
echo  ============================================
echo   校园自习室信息安全访问控制系统 - 一键启动
echo  ============================================
echo.

if not exist "%JAR%" goto :nojar

rem ---- 检查 8080 是否已有服务在监听 ----
netstat -ano | findstr /R /C:":%PORT% .*LISTENING" >nul
if errorlevel 1 goto :start

curl.exe -s -m 2 -o nul "http://localhost:%PORT%/api/health"
if errorlevel 1 goto :occupied

echo  [跳过] 服务已经在运行，无需重复启动。
goto :ready

:start
if not exist "logs" mkdir "logs"
echo  [1/2] 正在后台启动服务（无窗口，端口 %PORT%）...
wscript //nologo "scripts\start-backend-hidden.vbs"

echo  [2/2] 等待服务就绪 ...
set /a WAIT=0
:wait
set /a WAIT+=1
curl.exe -s -m 2 -o nul "http://localhost:%PORT%/api/health"
if not errorlevel 1 goto :ready
if %WAIT% GEQ 30 goto :timeout
ping -n 2 127.0.0.1 >nul
goto :wait

:ready
echo.
echo  服务已启动，请用浏览器访问：
echo      http://localhost:%PORT%
echo.
echo  （后台运行，无窗口，脚本不自动打开浏览器）
echo  停止服务：双击 一键停止.bat
echo.
ping -n 9 127.0.0.1 >nul
exit /b 0

:occupied
echo.
echo  [错误] %PORT% 端口被其他程序占用，健康检查未通过。
echo  请先运行 一键停止.bat 清理，或查看 %LOG%
echo.
pause
exit /b 1

:timeout
echo.
echo  [错误] 30 秒内服务未就绪，启动可能失败。
echo  请查看日志：%LOG%
echo.
pause
exit /b 1

:nojar
echo  [错误] 找不到程序：%JAR%
echo  请确认本脚本位于项目根目录，且后端已执行过编译打包。
echo.
pause
exit /b 1
