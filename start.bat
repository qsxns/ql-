@echo off
title CampusEats Starter
cd /d "%~dp0"

set MVN=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.9\bin\mvn.cmd

echo ============================================
echo   CampusEats Startup Script
echo ============================================
echo.

echo [1/3] Building...
call "%MVN%" package -DskipTests -q
if errorlevel 1 (
    echo BUILD FAILED
    pause
    exit /b 1
)
echo Build OK.

echo.
echo [2/3] Starting backend services (background)...

start /min "" javaw -jar "%CD%\eureka-service\target\eureka-service-1.0.0.jar"
echo Eureka starting... wait 10s
timeout /t 10 /nobreak >nul

start /min "" javaw -jar "%CD%\user-service\target\user-service-1.0.0.jar"
start /min "" javaw -jar "%CD%\merchant-service\target\merchant-service-1.0.0.jar"
start /min "" javaw -jar "%CD%\order-service\target\order-service-1.0.0.jar"
start /min "" javaw -jar "%CD%\rider-service\target\rider-service-1.0.0.jar"
start /min "" javaw -jar "%CD%\message-service\target\message-service-1.0.0.jar"
start /min "" javaw -jar "%CD%\gateway\target\gateway-1.0.0.jar"

echo Backend started (7 services, minimized).

echo.
echo [3/3] Starting frontend...
cd /d "%CD%\frontend"
start /min "" cmd /c "cd /d \"%CD%\" && npm run dev"
cd /d "%~dp0"

echo.
echo ============================================
echo   DONE! All services running.
echo   Frontend : http://localhost:3000
echo   Eureka   : http://localhost:8761
echo ============================================
echo.
echo Press any key to close this launcher.
echo Services will keep running.
pause >nul
