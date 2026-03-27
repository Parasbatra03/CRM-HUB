@echo off
REM Simple startup script for CRM Application (Windows Batch)
REM Save as 'start-app.bat' in the CRM root directory
REM Run by double-clicking or: start-app.bat

cls
echo.
echo ╔═════════════════════════════════════════════════════════════╗
echo ║        CRM HUB - STARTING APPLICATION (Backend + Frontend)  ║
echo ╚═════════════════════════════════════════════════════════════╝
echo.

REM Set environment variables
set Path=C:\apache-maven\bin;%Path%
set SPRING_PROFILES_ACTIVE=h2

REM Check if backend directory exists
if not exist "backend\" (
    echo ERROR: Backend directory not found!
    pause
    exit /b 1
)

if not exist "frontend\" (
    echo ERROR: Frontend directory not found!
    pause
    exit /b 1
)

REM Start Backend
echo.
echo ████████████████████████████████████████████████████████████
echo Starting Backend Server (Spring Boot)...
echo ████████████████████████████████████████████████████████████
echo.

start "CRM Backend - Spring Boot" cmd /k "cd backend && mvn spring-boot:run"

REM Wait for backend to start
echo.
echo ⏳ Waiting 20 seconds for backend to initialize...
timeout /t 20 /nobreak

REM Start Frontend
echo.
echo ████████████████████████████████████████████████████████████
echo Starting Frontend Server (Python HTTP Server)...
echo ████████████████████████████████████████████████████████████
echo.

start "CRM Frontend - Python Server" cmd /k "cd frontend && python -m http.server 5500"

REM Display success message
echo.
echo ✅ ═════════════════════════════════════════════════════════
echo ✅  APPLICATION STARTUP COMPLETE!
echo ✅ ═════════════════════════════════════════════════════════
echo.
echo 📱 SERVICES RUNNING:
echo.
echo    Backend (Spring Boot)
echo    ├─ URL: http://localhost:8080/api
echo    ├─ H2 Console: http://localhost:8080/api/h2-console
echo    └─ Status: Starting...
echo.
echo    Frontend (Python Server)
echo    ├─ URL: http://localhost:5500
echo    └─ Status: Starting...
echo.
echo 🔐 LOGIN CREDENTIALS:
echo.
echo    Admin:   admin / admin123
echo    Manager: manager / manager123
echo    Sales:   john / sales123
echo.
echo 🌐 OPEN IN BROWSER:
echo.
echo    » http://localhost:5500
echo.
echo ⏳ Both windows should open automatically.
echo    If not, manually open them as shown above.
echo.
pause
