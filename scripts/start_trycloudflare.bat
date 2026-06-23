@echo off
setlocal EnableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0.."

set "APP_PORT=9081"
if exist ".env" (
  for /f "usebackq eol=# tokens=1,* delims==" %%a in (".env") do (
    if /i "%%a"=="APP_PORT" set "APP_PORT=%%b"
  )
)

echo [1/3] Docker Compose 재시작 ...
docker compose up -d --build --force-recreate
if errorlevel 1 exit /b 1

echo [2/3] 앱 기동 대기 (포트 %APP_PORT%) ...
timeout /t 25 /nobreak >nul

echo [3/3] Cloudflare Quick Tunnel (%APP_PORT%) ...
echo.
echo   사용자: https://xxxx.trycloudflare.com/
echo   관리자: https://xxxx.trycloudflare.com/admin/
echo   (아래에 실제 URL이 출력됩니다)
echo.
cloudflared tunnel --url http://localhost:%APP_PORT% --no-autoupdate
