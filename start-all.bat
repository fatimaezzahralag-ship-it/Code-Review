@REM ====================================
@REM AI Code Review - ALL SERVICES STARTER
@REM ====================================
@echo off
echo.
echo ======================================
echo   AI Code Review - Full Stack Startup
echo ======================================
echo.

set projectPath=C:\Users\Administrator\ai-code-review

echo Starting all services in separate windows...
echo.

REM Check if running from correct location
cd /d "%projectPath%"
if errorlevel 1 (
    echo ERROR: Cannot access %projectPath%
    pause
    exit /b 1
)

echo [1/3] Starting Backend (Port 8080)...
start "Backend - Spring Boot" cmd /k "cd /d "%projectPath%\backend" && call mvn spring-boot:run"

echo [2/3] Starting Python Service (Port 8001)...
start "Python Service - FastAPI" cmd /k "cd /d "%projectPath%\python-service" && call venv\Scripts\activate.bat && python -m uvicorn app.main:app --host 0.0.0.0 --port 8001"

echo [3/3] Starting Frontend (Port 4200)...
start "Frontend - Angular" cmd /k "cd /d "%projectPath%\frontend" && npx ng serve --open"

echo.
echo ======================================
echo   Services Starting...
echo ======================================
echo.
echo Backend:     http://localhost:8080/api/health
echo Python:      http://localhost:8001/health
echo Frontend:    http://localhost:4200
echo.
echo All services have been started in separate windows.
echo Close any window to stop that service.
echo.
pause
