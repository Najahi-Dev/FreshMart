@echo off
REM ==========================================================
REM  FreshMart Grocery Delivery System - start script
REM
REM  run.bat              build if needed, then start (arrow-key menus)
REM  run.bat --simple     start with number menus
REM  run.bat --build      rebuild first (use after changing the code)
REM
REM  Double-click this file or run it from cmd / PowerShell.
REM  It opens a real console window, so the arrow keys work.
REM ==========================================================
setlocal
cd /d "%~dp0"
title FreshMart Grocery Delivery

set "JAR=target\freshmart-delivery-1.0.0.jar"
set "REBUILD=0"
set "APP_ARGS="

:parse_args
if "%~1"=="" goto args_done
if /i "%~1"=="--build" (
    set "REBUILD=1"
) else (
    set "APP_ARGS=%APP_ARGS% %~1"
)
shift
goto parse_args
:args_done

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java was not found. Install JDK 17 or newer and add it to PATH.
    pause
    exit /b 1
)

if not exist "%JAR%" set "REBUILD=1"
if "%REBUILD%"=="1" (
    echo Building FreshMart, please wait...
    call "%~dp0mvnw.cmd" -q package -DskipTests
    if errorlevel 1 (
        echo [ERROR] Build failed. Run "mvnw.cmd package" to see the details.
        pause
        exit /b 1
    )
)

java -jar "%JAR%"%APP_ARGS%

echo.
pause
endlocal
