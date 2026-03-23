param(
    [ValidateSet("backend", "python", "frontend", "all")]
    [string]$Service = "all"
)

$projectPath = "C:\Users\Administrator\ai-code-review"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  AI Code Review - Service Launcher" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

function Start-Backend {
    Write-Host "[Backend] Launching Spring Boot on port 8080..." -ForegroundColor Yellow
    Set-Location "$projectPath\backend"
    
    $javaCheck = java -version 2>&1
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERROR: Java not found! Install Java 17+" -ForegroundColor Red
        return
    }
    
    $mvnCheck = mvn -v 2>&1
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Maven not found. Using Maven Wrapper..." -ForegroundColor Yellow
        if (Test-Path "mvnw.cmd") {
            & ".\mvnw.cmd" spring-boot:run
        } else {
            Write-Host "ERROR: Maven not found and mvnw.cmd not available" -ForegroundColor Red
        }
    } else {
        mvn spring-boot:run
    }
}

function Start-Python {
    Write-Host "[Python] Launching FastAPI on port 8001..." -ForegroundColor Yellow
    Set-Location "$projectPath\python-service"
    
    $pythonCheck = python --version 2>&1
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERROR: Python not found! Install Python 3.9+" -ForegroundColor Red
        return
    }
    
    if (-not (Test-Path "venv")) {
        Write-Host "Creating virtual environment..." -ForegroundColor Cyan
        python -m venv venv
    }
    
    Write-Host "Activating virtual environment..." -ForegroundColor Cyan
    & ".\venv\Scripts\Activate.ps1"
    
    Write-Host "Installing/updating dependencies..." -ForegroundColor Cyan
    pip install -q -r requirements.txt
    
    Write-Host "Starting FastAPI service..." -ForegroundColor Green
    python -m uvicorn app.main:app --host 0.0.0.0 --port 8001 --reload
}

function Start-Frontend {
    Write-Host "[Frontend] Launching Angular on port 4200..." -ForegroundColor Yellow
    Set-Location "$projectPath\frontend"
    
    $nodeCheck = node --version 2>&1
    if ($LASTEXITCODE -ne 0) {
        Write-Host "ERROR: Node.js not found! Download from https://nodejs.org/" -ForegroundColor Red
        return
    }
    
    if (-not (Test-Path "node_modules")) {
        Write-Host "Installing npm dependencies (this may take a few minutes)..." -ForegroundColor Cyan
        npm install --legacy-peer-deps
    }
    
    Write-Host "Starting Angular dev server..." -ForegroundColor Green
    npx ng serve --open
}

switch ($Service) {
    "backend" {
        Start-Backend
    }
    "python" {
        Start-Python
    }
    "frontend" {
        Start-Frontend
    }
    "all" {
        Write-Host "Usage: .\start-services.ps1 -Service [backend|python|frontend|all]`n" -ForegroundColor Cyan
        Write-Host "Examples:" -ForegroundColor Yellow
        Write-Host "  .\start-services.ps1 -Service backend   # Start only backend" -ForegroundColor Gray
        Write-Host "  .\start-services.ps1 -Service python    # Start only Python service" -ForegroundColor Gray
        Write-Host "  .\start-services.ps1 -Service frontend  # Start only frontend" -ForegroundColor Gray
        Write-Host "  .\start-services.ps1                    # Show this help`n" -ForegroundColor Gray
        
        Write-Host "To run all services in parallel, open 3 separate PowerShell windows and run:" -ForegroundColor Yellow
        Write-Host "  Window 1: .\start-services.ps1 -Service backend" -ForegroundColor Cyan
        Write-Host "  Window 2: .\start-services.ps1 -Service python" -ForegroundColor Cyan
        Write-Host "  Window 3: .\start-services.ps1 -Service frontend" -ForegroundColor Cyan
        Write-Host "`nThen open: http://localhost:4200`n" -ForegroundColor Green
    }
}
