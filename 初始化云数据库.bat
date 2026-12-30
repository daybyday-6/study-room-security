@echo off
chcp 936 >nul
setlocal EnableExtensions
cd /d "%~dp0"
title 初始化云数据库（TiDB Cloud）

set "MYSQL=%ProgramFiles%\MySQL\MySQL Server 8.1\bin\mysql.exe"
if not exist "%MYSQL%" (
    echo [错误] 未找到本机 mysql 客户端：%MYSQL%
    echo 请确认 MySQL 8.1 装在默认目录，或改用 TiDB 网页 SQL Editor 手动导入 docs\init.sql
    pause
    exit /b 1
)

echo ============================================================
echo   把 docs\init.sql 导入 TiDB Cloud 免费库（建库 + 建表 + 初始数据）
echo   只应在第一次部署时执行一次；重复执行会清空业务表！
echo ============================================================
echo.
echo 请打开 TiDB Cloud 控制台 → 你创建的集群 → Connect → General，
echo 找到 Host / Port / User 三项，下面依次填入。
echo.

set "DBHOST="
set /p "DBHOST=1) Host（例如 gateway01.ap-southeast-1.prod.aws.tidbcloud.com）: "
if "%DBHOST%"=="" (echo 未填写 Host，退出 & pause & exit /b 1)

set "DBPORT="
set /p "DBPORT=2) Port（直接回车 = 4000）: "
if "%DBPORT%"=="" set "DBPORT=4000"

set "DBUSER="
set /p "DBUSER=3) User（形如 xxxxxxxx.root）: "
if "%DBUSER%"=="" (echo 未填写 User，退出 & pause & exit /b 1)

set "DBPWD="
set /p "DBPWD=4) Password（TiDB 集群的 root 密码，输入会显示）: "
if "%DBPWD%"=="" (echo 未填写密码，退出 & pause & exit /b 1)

echo.
echo 正在连接 %DBHOST%:%DBPORT% 并导入 docs\init.sql ...
set "MYSQL_PWD=%DBPWD%"
"%MYSQL%" -h "%DBHOST%" -P %DBPORT% -u "%DBUSER%" --ssl-mode=REQUIRED --default-character-set=utf8mb4 --connect-timeout=20 < "docs\init.sql"
set "RC=%ERRORLEVEL%"
set "MYSQL_PWD="

echo.
if not "%RC%"=="0" goto fail

echo ============================================================
echo   导入成功！看到上面的 users = 5、seats = 13 就对了。
echo   这些账号初始密码都是 123456（首次启动时由后端重置为 BCrypt）：
echo     admin / teacher / student / student2 / demo
echo ============================================================
goto end

:fail
echo ============================================================
echo   导入失败（退出码 %RC%）。常见原因：
echo     1) Host/User/密码 填错，或密码里带特殊字符
echo     2) TiDB 集群还没创建完成 / 已休眠，回控制台确认状态为 Active
echo     3) 没选对集群的区域，Host 与集群区域不一致
echo   可重新双击本脚本再试一次。
echo ============================================================

:end
echo.
pause
