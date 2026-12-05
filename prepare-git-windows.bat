@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0prepare-git-windows.ps1"
if errorlevel 1 echo Git setup failed. See the message above.
pause
