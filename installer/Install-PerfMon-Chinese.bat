@echo off
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0Install-PerfMon.ps1" %* -Language Chinese
echo.
pause
