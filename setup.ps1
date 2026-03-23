$ErrorActionPreference = "Stop"

$root = "C:\Users\Administrator\ai-code-review"
$pythonPath = Join-Path $root "python-service"
$frontendPath = Join-Path $root "frontend"
$backendPath = Join-Path $root "backend"

Write-Host "================================" -ForegroundColor Cyan
Write-Host "AI Code Review - Setup Script" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[1/4] Python service setup" -ForegroundColor Yellow
Set-Location $pythonPath
if (-not (Test-Path ".\venv\Scripts\python.exe")) {
    Write-Host "Creating virtual environment..."
    python -m venv venv
}
Write-Host "Installing Python dependencies..."
& ".\venv\Scripts\python.exe" -m pip install --upgrade pip
& ".\venv\Scripts\python.exe" -m pip install -r requirements.txt
Write-Host "Python setup complete." -ForegroundColor Green
Write-Host ""

Write-Host "[2/4] Frontend setup" -ForegroundColor Yellow
Set-Location $frontendPath
if (-not (Test-Path ".\package.json")) {
    throw "frontend/package.json is missing. Create Angular project first (ng new or scaffold)."
}
npm install --legacy-peer-deps
Write-Host "Frontend setup complete." -ForegroundColor Green
Write-Host ""

Write-Host "[3/4] Backend tooling check" -ForegroundColor Yellow
Set-Location $backendPath
$mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue
if ($null -ne $mvnCmd) {
    mvn -v
    Write-Host "Maven found in PATH." -ForegroundColor Green
} elseif (Test-Path ".\mvnw.cmd") {
    Write-Host "Maven not in PATH; Maven wrapper found (mvnw.cmd)." -ForegroundColor Yellow
} else {
    Write-Host "Maven not found and mvnw.cmd missing." -ForegroundColor Red
}
Write-Host ""

Write-Host "[4/4] Quick run commands" -ForegroundColor Yellow
Write-Host "From project root, in PowerShell:" -ForegroundColor Cyan
Write-Host ".\start-backend.bat" -ForegroundColor Gray
Write-Host ".\start-python.bat" -ForegroundColor Gray
Write-Host ".\start-frontend.bat" -ForegroundColor Gray
Write-Host ""
Write-Host "Open: http://localhost:4200" -ForegroundColor Green
