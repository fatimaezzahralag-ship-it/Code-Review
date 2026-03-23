@REM ====================================
@REM AI Code Review - Python Service Starter
@REM ====================================
@echo off
cd /d "C:\Users\Administrator\ai-code-review\python-service"

echo.
echo Checking Python installation...
python --version
if errorlevel 1 (
    echo ERROR: Python not found! Install Python 3.9+
    pause
    exit /b 1
)

echo.
echo Checking virtual environment...
if not exist "venv" (
    echo Creating virtual environment...
    python -m venv venv
)

echo.
echo Activating virtual environment...
call venv\Scripts\activate.bat

echo.
echo Checking dependencies...
pip install -q -r requirements.txt

echo.
echo Starting FastAPI service on port 8001...
python -m uvicorn app.main:app --host 0.0.0.0 --port 8001 --reload
