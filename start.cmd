@echo off
setlocal EnableExtensions
cd /d "%~dp0"
title MediaShelf Launcher

powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\start-mediashelf.ps1"
set "APP_EXIT_CODE=%ERRORLEVEL%"

if not "%APP_EXIT_CODE%"=="0" (
    echo.
    echo MediaShelf did not start successfully. Review the message above.
)

if /I not "%MEDIASHELF_NO_PAUSE%"=="1" pause
exit /b %APP_EXIT_CODE%
