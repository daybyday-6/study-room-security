@echo off
chcp 936 >nul
title Stop Study Room Service
set "PORT=8080"
set /a TRY=0

:loop
set "PID="
for /f "tokens=5" %%a in ('netstat -ano ^| findstr /R /C:":%PORT% .*LISTENING"') do if not defined PID set "PID=%%a"
if not defined PID goto :stopped

set /a TRY+=1
if %TRY% GTR 5 goto :failed
echo 正在停止服务，PID=%PID% ...
taskkill /F /PID %PID% >nul 2>&1
ping -n 2 127.0.0.1 >nul
goto :loop

:stopped
echo.
echo  服务已停止，%PORT% 端口已释放。
echo.
ping -n 4 127.0.0.1 >nul
exit /b 0

:failed
echo.
echo  [错误] 多次尝试后仍无法停止 %PORT% 端口的进程，请手动结束。
echo.
pause
exit /b 1
