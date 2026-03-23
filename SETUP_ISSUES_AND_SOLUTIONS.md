# AI Code Review - Issue Resolution & Setup Guide

## ✅ Issues Fixed

### **1. FastAPI Import Error** ✓ FIXED
**Problem**: `ImportError: cannot import name 'HTTPAuthCredential' from 'fastapi.security'`

**Root Cause**: FastAPI updated its API. `HTTPAuthCredential` doesn't exist in newer versions.

**Solution Applied**:
- Changed import from `HTTPAuthCredential` to `HTTPAuthorizationCredentials`
- Updated function signature in `app/main.py`
- File: `python-service/app/main.py` (lines 2 and 56)

---

### **2. Maven Not Found** ✅ SOLUTIONS PROVIDED

**Problem**: `mvn : The term 'mvn' is not recognized`

**Options**:

**Option A: Install Maven (Recommended)**
1. Download: https://maven.apache.org/download.cgi
2. Extract to: `C:\Maven`
3. Add to System PATH: `C:\Maven\bin`
4. Verify: Open new terminal and run `mvn -version`
5. Run: `mvn spring-boot:run`

**Option B: Use Maven Wrapper (No installation)**
1. Backend directory already contains `mvnw.cmd`
2. Run: `.\mvnw.cmd spring-boot:run`
3. Or use the batch script: `start-backend.bat`

---

### **3. Python Virtual Environment Not Created** ✅ SOLUTIONS PROVIDED

**Problem**: `venv` directory doesn't exist

**Automatic Setup**:
```powershell
cd C:\Users\Administrator\ai-code-review
.\setup.ps1
```

**Manual Setup**:
```powershell
cd C:\Users\Administrator\ai-code-review\python-service
python -m venv venv
.\venv\Scripts\Activate.ps1
pip install -r requirements.txt
```

---

### **4. Angular package.json Missing** ✅ SOLUTIONS PROVIDED

**Problem**: `Could not read package.json: Error: ENOENT`

**Automatic Setup**:
```powershell
cd C:\Users\Administrator\ai-code-review
.\setup.ps1
```

**Manual Setup**:
```powershell
cd C:\Users\Administrator\ai-code-review\frontend
npm install --legacy-peer-deps
```

---

### **5. Angular CLI Not Installed** ✅ SOLUTIONS PROVIDED

**Problem**: `ng : The term 'ng' is not recognized`

**Solutions**:

**Global Installation**:
```powershell
npm install -g @angular/cli
ng serve
```

**Local Installation (Preferred)**:
```powershell
cd C:\Users\Administrator\ai-code-review\frontend
npm install --legacy-peer-deps
npx ng serve
```

---

## 🚀 **Quick Start Options**

### **Option 1: Automatic Setup** (Recommended)
Run once to set everything up:
```powershell
cd C:\Users\Administrator\ai-code-review
.\setup.ps1
```

### **Option 2: Individual Batch Scripts** (Easiest for running)
For each service, run in separate terminal windows:

**Terminal 1 - Backend**:
```bash
start-backend.bat
```

**Terminal 2 - Python Service**:
```bash
start-python.bat
```

**Terminal 3 - Frontend**:
```bash
start-frontend.bat
```

### **Option 3: All Services at Once**
Run single command to launch all 3 services:
```bash
start-all.bat
```
(Launches each service in its own window)

### **Option 4: PowerShell Scripts** (Most flexible)
```powershell
# Backend only
.\start-services.ps1 -Service backend

# Python only
.\start-services.ps1 -Service python

# Frontend only
.\start-services.ps1 -Service frontend

# Or run each in separate PowerShell window for parallel execution
```

---

## 📋 **Requirements Checklist**

Before starting, verify you have:

- [ ] **Java 17+** - Test: `java -version`
- [ ] **Maven** (or mvnw.cmd) - Test: `mvn -version` 
- [ ] **Python 3.9+** - Test: `python --version`
- [ ] **Node.js 16+** - Test: `node --version`
- [ ] **npm** - Test: `npm --version`
- [ ] **PostgreSQL running** - Test: `pg_isready -h localhost -p 5432`

Missing any? Download from official sites:
- Java: https://www.oracle.com/java/technologies/downloads/
- Maven: https://maven.apache.org/download.cgi
- Python: https://www.python.org/downloads/
- Node.js: https://nodejs.org/
- PostgreSQL: https://www.postgresql.org/download/

---

## 🎯 **Running for the First Time**

### **Step 1: Initial Setup** (One-time)
```powershell
cd C:\Users\Administrator\ai-code-review
.\setup.ps1
```
Wait for all installations to complete.

### **Step 2: Start Services** (Every time)

**Option A - Using Batch Scripts** (Easiest):
Open 3 terminals and run:
```
Terminal 1: start-backend.bat
Terminal 2: start-python.bat
Terminal 3: start-frontend.bat
```

**Option B - Using PowerShell**:
Open 3 PowerShell windows and run:
```
Window 1: .\start-services.ps1 -Service backend
Window 2: .\start-services.ps1 -Service python
Window 3: .\start-services.ps1 -Service frontend
```

### **Step 3: Access in Browser**
```
http://localhost:4200
```

---

## 🧪 **After Startup - What to See**

### **Backend (Port 8080)**
Should show:
```
Started CodeReviewApplication in 4.531 seconds
```
Test: `curl http://localhost:8080/api/health`

### **Python Service (Port 8001)**
Should show:
```
Application startup complete [uvicorn] Uvicorn running on http://0.0.0.0:8001
```
Test: `curl http://localhost:8001/health`

### **Frontend (Port 4200)**
Should show:
```
✔ Compiled successfully
```
Browser automatically opens at `http://localhost:4200`

---

## 🆘 **Troubleshooting**

### **"mvn is not recognized"**
→ Install Maven or run `.\mvnw.cmd spring-boot:run` instead

### **"Python module not found"**
→ Verify venv is activated: `.\venv\Scripts\Activate.ps1`
→ Reinstall requirements: `pip install -r requirements.txt`

### **"Port 8080 is already in use"**
→ Find process: `netstat -ano | findstr :8080`
→ Kill process: `taskkill /PID <PID> /F`

### **"ng is not recognized"**
→ Install locally: `npm install --legacy-peer-deps`
→ Run with: `npx ng serve` instead of `ng serve`

### **"npm install takes forever"**
→ Use: `npm install --legacy-peer-deps --no-optional`
→ Or skip peer deps: `npm install --legacy-peer-deps --omit=peer`

---

## 📁 **Files Created for Setup**

```
ai-code-review/
├── setup.ps1                    # Complete automated setup
├── start-all.bat                # Launch all services at once
├── start-backend.bat            # Launch backend only
├── start-python.bat             # Launch Python service only
├── start-frontend.bat           # Launch frontend only
├── start-services.ps1           # PowerShell launcher (flexible)
├── quick-start.bat              # Check prerequisites
└── README.md                    # Comprehensive guide
```

---

## 📖 **Full Documentation**

See [README.md](README.md) for:
- Complete project structure
- Environment configuration
- Available API endpoints
- Advanced troubleshooting
- OAuth2 setup (Google, GitHub)

---

**Your project is now ready to run!** 🎉

Choose a startup method above and you'll be up and running in minutes.
