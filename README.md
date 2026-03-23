# AI Code Review Platform - Setup Guide

## 🚀 Quick Prerequisites

### **Required Software**

1. **Java 17+** (for Spring Boot backend)
   - Download: https://www.oracle.com/java/technologies/downloads/
   - Test: `java -version`

2. **Maven** (for building backend)
   - Download: https://maven.apache.org/download.cgi
   - Extract to `C:\Maven`
   - Add `C:\Maven\bin` to PATH
   - Test: `mvn -version`

3. **Python 3.9+** (for AI service)
   - Download: https://www.python.org/downloads/
   - Test: `python --version`

4. **Node.js 16+** (for Angular frontend)
   - Download: https://nodejs.org/
   - Test: `node -v`

5. **PostgreSQL 13+** (database)
   - Should be running on `localhost:5432`
   - Test: `pg_isready -h localhost -p 5432`

---

## ✅ **Automated Setup (Run this first)**

```powershell
# Run the setup script from PowerShell:
cd C:\Users\Administrator\ai-code-review
.\setup.ps1
```

This will automatically:
- ✓ Create Python virtual environment
- ✓ Install Python dependencies
- ✓ Create Angular package.json
- ✓ Install Node dependencies
- ✓ Check Maven and Java

---

## 🔧 **Manual Setup (If needed)**

### **Step 1: Python Service Setup**

```powershell
cd C:\Users\Administrator\ai-code-review\python-service

# Create virtual environment
python -m venv venv

# Activate it
.\venv\Scripts\Activate.ps1

# Install dependencies
pip install -r requirements.txt

# Test installation
python -c "import fastapi; print(fastapi.__version__)"
```

### **Step 2: Java Backend Setup**

```powershell
cd C:\Users\Administrator\ai-code-review\backend

# Test Maven
mvn -v

# If Maven is not found, download and install it:
# https://maven.apache.org/download.cgi

# Test Java
java -version

# Download dependencies (runs once)
mvn clean install
```

### **Step 3: Angular Frontend Setup**

```powershell
cd C:\Users\Administrator\ai-code-review\frontend

# Install dependencies (takes 2-3 minutes)
npm install --legacy-peer-deps

# Verify Angular CLI
npx ng version
```

---

## 🎯 **Running the Full Application**

Open **4 separate PowerShell terminals** and run:

### **Terminal 1 - Backend API (Port 8080)**

```powershell
cd C:\Users\Administrator\ai-code-review\backend
mvn spring-boot:run
```

Wait for: `Started CodeReviewApplication in X.XXX seconds`

Test: `curl http://localhost:8080/api/health`

### **Terminal 2 - Python Service (Port 8001)**

```powershell
cd C:\Users\Administrator\ai-code-review\python-service
.\venv\Scripts\Activate.ps1
python -m uvicorn app.main:app --host 0.0.0.0 --port 8001
```

Wait for: `Application startup complete`

Test: `curl http://localhost:8001/health`

### **Terminal 3 - Frontend Dev Server (Port 4200)**

```powershell
cd C:\Users\Administrator\ai-code-review\frontend
ng serve
```

Wait for: `✔ Compiled successfully`

### **Terminal 4 - Open Browser**

```powershell
# Just open this URL in your browser:
http://localhost:4200
```

---

## 🧪 **Testing the System**

1. **Open browser**: http://localhost:4200
2. **Register new account**:
   - Email: `test@example.com`
   - Username: `testuser`
   - Password: `Password123`
   - Name: `Test User`

3. **Login** with credentials above

4. **Submit code for review**:
   ```python
   def hello_world():
       password = "secret123"  # Security issue!
       print("Hello, World!")
       x = 1
       y = 2
       z = 3
       a = 4
       b = 5
   ```

5. **View results** with AI analysis and score

---

## 🔍 **Troubleshooting**

### **Maven not found**
```powershell
# Option 1: Install Maven properly
# Download from https://maven.apache.org/download.cgi
# Extract to C:\Maven
# Add C:\Maven\bin to System PATH

# Option 2: Use embedded Maven wrapper
cd C:\Users\Administrator\ai-code-review\backend
.\mvnw.cmd spring-boot:run
```

### **Python ImportError: cannot import name 'HTTPAuthCredential'**
✓ Already fixed! The main.py has been updated to use `HTTPAuthorizationCredentials`

### **Port already in use**
```powershell
# Find what's using port 8080
netstat -ano | findstr :8080

# Kill the process (replace PID with actual process ID)
taskkill /PID <PID> /F
```

### **Node modules issues**
```powershell
cd C:\Users\Administrator\ai-code-review\frontend
# Remove and reinstall
rm -r node_modules
npm cache clean --force
npm install --legacy-peer-deps
```

### **Python venv issues**
```powershell
# Force recreate venv
cd C:\Users\Administrator\ai-code-review\python-service
rm -r venv
python -m venv venv
.\venv\Scripts\Activate.ps1
pip install -r requirements.txt
```

---

## 📝 **.env Configuration**

The `.env` file is located at: `C:\Users\Administrator\ai-code-review\.env`

Key settings:
- `DB_HOST=localhost`
- `DB_PORT=5432`
- `DB_NAME=codereview`
- `JWT_SECRET=` (generated)
- `OLAMA_BASE_URL=http://localhost:11434`

**To add OAuth2 (optional)**:
1. Create Google OAuth app: https://console.cloud.google.com
2. Create GitHub OAuth app: https://github.com/settings/developers
3. Update `.env` with Client IDs and Secrets

---

## 🎨 **Project Structure**

```
ai-code-review/
├── backend/              # Spring Boot REST API
│   ├── src/main/java/    # Java source code
│   ├── src/main/resources/ # application.yml, SQL
│   └── pom.xml           # Maven dependencies
├── python-service/       # FastAPI AI Analysis
│   ├── app/              # FastAPI application
│   ├── venv/             # Python virtual environment
│   └── requirements.txt   # Python dependencies
├── frontend/             # Angular web UI
│   ├── src/app/          # Angular components
│   ├── package.json      # npm dependencies
│   └── angular.json      # Angular CLI config
└── .env                  # Environment variables
```

---

## 📱 **Available URLs**

| Service | URL | Purpose |
|---------|-----|---------|
| Frontend | http://localhost:4200 | Web UI |
| Backend API | http://localhost:8080/api | REST API |
| Python Service | http://localhost:8001 | AI Analysis |
| Health Check | http://localhost:8080/api/health | Backend status |
| Health Check | http://localhost:8001/health | Python status |

---

## 🆘 **Getting Help**

1. Check terminal output for error messages
2. Verify all prerequisites are installed
3. Check ports aren't in use (`netstat -ano | findstr :8080`)
4. Restart services and try again5. Check database connection in PostgreSQL

---

**Happy coding! 🚀**
