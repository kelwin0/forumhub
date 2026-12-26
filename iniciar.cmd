@echo off
setlocal
cd /d "%~dp0"
docker compose version >nul 2>&1
if errorlevel 1 (
  echo Instale e abra o Docker Desktop com Docker Compose.
  exit /b 1
)
if not exist ".env" (
  powershell.exe -NoProfile -Command "$ErrorActionPreference='Stop'; $rng=[System.Security.Cryptography.RandomNumberGenerator]::Create(); function New-LocalSecret { $bytes=New-Object byte[] 32; $rng.GetBytes($bytes); [BitConverter]::ToString($bytes).Replace('-','') }; $lines=@(('DB_PASSWORD=' + (New-LocalSecret)), ('MYSQL_ROOT_PASSWORD=' + (New-LocalSecret)), ('JWT_SECRET=' + (New-LocalSecret))); [IO.File]::WriteAllLines((Join-Path (Get-Location) '.env'), [string[]]$lines, [Text.Encoding]::ASCII); $rng.Dispose()"
  if errorlevel 1 exit /b 1
)
echo Quando aparecer "Started ForumhubApplication", abra http://localhost:8080/swagger-ui/index.html
docker compose up --build
