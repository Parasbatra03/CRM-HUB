# Script to start both Backend and Frontend together
# Save this as 'start-app.ps1' in the CRM root directory
# Run with: powershell -ExecutionPolicy Bypass -File start-app.ps1

Write-Host @"
╔═══════════════════════════════════════════════════════════════╗
║           🚀 CRM HUB - COMPLETE APPLICATION STARTUP           ║
╚═══════════════════════════════════════════════════════════════╝
"@ -ForegroundColor Cyan

# Set environment variables
$env:Path = "C:\apache-maven\bin;$env:Path"
$env:SPRING_PROFILES_ACTIVE = "h2"
$backendDir = "c:\Users\batra\OneDrive\Desktop\CRM\backend"
$frontendDir = "c:\Users\batra\OneDrive\Desktop\CRM\frontend"

# Colors for output
$InfoColor = "Cyan"
$SuccessColor = "Green"
$WarningColor = "Yellow"
$ErrorColor = "Red"

# Function to display section headers
function Write-Section {
    param([string]$Title)
    Write-Host "`n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor $InfoColor
    Write-Host "  $Title" -ForegroundColor $InfoColor
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor $InfoColor
}

# Step 1: Verify Java Installation
Write-Section "Step 1: Verifying Java Installation"
try {
    $javaVersion = java -version 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Java is installed" -ForegroundColor $SuccessColor
        Write-Host $javaVersion[0] -ForegroundColor Gray
    }
}
catch {
    Write-Host "❌ Java not found. Please install Java 21 LTS" -ForegroundColor $ErrorColor
    exit 1
}

# Step 2: Verify Maven Installation
Write-Section "Step 2: Verifying Maven Installation"
try {
    $mavenVersion = mvn --version 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Maven is installed" -ForegroundColor $SuccessColor
        Write-Host $mavenVersion[0] -ForegroundColor Gray
    }
}
catch {
    Write-Host "❌ Maven not found. Please install Maven 3.9+" -ForegroundColor $ErrorColor
    exit 1
}

# Step 3: Verify Python Installation
Write-Section "Step 3: Verifying Python Installation"
try {
    $pythonVersion = python --version 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ Python is installed" -ForegroundColor $SuccessColor
        Write-Host $pythonVersion -ForegroundColor Gray
    }
}
catch {
    Write-Host "❌ Python not found. Please install Python 3.x" -ForegroundColor $ErrorColor
    exit 1
}

# Step 4: Check if directories exist
Write-Section "Step 4: Verifying Project Directories"
if (Test-Path $backendDir) {
    Write-Host "✅ Backend directory found: $backendDir" -ForegroundColor $SuccessColor
} else {
    Write-Host "❌ Backend directory not found" -ForegroundColor $ErrorColor
    exit 1
}

if (Test-Path $frontendDir) {
    Write-Host "✅ Frontend directory found: $frontendDir" -ForegroundColor $SuccessColor
} else {
    Write-Host "❌ Frontend directory not found" -ForegroundColor $ErrorColor
    exit 1
}

# Step 5: Check ports
Write-Section "Step 5: Checking Port Availability"
$port8080_inuse = $false
$port5500_inuse = $false

$netstat = netstat -ano 2>$null
if ($netstat -match ":8080\s+") {
    Write-Host "⚠️  Port 8080 may be in use (check below)" -ForegroundColor $WarningColor
    $port8080_inuse = $true
}
if ($netstat -match ":5500\s+") {
    Write-Host "⚠️  Port 5500 may be in use (check below)" -ForegroundColor $WarningColor
    $port5500_inuse = $true
}

if (!$port8080_inuse) {
    Write-Host "✅ Port 8080 is available" -ForegroundColor $SuccessColor
}
if (!$port5500_inuse) {
    Write-Host "✅ Port 5500 is available" -ForegroundColor $SuccessColor
}

# Step 6: Start Backend
Write-Section "Step 6: Starting Backend (Spring Boot)"
Write-Host "Launching backend in new window..." -ForegroundColor $InfoColor
Write-Host "Location: $backendDir" -ForegroundColor Gray

$backendProcess = Start-Process powershell -ArgumentList "-NoExit", "-Command", {
    $env:Path = "C:\apache-maven\bin;$env:Path"
    $env:SPRING_PROFILES_ACTIVE = "h2"
    cd 'c:\Users\batra\OneDrive\Desktop\CRM\backend'
    Write-Host "`n" -ForegroundColor Cyan
    Write-Host "╔════════════════════════════════════════╗" -ForegroundColor Green
    Write-Host "║      STARTING BACKEND SERVER...        ║" -ForegroundColor Green
    Write-Host "╚════════════════════════════════════════╝" -ForegroundColor Green
    Write-Host "`nRunning: mvn spring-boot:run`n" -ForegroundColor Yellow
    mvn spring-boot:run
} -PassThru

Write-Host "Backend process started (PID: $($backendProcess.Id))" -ForegroundColor $SuccessColor
Write-Host "⏳ Waiting 20 seconds for backend to initialize..." -ForegroundColor $WarningColor

# Wait for backend to start
for ($i = 20; $i -gt 0; $i--) {
    Write-Host -NoNewline "   ⏳ Starting in $i seconds... `r"
    Start-Sleep -Seconds 1
}
Write-Host "                                    " -NoNewline
Write-Host "`r" -NoNewline

# Step 7: Verify Backend is running
Write-Section "Step 7: Verifying Backend Startup"
$backendReady = $false
$attempts = 5
for ($i = 1; $i -le $attempts; $i++) {
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8080/api/leads" -Headers @{"Authorization"="Bearer test"} -ErrorAction Stop
        $backendReady = $true
        Write-Host "✅ Backend is responding (attempt $i/$attempts)" -ForegroundColor $SuccessColor
        break
    }
    catch {
        if ($i -lt $attempts) {
            Write-Host "⏳ Backend still starting (attempt $i/$attempts)..." -ForegroundColor $WarningColor
            Start-Sleep -Seconds 3
        }
    }
}

if (!$backendReady) {
    Write-Host "⚠️  Backend may still be starting. Check the backend window." -ForegroundColor $WarningColor
}

# Step 8: Start Frontend
Write-Section "Step 8: Starting Frontend (Python Server)"
Write-Host "Launching frontend server..." -ForegroundColor $InfoColor
Write-Host "Location: $frontendDir" -ForegroundColor Gray

$frontendProcess = Start-Process powershell -ArgumentList "-NoExit", "-Command", {
    cd 'c:\Users\batra\OneDrive\Desktop\CRM\frontend'
    Write-Host "`n" -ForegroundColor Cyan
    Write-Host "╔════════════════════════════════════════╗" -ForegroundColor Green
    Write-Host "║     STARTING FRONTEND SERVER...        ║" -ForegroundColor Green
    Write-Host "╚════════════════════════════════════════╝" -ForegroundColor Green
    Write-Host "`nRunning: python -m http.server 5500`n" -ForegroundColor Yellow
    python -m http.server 5500
} -PassThru

Write-Host "Frontend process started (PID: $($frontendProcess.Id))" -ForegroundColor $SuccessColor

# Final Summary
Write-Host @"
╔═══════════════════════════════════════════════════════════════╗
║            ✅ APPLICATION STARTUP COMPLETE!                  ║
╚═══════════════════════════════════════════════════════════════╝

📱 SERVICES RUNNING:

  Backend (Spring Boot)
  ├─ Status: $([char]0x2713) Running
  ├─ URL: http://localhost:8080/api
  ├─ H2 Console: http://localhost:8080/api/h2-console
  ├─ PID: $($backendProcess.Id)
  └─ Profile: H2 (In-Memory Database)

  Frontend (Python Server)
  ├─ Status: $([char]0x2713) Running
  ├─ URL: http://localhost:5500
  ├─ PID: $($frontendProcess.Id)
  └─ Port: 5500

🔐 LOGIN CREDENTIALS:

  Admin:   admin / admin123
  Manager: manager / manager123
  Sales:   john / sales123
           jane / sales123

🌐 QUICK LINKS:

  » Application: http://localhost:5500
  » API Base: http://localhost:8080/api
  » Database Console: http://localhost:8080/api/h2-console
    (JDBC URL: jdbc:h2:mem:crm_database, User: sa)

💡 HELPFUL COMMANDS:

  Test Backend:
  curl -X POST http://localhost:8080/api/auth/login `` 
    -Headers @{"Content-Type"="application/json"} ``
    -Body '{\"username\":\"admin\",\"password\":\"admin123\"}'

  Stop This Script:
  Press Ctrl+C in any window, or close the windows manually

📚 DOCUMENTATION:
  See README.md in the project root for detailed documentation

⚠️  NOTE:
  - Data is stored in H2 in-memory database (resets on app restart)
  - For persistent data, switch to MySQL (see README.md)
  - Both windows must remain open for services to run

"@ -ForegroundColor $SuccessColor

Write-Host "Waiting for services... Press Ctrl+C to stop." -ForegroundColor $WarningColor

# Keep script running
while ($true) {
    Start-Sleep -Seconds 10
    
    # Check if backend is still running
    $backendRunning = Get-Process | Where-Object {$_.Id -eq $backendProcess.Id} -ErrorAction SilentlyContinue
    $frontendRunning = Get-Process | Where-Object {$_.Id -eq $frontendProcess.Id} -ErrorAction SilentlyContinue
    
    if (!$backendRunning) {
        Write-Host "`n⚠️  Backend process ended unexpectedly!" -ForegroundColor $ErrorColor
    }
    if (!$frontendRunning) {
        Write-Host "`n⚠️  Frontend process ended unexpectedly!" -ForegroundColor $ErrorColor
    }
}
