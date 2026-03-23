@REM ====================================
@REM AI Code Review - Frontend Starter
@REM ====================================
@echo off
cd /d "C:\Users\Administrator\ai-code-review\frontend"

echo.
echo Checking Node.js installation...
node --version
if errorlevel 1 (
    echo ERROR: Node.js not found! Download from https://nodejs.org/
    pause
    exit /b 1
)

echo.
echo Checking npm installation...
npm --version
if errorlevel 1 (
    echo ERROR: npm not found!
    pause
    exit /b 1
)

echo.
if exist "node_modules" (
    echo Dependencies already installed
) else (
    echo Installing npm dependencies (this may take a few minutes)...
    call npm install --legacy-peer-deps
)

echo.
echo Checking Angular CLI...
npx ng version >nul 2>&1
if errorlevel 1 (
    echo Installing Angular CLI...
    npm install --legacy-peer-deps -g @angular/cli
)

echo.
echo Starting Angular dev server on port 4200...
npx ng serve --open
