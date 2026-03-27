# CRM Hub - Professional Lead Management System

A modern, **full-stack Customer Relationship Management (CRM)** application with lead management, sales reporting, and team analytics. Built with Spring Boot 3.1.5 and vanilla JavaScript.

[![Java](https://img.shields.io/badge/Java-21-blue.svg)](https://adoptium.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.5-green.svg)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/Database-H2%2FMySQL-orange.svg)](https://www.h2database.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](#license)

---

## ✨ Quick Features

✅ **Lead Management** - Create, assign, track leads through sales pipeline  
✅ **Sales Reporting** - Real-time team metrics and performance analytics  
✅ **User Management** - Role-based access control (ADMIN, MANAGER, SALES, VIEWER)  
✅ **JWT Authentication** - Secure token-based authentication with refresh tokens  
✅ **Responsive Dashboard** - Beautiful UI for mobile and desktop  
✅ **Report Generation** - Daily performance reports with date filtering  

---

## 🛠️ Tech Stack

### Backend
- **Framework**: Spring Boot 3.1.5
- **Security**: Spring Security 6.1+, JWT (JJWT 0.12.3)  
- **Database**: H2 (development), MySQL 8.0+ (production)
- **ORM**: Spring Data JPA + Hibernate
- **Build**: Maven 3.9+
- **Java**: JDK 21 LTS

### Frontend
- **HTML5**, **CSS3**, **Vanilla JavaScript** (ES6+)
- **Fetch API** for backend communication
- **localStorage** for token management
- **Responsive Design** with Flexbox & Grid

---

## ⚡ Quick Start (5 Minutes)

### Prerequisites
- Java 21 LTS
- Maven 3.9+
- Python 3.x
- Modern web browser

### 1️⃣ Start Backend

```powershell
$env:SPRING_PROFILES_ACTIVE = "h2"
cd "c:\Users\batra\OneDrive\Desktop\CRM\backend"
mvn spring-boot:run
```

**Wait for:** `Started CrmBackendApplication in ... seconds`

### 2️⃣ Start Frontend (New Terminal)

```powershell
cd "c:\Users\batra\OneDrive\Desktop\CRM\frontend"
python -m http.server 5500
```

### 3️⃣ Open Application

Navigate to: **`http://localhost:5500`**

### 4️⃣ Login

Use demo credentials:
- **Admin**: `admin` / `admin123`
- **Sales**: `john` / `sales123`

---

## 📁 Project Structure

```
CRM/
├── backend/                              # Java Spring Boot API
│   ├── src/main/java/com/crm/
│   │   ├── controller/                   # REST API endpoints (4 controllers)
│   │   ├── service/                      # Business logic (4 services)
│   │   ├── repository/                   # Data access (3 repositories)
│   │   ├── model/                        # JPA entities (3 models)
│   │   ├── security/                     # JWT & filters
│   │   └── config/                       # Security & CORS config
│   └── pom.xml                           # Maven configuration
│
└── frontend/                              # HTML/CSS/JavaScript
    ├── css/style.css                     # Styling
    ├── js/script.js                      # JavaScript utilities
    └── pages/
        ├── dashboard.html                # Dashboard overview
        ├── leads.html                    # Leads management
        ├── reports.html                  # Sales reports
        └── login.html                    # Authentication page
```

## 🚀 Getting Started

### Prerequisites

- **Java**: JDK 17 or higher
- **Maven**: For building the Java backend
- **MySQL**: Version 8.0+
- **Node.js**: Optional (for running a local server)

### Backend Setup

1. **Clone and Navigate**
   ```bash
   cd backend
   ```

2. **Configure Database**
   
   Create MySQL database:
   ```sql
   CREATE DATABASE crm_database;
   USE crm_database;
   ```

   Update `src/main/resources/application.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/crm_database
       username: root
       password: root
   ```

3. **Build the Project**
   ```bash
   mvn clean install
   ```

4. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```
   
   The backend will be available at `http://localhost:8080`

### Frontend Setup

1. **Navigate to Frontend**
   ```bash
   cd frontend
   ```

2. **Serve the Frontend**

   **Option A: Using Python**
   ```bash
   python -m http.server 5500
   ```

   **Option B: Using Node.js**
   ```bash
   npx http-server
   ```

3. **Access the Application**
   - Open browser and navigate to `http://localhost:5500` (or your configured port)

## 🔐 Authentication

### Demo Credentials

The application initializes with the following demo users:

| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN |
| manager | manager123 | MANAGER |
| john | sales123 | SALES |
| jane | sales123 | SALES |

### JWT Token Flow

1. User logs in with credentials
2. Server validates credentials and issues JWT token
3. Token is stored in browser's localStorage
4. Token is included in `Authorization: Bearer <token>` header for all requests
5. Server validates token on each request

## 📊 Features Implemented

### User Management
- ✅ Role-based access control (4 roles: ADMIN, MANAGER, SALES, VIEWER)
- ✅ User authentication with JWT tokens
- ✅ Password encryption with BCrypt
- ✅ User activation/deactivation
- ✅ Password change functionality

### Lead Management
- ✅ Create, Read, Update, Delete (CRUD) operations for leads
- ✅ Lead status tracking (NEW, CONTACTED, QUALIFIED, PROPOSAL, NEGOTIATION, CLOSED, LOST)
- ✅ Deal value tracking
- ✅ Follow-up date scheduling
- ✅ Lead assignment to sales team members
- ✅ Role-based lead visibility (Sales see only assigned leads)

### Sales Reports
- ✅ Daily sales report generation
- ✅ Team performance metrics
- ✅ Conversion rate calculations
- ✅ Top performer identification
- ✅ Date range reporting
- ✅ Team member filtering

### Dashboard
- ✅ Real-time metrics display
- ✅ Recent leads overview
- ✅ Activity feed
- ✅ Quick lead creation
- ✅ Conversion rate tracking
- ✅ Follow-ups due counter

## 🔌 API Endpoints

### Authentication
```
POST   /api/auth/login          # User login
POST   /api/auth/refresh        # Refresh JWT token
POST   /api/auth/validate       # Validate token
```

### Leads
```
GET    /api/leads               # Get all leads (with role-based filtering)
GET    /api/leads/{id}          # Get specific lead
POST   /api/leads               # Create new lead
PUT    /api/leads/{id}          # Update lead
DELETE /api/leads/{id}          # Delete lead
GET    /api/leads/search        # Search leads
GET    /api/leads/status/{status} # Get leads by status
GET    /api/leads/assigned-to/{userId} # Get user's leads
PUT    /api/leads/{id}/assign/{userId} # Assign lead to user
GET    /api/leads/follow-up/upcoming    # Get upcoming follow-ups
```

### Users
```
GET    /api/users               # Get all users (ADMIN only)
GET    /api/users/me            # Get current user
GET    /api/users/{id}          # Get specific user (ADMIN/MANAGER only)
POST   /api/users               # Create new user (ADMIN only)
PUT    /api/users/{id}          # Update user (ADMIN only)
DELETE /api/users/{id}          # Delete user (ADMIN only)
GET    /api/users/by-role/{role} # Get users by role
GET    /api/users/sales-team/active # Get active sales team
PUT    /api/users/{id}/password # Change password
PUT    /api/users/{id}/status   # Activate/Deactivate user
GET    /api/users/stats         # Get user statistics (ADMIN only)
```

### Sales Reports
```
GET    /api/reports/today       # Get today's reports
GET    /api/reports/{id}        # Get specific report
POST   /api/reports/generate/{userId} # Generate daily report
GET    /api/reports/top-performers # Get top performers
GET    /api/reports/date-range  # Get reports by date range
```

## 🛡️ Security Features

- **JWT Authentication**: Stateless token-based authentication
- **BCrypt Password Hashing**: Secure password storage
- **Role-Based Access Control (RBAC)**: Fine-grained permission control
- **CORS Configuration**: Support for cross-origin requests
- **Token Expiration**: 24 hours for access tokens, 7 days for refresh tokens
- **Method-Level Security**: @PreAuthorize annotations on controller methods

## 📁 Database Schema

### users table
- User credentials and profile information
- Role-based access definition
- Last login tracking

### leads table
- Lead contact information
- Status and deal tracking
- Assignment to sales team members
- Follow-up date scheduling

### sales_reports table
- Daily reporting metrics
- Team performance data
- Conversion rate tracking
- Deal value aggregation

## 🔧 Configuration

### application.yml Settings

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/crm_database
    username: root
    password: root
    
jwt:
  secret: "your-secret-key-here-must-be-at-least-512-bits"
  expiration: 86400000          # 24 hours
  refresh-expiration: 604800000  # 7 days
```

## 📝 API Response Examples

### Successful Login
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
  "user": {
    "id": 1,
    "username": "admin",
    "firstName": "Admin",
    "lastName": "User",
    "role": "ADMIN"
  },
  "message": "Login successful"
}
```

### Get Leads
```json
[
  {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    "companyName": "Tech Corp",
    "status": "QUALIFIED",
    "dealValue": 50000.00,
    "assignedTo": {
      "id": 3,
      "firstName": "Jane",
      "lastName": "Smith"
    },
    "createdAt": "2024-01-15T10:30:00"
  }
]
```

## 🐛 Troubleshooting

### Issue: MySQL Connection Failed
**Solution**: Verify MySQL is running and credentials are correct in `application.yml`

### Issue: CORS Errors
**Solution**: Check that frontend and backend are on allowed origins in `SecurityConfig`

### Issue: JWT Token Invalid
**Solution**: Clear localStorage and re-login. Check token expiration time in configuration.

### Issue: Port Already in Use
**Solution**: Change port in `application.yml`:
```yaml
server:
  port: 8081
```

## 📚 Technology Stack

### Backend
- **Framework**: Spring Boot 3.1.5
- **Security**: Spring Security + JWT (jjwt)
- **Database**: MySQL 8.0
- **ORM**: Spring Data JPA
- **Build Tool**: Maven
- **Java Version**: 17

### Frontend
- **HTML5**: Semantic markup
- **CSS3**: Modern styling with animations
- **JavaScript**: Vanilla JS (no frameworks)
- **LocalStorage**: Client-side data persistence

## 👥 User Roles & Permissions

| Role | Permissions |
|------|------------|
| **ADMIN** | Full system access, user management, view all leads, manage reports |
| **MANAGER** | Team management, view team leads, generate reports, assign leads |
| **SALES** | Manage assigned leads, create new leads, update own leads |
| **VIEWER** | Read-only access to leads and reports |

## 🔄 Development Workflow

1. **Start MySQL Service**
2. **Run Backend**: `mvn spring-boot:run`
3. **Serve Frontend**: `python -m http.server 5500`
4. **Navigate to**: `http://localhost:5500`
5. **Login** with demo credentials
6. **Explore** the dashboard and features

## 📞 Support

For issues or questions:
1. Check the troubleshooting section
2. Verify all services are running
3. Review application logs for error messages
4. Ensure correct configuration in `application.yml`

## 📄 License

This is a demo CRM application for learning purposes.

---

**Last Updated**: March 2024
**Version**: 1.0.0
