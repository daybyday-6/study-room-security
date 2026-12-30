@echo off
chcp 936 >nul
cd /d "%~dp0"
title 推送代码到 Gitee

echo ==================================================
echo   推送代码到 Gitee：Ymrrrrrr/study-room-security
echo ==================================================
echo.

echo [1/3] 清理旧的 Gitee 登录凭据...
(echo protocol=https& echo host=gitee.com& echo.) | git credential-manager erase >nul 2>&1

echo [2/3] 开始推送 main 分支（第一次推送需要传约 4MB，请稍等）...
echo.
echo 提示：如果弹出登录窗口：
echo   用户名：Ymrrrrrr（或你登录 Gitee 的邮箱/手机号）
echo   密  码：Gitee「私人令牌」（不是登录密码！）
echo   令牌生成地址：https://gitee.com/profile/personal_access_tokens/new
echo   权限勾选 projects 即可，生成后复制那串字符粘贴到密码框。
echo.
git push -u origin main
if errorlevel 1 goto fail

echo.
echo [3/3] 成功！代码已推送到 Gitee。
echo 仓库地址：https://gitee.com/Ymrrrrrr/study-room-security
goto end

:fail
echo.
echo 推送失败，常见原因：
echo   1^) 密码填成了登录密码 —— 请改用「私人令牌」
echo   2^) 用户名或令牌错误 —— 重新生成令牌后再试
echo   3^) 网络超时 —— 检查网络/代理后再试
echo.
echo 直接再双击一次本脚本即可重试。

:end
echo.
pause
