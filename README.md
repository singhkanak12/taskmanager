# Task Manager - Spring Boot REST API

A comprehensive task management REST API built with Spring Boot, featuring JWT authentication, OAuth2 login (Google), role-based authorization, and task status tracking.

**Base URL:** `http://localhost:8080`

---

## 📋 Table of Contents

1. [Quick Start](#quick-start)
2. [Authentication Methods](#authentication-methods)
   - [Email/Password Registration & Login](#emailpassword-registration--login)
   - [OAuth2 Login (Google)](#oauth2-login-google)
3. [Complete API Reference](#complete-api-reference)
4. [Task Status & Authorization](#task-status--authorization)
5. [Postman Examples](#postman-examples)

---

## 🚀 Quick Start

### Prerequisites
- Java 11+
- PostgreSQL database
- Maven

### Setup
1. **Configure Database** in `application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/taskmanager
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

2. **Start Application:**
   ```bash
   ./mvnw spring-boot:run
   ```

3. **Test Connection:**
   ```
   GET http://localhost:8080/
   ```

---

## 🔐 Authentication Methods

### Email/Password Registration & Login

#### Step 1: Register New User
```
POST http://localhost:8080/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "name": "John Doe"
}
```

**Response (201 Created):**
```json
{
  "message": "User registered successfully",
  "userId": 1,
  "email": "user@example.com"
}
```

**Error Responses:**
- `400 Bad Request`: "Email is required" or "Invalid email format"
- `409 Conflict`: "Email already exists"

---

#### Step 2: Authenticate (Get JWT Token)
```
POST http://localhost:8080/authenticate
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response (200 OK):**
```json
{
  "jwtToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Error Response:**
- `401 Unauthorized`: "Incorrect Email or Password"

**⚠️ Save this JWT token!** Use it in all authenticated requests.

---

### OAuth2 Login (Google)

**⚠️ Important:** OAuth2 requires browser redirects. You cannot test it directly in Postman.

#### Google OAuth2 Setup

**Step 1: Get Google OAuth Credentials**

1. Open browser → Go to: `https://console.cloud.google.com/apis/credentials`
2. Click "Create Credentials" → "OAuth client ID"
3. Configure OAuth consent screen (if first time):
   - **User Type:** External (or Internal if using Google Workspace)
   - **App name:** `Task Manager`
   - **User support email:** Your email
   - **Developer contact:** Your email
   - **Scopes:** Click "Add or Remove Scopes" → Select `email` and `profile` → Click "Update" → "Save and Continue"
   - **Test users:** Add your email → "Save and Continue"
   - **Click:** "Back to Dashboard"
4. Back to Credentials page, click: "Create Credentials" → "OAuth client ID"
5. Application type: **Web application**
6. Name: `Task Manager`
7. Authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`
8. Click "Create"
9. Copy **Client ID** and **Client Secret**

**Step 2: Configure Credentials**

Open `src/main/resources/application.properties` and update:
```properties
spring.security.oauth2.client.registration.google.client-id= your_google_client_id_here
spring.security.oauth2.client.registration.google.client-secret= your_google_client_secret_here
```

**Step 3: Login with Google**

1. **Open browser** → Visit: `http://localhost:8080/oauth2/authorization/google`
2. **You'll be redirected to Google** → Select your Google account or enter email
3. **Enter your password** → Click "Next"
4. **Review the permissions** → Click "Allow"
5. **You'll be redirected back** and see JSON response:
   ```json
   {
     "jwtToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
   }
   ```
6. **Copy the `jwtToken`** value

**Step 4: Use Token in Postman**

For any authenticated API request, add header:
```
Authorization: Bearer <your_jwt_token_from_step_3>
```

---

## 📚 Complete API Reference

### 🔓 Public Endpoints (No Authentication)

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/` | Welcome page |
| `POST` | `/register` | Register new user (email/password) |
| `POST` | `/authenticate` | Login, get JWT token |
| `GET` | `/oauth2/authorization/google` | Start Google OAuth (browser) |

---

### 🔐 Authenticated Endpoints (Require JWT Token)

**Add this header to all requests:**
```
Authorization: Bearer <your_jwt_token>
```

---

### 📝 Task Endpoints

#### 1. Get All Tasks (Admin Only)
```
GET http://localhost:8080/todos
Authorization: Bearer <jwt_token>
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "task": "Complete project",
    "status": "IN_PROGRESS",
    "dueDate": "2024-12-31T23:59:59",
    "author": {
      "id": 1,
      "email": "user@example.com",
      "name": "John Doe"
    }
  }
]
```

**Error:**
- `403 Forbidden`: "Only administrators can view all tasks..." (if not admin)

---

#### 2. Get Task by ID
```
GET http://localhost:8080/todos/{id}
Authorization: Bearer <jwt_token>
```

**Example:**
```
GET http://localhost:8080/todos/1
```

**Response (200 OK):**
```json
{
  "id": 1,
  "task": "Complete project",
  "status": "IN_PROGRESS",
  "dueDate": "2024-12-31T23:59:59",
  "author": {
    "id": 1,
    "email": "user@example.com",
    "name": "John Doe"
  }
}
```

**Errors:**
- `404 Not Found`: Task doesn't exist
- `403 Forbidden`: "You can only access your own tasks" (if not admin and not task owner)

---

#### 3. Get Tasks by User ID
```
GET http://localhost:8080/todos/user/{user_id}
Authorization: Bearer <jwt_token>
```

**Example:**
```
GET http://localhost:8080/todos/user/1
```

**Response (200 OK):** Array of tasks for that user

**Errors:**
- `403 Forbidden`: "You can only view your own tasks. Your user ID is: X" (if not admin and user_id doesn't match)

---

#### 4. Get Tasks by User ID and Status
```
GET http://localhost:8080/todos/user/{user_id}/{status}
Authorization: Bearer <jwt_token>
```

**Example:**
```
GET http://localhost:8080/todos/user/1/PENDING
```

**Valid Status Values:**
- `PENDING` - Tasks that are overdue (due date passed) or not started
- `IN_PROGRESS` - Tasks currently being worked on
- `DONE` - Completed tasks

**Response (200 OK):** Array of tasks matching the status

**Note:** `PENDING` is computed dynamically - if `dueDate` has passed and task is not `DONE`, it shows as `PENDING` even if stored status is different.

---

#### 5. Create Task
```
POST http://localhost:8080/todos
Authorization: Bearer <jwt_token>
Content-Type: application/json

{
  "task": "Complete project documentation",
  "dueDate": "2024-12-31T23:59:59"
}
```

**Note:**
- `status` is automatically set to `IN_PROGRESS` on creation (ignored if provided)
- `author` is automatically set to current user (can be omitted)
- `dueDate` format: `YYYY-MM-DDTHH:mm:ss` (ISO 8601)

**Response (201 Created):**
```json
{
  "id": 1,
  "task": "Complete project documentation",
  "status": "IN_PROGRESS",
  "dueDate": "2024-12-31T23:59:59",
  "author": {
    "id": 1,
    "email": "user@example.com",
    "name": "John Doe"
  }
}
```

---

#### 6. Update Task
```
PUT http://localhost:8080/todos/{id}
Authorization: Bearer <jwt_token>
Content-Type: application/json

{
  "task": "Updated task description",
  "status": "DONE",
  "dueDate": "2024-12-31T23:59:59",
  "author": {
    "id": 1
  }
}
```

**Example:**
```
PUT http://localhost:8080/todos/1
```

**Response (200 OK):** Updated task object

**Errors:**
- `404 Not Found`: Task doesn't exist
- `403 Forbidden`: "You can only update your own tasks" (if not admin and not task owner)

---

#### 7. Delete Task
```
DELETE http://localhost:8080/todos/{id}
Authorization: Bearer <jwt_token>
```

**Example:**
```
DELETE http://localhost:8080/todos/1
```

**Response (200 OK):** Empty body

**Errors:**
- `404 Not Found`: Task doesn't exist
- `403 Forbidden`: "You can only delete your own tasks" (if not admin and not task owner)

---

### 👥 User Endpoints

#### 8. Get All Users
```
GET http://localhost:8080/users
Authorization: Bearer <jwt_token>
```

**Response (200 OK):** Array of user objects

**Note:** Requires `USER` or `ADMIN` role

---

#### 9. Create User (Admin/User)
```
POST http://localhost:8080/users
Authorization: Bearer <jwt_token>
Content-Type: application/json

{
  "email": "newuser@example.com",
  "password": "password123",
  "name": "New User",
  "role": "USER",
  "provider": "local",
  "active": true
}
```

**Response:** Returns created user's ID (Long)

---

#### 10. Update User
```
PUT http://localhost:8080/users/{user_id}
Authorization: Bearer <jwt_token>
Content-Type: application/json

{
  "email": "updated@example.com",
  "name": "Updated Name",
  "role": "USER"
}
```

**Example:**
```
PUT http://localhost:8080/users/1
```

---

#### 11. Delete User
```
DELETE http://localhost:8080/users/{user_id}
Authorization: Bearer <jwt_token>
```

**Example:**
```
DELETE http://localhost:8080/users/1
```

**Note:** This also deletes all tasks associated with the user.

---

### 👑 Admin Endpoints

#### 12. Admin Endpoint
```
GET http://localhost:8080/admin
Authorization: Bearer <admin_jwt_token>
```

**Response (200 OK):** HTML string with "Admin Endpoint" message

**Error:**
- `403 Forbidden`: Requires `ADMIN` role

---

## 🎯 Task Status & Authorization

### Task Status Values

- **PENDING**: Task is overdue (due date passed) or not started
  - Computed dynamically: If `dueDate` has passed and status is not `DONE`, shows as `PENDING`
- **IN_PROGRESS**: Task is currently being worked on (default on creation)
- **DONE**: Task is completed

### Authorization Rules

#### Regular Users:
- ✅ Can only fetch **their own tasks**
- ✅ Can only view/update/delete **their own tasks**
- ❌ Cannot access `GET /todos` (all tasks) - returns 403
- ❌ Cannot access other users' tasks - returns 403

#### Admin Users:
- ✅ Can fetch **ALL tasks** from **ALL users** via `GET /todos`
- ✅ Can fetch tasks for **any user** via `GET /todos/user/{user_id}`
- ✅ Can fetch tasks by status for **any user**
- ✅ Can view/update/delete **any task**
- ✅ Can manage users via `/users` endpoints

---

## 📋 Postman Examples

### Complete Workflow Example

#### Step 1: Register
```json
POST http://localhost:8080/register
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "test123",
  "name": "Test User"
}
```

#### Step 2: Authenticate
```json
POST http://localhost:8080/authenticate
Content-Type: application/json

{
  "email": "test@example.com",
  "password": "test123"
}
```

**Save the `jwtToken` from response!**

#### Step 3: Create Task
```json
POST http://localhost:8080/todos
Authorization: Bearer <jwt_token>
Content-Type: application/json

{
  "task": "My first task",
  "dueDate": "2024-12-31T23:59:59"
}
```

#### Step 4: Get My Tasks
```
GET http://localhost:8080/todos/user/1
Authorization: Bearer <jwt_token>
```

#### Step 5: Get Tasks by Status
```
GET http://localhost:8080/todos/user/1/IN_PROGRESS
Authorization: Bearer <jwt_token>
```

#### Step 6: Update Task
```json
PUT http://localhost:8080/todos/1
Authorization: Bearer <jwt_token>
Content-Type: application/json

{
  "task": "Updated task",
  "status": "DONE",
  "dueDate": "2024-12-31T23:59:59",
  "author": {
    "id": 1
  }
}
```

#### Step 7: Delete Task
```
DELETE http://localhost:8080/todos/1
Authorization: Bearer <jwt_token>
```

---

## 🔧 Configuration

### Database Configuration
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/taskmanager
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### OAuth2 Configuration
```properties
# Google OAuth2
spring.security.oauth2.client.registration.google.client-id= your_client_id
spring.security.oauth2.client.registration.google.client-secret= your_client_secret
spring.security.oauth2.client.registration.google.scope= email, profile
spring.security.oauth2.client.registration.google.redirect-uri= http://localhost:8080/login/oauth2/code/google
```

---

## 🛠️ Technologies Used

- **Spring Boot 2.4.1**
- **Spring Security** - JWT & OAuth2 authentication
- **Spring Data JPA** - Database operations
- **PostgreSQL** - Database
- **Maven** - Build tool
- **JWT (jjwt)** - Token generation

---

## 📝 Important Notes

1. **Email Format**: Registration requires valid email format (supports `.in`, `.com`, etc.)
2. **JWT Token Expiration**: Tokens expire after 12 hours - re-authenticate to get new token
3. **Task Status**: `PENDING` is computed dynamically based on `dueDate`
4. **OAuth2**: Requires browser - cannot test directly in Postman
5. **Authorization**: Users can only access their own data unless they're ADMIN
6. **Default Status**: New tasks automatically get `IN_PROGRESS` status

---

## 🚀 Quick Reference

### Authentication Flow:
1. Register → `/register` (email/password)
2. OR Login with OAuth2 → Browser → `/oauth2/authorization/google`
3. Authenticate → `/authenticate` → Get JWT token
4. Use token → Add `Authorization: Bearer <token>` header to all requests

### Common Status Codes:
- `200 OK` - Success
- `201 Created` - Resource created
- `400 Bad Request` - Invalid input
- `401 Unauthorized` - Missing/invalid JWT token
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `409 Conflict` - Email already exists

---

**Happy Coding! 🎉**
