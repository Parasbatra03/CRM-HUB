# 🚀 CRM Hub - Getting Started Guide

## Quick Navigation
- [**Automatic Setup** (Recommended)](#-automatic-setup---easiest)
- [**Manual Setup**](#-manual-setup---advanced)
- [**Detailed Instructions**](#-detailed-instructions)
- [**Troubleshooting**](#-troubleshooting)
- [**Project Features**](#-project-features)
- [**API Testing**](#-api-testing)

---

## ⚡ Automatic Setup - EASIEST

### Option 1A: PowerShell Script (Recommended)

**Step 1: Download/Clone the Project**
```
c:\Users\batra\OneDrive\Desktop\CRM
```

**Step 2: Open PowerShell and Run**
```powershell
# Navigate to CRM directory
cd "c:\Users\batra\OneDrive\Desktop\CRM"

# Run the startup script
powershell -ExecutionPolicy Bypass -File start-app.ps1
```

**That's it!** The script will:
- ✅ Verify Java, Maven, and Python are installed
- ✅ Start Backend on port 8080
- ✅ Start Frontend on port 5500
- ✅ Display login credentials and URLs
- ✅ Show database console information

**Expected Output:**
```
✅ APPLICATION STARTUP COMPLETE!

📱 SERVICES RUNNING:
  Backend: http://localhost:8080/api
  Frontend: http://localhost:5500
  
🔐 LOGIN CREDENTIALS:
  Admin: admin / admin123
  Sales: john / sales123
```

---

### Option 1B: Windows Batch Script

**Step 1: Navigate to CRM Directory**
```cmd
cd c:\Users\batra\OneDrive\Desktop\CRM
```

**Step 2: Double-click `start-app.bat`**

Or from command prompt:
```cmd
start-app.bat
```

**Result:** Two command windows will open:
- One for Backend (keeps running)
- One for Frontend (keeps running)

---

## 🔧 Manual Setup - ADVANCED

### For Users Who Prefer Running Manually

#### Terminal 1 - Start Backend

```powershell
# Set environment
$env:Path = "C:\apache-maven\bin;$env:Path"
$env:SPRING_PROFILES_ACTIVE = "h2"

# Navigate and run
cd "c:\Users\batra\OneDrive\Desktop\CRM\backend"
mvn spring-boot:run
```

**Wait for output:**
```
Started CrmBackendApplication in 15.234 seconds (JVM running for 18.567)
Tomcat started on port(s): 8080 with context path '/api'
```

---

#### Terminal 2 - Start Frontend

```powershell
# Open a NEW PowerShell/Command Prompt window
cd "c:\Users\batra\OneDrive\Desktop\CRM\frontend"
python -m http.server 5500
```

**Wait for output:**
```
Serving HTTP on 0.0.0.0 port 5500
```

---

#### Terminal 3 (Optional) - Access Application

```powershell
# You can optionally open the browser from another terminal
Start-Process "http://localhost:5500"
```

---

## 📖 Detailed Instructions

### Prerequisites Check

Before starting, verify you have everything installed:

#### 1. Java 21 LTS
```powershell
java -version
```
Expected: `Java 21.x.x` or higher

**If not installed:** [Download Java 21 LTS](https://adoptium.net/)

---

#### 2. Maven 3.9+
```powershell
mvn --version
```
Expected: `Apache Maven 3.9.x`

**If not installed:** [Download Maven](https://maven.apache.org/download.cgi)

**Then add to PATH:**
```powershell
$env:Path = "C:\apache-maven\bin;$env:Path"
```

---

#### 3. Python 3.x
```powershell
python --version
```
Expected: `Python 3.8` or higher

**If not installed:** [Download Python](https://www.python.org/downloads/)

---

### Project Files Overview

```
c:\Users\batra\OneDrive\Desktop\CRM\
├── start-app.ps1              ← Use this (PowerShell)
├── start-app.bat              ← Or this (Batch)
├── README.md                  ← Full documentation
├── backend/                   ← Spring Boot API
│   ├── src/main/java/...      ← Java code
│   ├── src/main/resources/    ← Config files
│   └── pom.xml                ← Dependencies
└── frontend/                  ← Web UI
    ├── index.html             ← Landing page
    ├── login.html             ← Login page
    ├── pages/
    │   ├── dashboard.html     ← Main dashboard
    │   ├── leads.html         ← Lead management
    │   └── reports.html       ← Sales reports
    ├── css/                   ← Styles
    └── js/                    ← Utilities
```

---

## 🌐 Access the Application

Once both services are running:

### 1. Open Browser
Navigate to:
```
http://localhost:5500
```

### 2. Click "Sign In"
You'll be redirected to login page

### 3. Enter Credentials
```
Username: admin
Password: admin123
```

### 4. Explore Dashboard
- View metrics
- Create leads
- Check reports
- Manage users (admin only)

---

## 📊 Backend Services & URLs

### API Base URL
```
http://localhost:8080/api
```

### H2 Database Console
```
http://localhost:8080/api/h2-console
```

**Login to H2:**
- JDBC URL: `jdbc:h2:mem:crm_database`
- Username: `sa`
- Password: (leave empty)

### Sample API Calls

**Login:**
```powershell
$body = @{
    username = "admin"
    password = "admin123"
} | ConvertTo-Json

curl -X POST http://localhost:8080/api/auth/login `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

**Create Lead:**
```powershell
$token = "YOUR_TOKEN_HERE"
$body = @{
    name = "ABC Company"
    email = "contact@abc.com"
    phoneNumber = "555-1234"
    companyName = "ABC Corp"
    dealValue = 50000
    status = "NEW"
} | ConvertTo-Json

curl -X POST http://localhost:8080/api/leads `
  -Headers @{"Content-Type"="application/json"; "Authorization"="Bearer $token"} `
  -Body $body
```

---

## 🔐 Demo User Accounts

| Role | Username | Password | Access Level |
|------|----------|----------|--------------|
| **Admin** | `admin` | `admin123` | Full system access |
| **Manager** | `manager` | `manager123` | Team management |
| **Sales Rep 1** | `john` | `sales123` | Own leads only |
| **Sales Rep 2** | `jane` | `sales123` | Own leads only |

---

## 📱 Features Tour

### 🏠 Dashboard
- Total leads count
- Today's new leads
- Conversion rate
- Follow-ups due
- Recent activity feed
- Quick lead creation

### 📝 Leads Management
- View all leads
- Filter by status (NEW → CONTACTED → QUALIFIED → PROPOSAL → NEGOTIATION → CLOSED/LOST)
- Search by name/email/company
- Create new leads
- Edit lead details
- Delete leads (Admin/Manager/Creator only)
- Assign to sales team
- Track deal values

### 📊 Sales Reports
- Team performance metrics
- Individual metrics per sales rep
- Top performers ranking (🥇🥈🥉)
- Conversion rate analysis
- Daily report generation
- Date range filtering
- Export capability (coming soon)

### 👥 User Management (Admin Only)
- View all users
- Create new users
- Edit user details
- Change user roles
- Activate/deactivate accounts
- Reset passwords
- View user statistics

---

## 🐛 Troubleshooting

### Problem: "Unable to fetch" error during login

**Cause:** Backend is not running or CORS issue

**Solution:**
1. Check if backend window shows: `Tomcat started on port(s): 8080`
2. Test backend: Open `http://localhost:8080/api/leads` (will show 401 error, which is expected)
3. If both services are running, clear browser cache: `Ctrl+Shift+Delete`
4. Reload frontend: `Ctrl+Shift+R`

---

### Problem: Port 8080 already in use

**Check what's using it:**
```powershell
netstat -ano | findstr :8080
```

**Kill the process:**
```powershell
taskkill /PID <PID_NUMBER> /F
```

**Or change the backend port:**
Edit `backend/src/main/resources/application-h2.yml`:
```yaml
server:
  port: 9090  # Change to any available port
```

---

### Problem: Port 5500 already in use

**Use different port:**
```powershell
cd frontend
python -m http.server 6000
```

Then access: `http://localhost:6000`

---

### Problem: Java not found

```powershell
# Check installation
java -version

# If not found, download from:
# https://adoptium.net/

# After installation, verify:
java -version
```

---

### Problem: Maven not found

```powershell
# Check installation
mvn --version

# If not found, download from:
# https://maven.apache.org/download.cgi

# Add to PATH (replace with your Maven path):
$env:Path = "C:\Program Files\Apache\maven-3.9.6\bin;$env:Path"

# Verify:
mvn --version
```

---

### Problem: Python not found

```powershell
# Check installation
python --version

# If not found, download from:
# https://www.python.org/downloads/

# After installation, verify:
python --version
```

---

### Problem: Data not persisting after restart

**This is normal!** H2 in-memory database loses data when the app restarts.

**To keep data:**
1. Switch to MySQL (see README.md)
2. Or implement database backup using H2 file mode

---

### Problem: Backend starts but frontend can't reach it

**Check CORS configuration:**

1. Backend CORS is configured for `localhost:5500`
2. Make sure you're accessing from `http://localhost:5500` (not 127.0.0.1)
3. Frontend logs (F12 Console) should show details

---

## 🔄 Common Operations

### Restart Services

**If only backend crashed:**
1. Close backend window
2. Start backend again in Terminal 1
3. Frontend will reconnect automatically

**If only frontend crashed:**
1. Close frontend window
2. Start frontend again in Terminal 2
3. Refresh browser

**If both crashed:**
1. Close both windows
2. Run `start-app.ps1` or `start-app.bat` again

---

### Stop Services

**Option 1:** Press `Ctrl+C` in each terminal window

**Option 2:** Close the terminal windows directly

**Option 3:** PowerShell command
```powershell
# Stop all Maven processes
taskkill /IM java.exe /F

# Stop Python HTTP server
taskkill /IM python.exe /F
```

---

### Change JWT Token Expiration

Edit `backend/src/main/resources/application-h2.yml`:
```yaml
jwt:
  secret: your-secret-key-here
  expiration: 86400000        # 24 hours in milliseconds
  refresh-expiration: 604800000  # 7 days in milliseconds
```

Then restart backend.

---

## 🚀 Next Steps

1. ✅ **Run the application** (see above)
2. ✅ **Login with demo credentials**
3. ✅ **Explore the dashboard**
4. ✅ **Create a test lead**
5. ✅ **Check the reports page**
6. ✅ **Customize for your needs**

---

## 📚 Additional Resources

- Full README: `README.md`
- API Documentation: `README.md` (API Endpoints section)
- Database Schema: `backend/database-schema.sql`
- Frontend Code: `frontend/` folder
- Backend Code: `backend/src/main/java/com/crm/` folder

---

## 💡 Tips & Tricks

1. **Quick Debug:** Open Developer Tools (F12) on frontend to see API calls
2. **Database Browser:** Visit `http://localhost:8080/api/h2-console`
3. **API Testing:** Use curl or Postman to test endpoints
4. **Test Data:** Sample leads are auto-created on startup
5. **Remember Me:** Check login page "Remember me" to save username

---

## 📞 Support

If you encounter issues:

1. Check **Troubleshooting** section above
2. Verify all prerequisites are installed
3. Check both terminal windows for error messages
4. Clear browser cache and cookies
5. Restart the application completely
6. Check backend logs for SQL or authentication errors

---

## ✅ Checklist Before Going Live

- [ ] Switch from H2 to MySQL database
- [ ] Update JWT secret key
- [ ] Configure HTTPS
- [ ] Update CORS allowed origins
- [ ] Set strong passwords for demo users
- [ ] Configure backup strategy
- [ ] Test all user roles
- [ ] Verify email notifications (if added)
- [ ] Load test with sample data
- [ ] Document customizations

---

**Happy CRM-ing! 🎉**
