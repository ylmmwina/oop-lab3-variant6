@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0prepare-windows.ps1"
if errorlevel 1 (
  echo.
  echo Setup failed. Please check your Internet connection.
  pause
  exit /b 1
)
echo.
echo Ready. Now open this folder in Android Studio.
pause
