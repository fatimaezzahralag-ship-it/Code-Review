@echo off
REM ====================================
REM AI Code Review - Quick Start Script
REM ====================================

echo.
echo ======================================
echo   AI Code Review - Quick Start Helper
echo ======================================
echo.

echo Checking Maven installation...
mvn -v >nul 2>&1
if errorlevel 1 (
    echo.
    echo [WARNING] Maven not found in PATH
    echo.
    echo Option 1: Install Maven
    echo - Download: https://maven.apache.org/download.cgi
    echo - Extract to: C:\Maven
    echo - Add to PATH: C:\Maven\bin
    echo.
    echo Option 2: Use Maven Wrapper (no installation needed)
    echo - Run: mvnw.cmd spring-boot:run
    echo.
) else (
    echo [OK] Maven is installed
)

echo.
echo Checking Java installation...
java -version >nul 2>&1
if errorlevel 1 (
    echo [WARNING] Java not found in PATH
    echo - Please install Java 17 or later
    echo - Download: https://www.oracle.com/java/technologies/downloads/
) else (
    echo [OK] Java is installed
)

echo.
echo Checking Python installation...
python --version >nul 2>&1
if errorlevel 1 (
    echo [WARNING] Python not found
) else (
    echo [OK] Python is installed
)

echo.
echo Checking Node.js installation...
node --version >nul 2>&1
if errorlevel 1 (
    echo [WARNING] Node.js not found
    echo - Download: https://nodejs.org/
) else (
    echo [OK] Node.js is installed
)

echo.
echo ======================================
echo   Quick Start Commands
echo ======================================
echo.
echo [BACKEND] cd C:\Users\Administrator\ai-code-review\backend
echo           mvn spring-boot:run
echo.
echo [PYTHON]  cd C:\Users\Administrator\ai-code-review\python-service
echo           .\venv\Scripts\Activate
echo           python -m uvicorn app.main:app --host 0.0.0.0 --port 8001
echo.
echo [FRONTEND] cd C:\Users\Administrator\ai-code-review\frontend
echo            npm install
echo            ng serve
echo.
echo [BROWSER] http://localhost:4200
echo.
pause
