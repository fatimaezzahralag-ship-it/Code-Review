@REM ====================================
@REM AI Code Review - Backend Starter
@REM ====================================
@echo off
cd /d "C:\Users\Administrator\ai-code-review\backend"

echo.
echo Checking Java installation...
java -version
if errorlevel 1 (
    echo ERROR: Java not found! Install Java 17+
    pause
    exit /b 1
)

echo.
echo Checking Maven installation...
mvn -v
if errorlevel 1 (
    echo.
    echo Maven not found. Using Maven Wrapper instead...
    echo.
    if exist "mvnw.cmd" (
        echo Starting with Maven Wrapper...
        call mvnw.cmd spring-boot:run
    ) else (
        echo ERROR: Maven not found and mvnw.cmd not available
        echo Download Maven from: https://maven.apache.org/download.cgi
        pause
        exit /b 1
    )
) else (
    echo.
    echo Starting Spring Boot backend...
    mvn spring-boot:run
)
