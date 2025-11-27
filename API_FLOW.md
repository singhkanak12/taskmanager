# Quick API Flow Guide

## 🔵 Normal User Flow

### Step 1: Sign Up (Register)
```
POST http://localhost:8080/register
Content-Type: application/json

Body (JSON):
{
  "email": "user@example.com",
  "password": "password123",
  "name": "John Doe"
}

Response: Save userId from response
```

### Step 2: Login (Get JWT Token)
```
POST http://localhost:8080/authenticate
Content-Type: application/json

Body (JSON):
{
  "email": "user@example.com",
  "password": "password123"
}

Response: Save jwtToken from response
```

### Step 3: Create Task
```
POST http://localhost:8080/todos
Authorization: Bearer <jwt_token>
Content-Type: application/json

Body (JSON):
{
  "task": "Complete project",
  "dueDate": "2024-12-31T23:59:59"
}

Response: Save task id from response
```

### Step 4: Fetch My Tasks
```
GET http://localhost:8080/todos/user/{your_user_id}
Authorization: Bearer <jwt_token>

Example:
GET http://localhost:8080/todos/user/1
```

### Step 5: Fetch Tasks by Status
```
GET http://localhost:8080/todos/user/{your_user_id}/{status}
Authorization: Bearer <jwt_token>

Status values: PENDING, IN_PROGRESS, DONE

Example:
GET http://localhost:8080/todos/user/1/IN_PROGRESS
```

### Step 6: Update Task Status
```
PUT http://localhost:8080/todos/{task_id}
Authorization: Bearer <jwt_token>
Content-Type: application/json

Body (JSON):
{
  "task": "Complete project",
  "status": "DONE",
  "dueDate": "2024-12-31T23:59:59",
  "author": {
    "id": {your_user_id}
  }
}
```

### Step 7: Get Single Task
```
GET http://localhost:8080/todos/{task_id}
Authorization: Bearer <jwt_token>
```

### Step 8: Delete Task
```
DELETE http://localhost:8080/todos/{task_id}
Authorization: Bearer <jwt_token>
```

---

## 👑 Admin Flow

### Step 1: Sign Up with Admin Email
**Important:** Use an email ending with `@admin.in` or `@admin.com` to automatically get ADMIN role.

```
POST http://localhost:8080/register
Content-Type: application/json

Body (JSON):
{
  "email": "admin@admin.in",
  "password": "admin123",
  "name": "Admin User"
}
```

**Note:** Emails ending with `@admin.in` or `@admin.com` are automatically assigned `ROLE_ADMIN` role. All other emails get `ROLE_USER` role.

### Step 2: Login (Get Admin JWT Token)
```
POST http://localhost:8080/authenticate
Content-Type: application/json

Body (JSON):
{
  "email": "admin@admin.in",
  "password": "admin123"
}
```

**Response:** Save jwtToken from response (this will be an admin token)

### Step 3: Get ALL Tasks (All Users) - Admin Only
```
GET http://localhost:8080/todos
Authorization: Bearer <admin_jwt_token>
```

### Step 4: Get Tasks for Any User - Admin Only
```
GET http://localhost:8080/todos/user/{any_user_id}
Authorization: Bearer <admin_jwt_token>
```

### Step 5: Get Tasks by Status for Any User - Admin Only
```
GET http://localhost:8080/todos/user/{any_user_id}/{status}
Authorization: Bearer <admin_jwt_token>
```

### Step 6: Get All Users - Admin Only
```
GET http://localhost:8080/users
Authorization: Bearer <admin_jwt_token>
```

### Step 7: Update Any Task - Admin Only
```
PUT http://localhost:8080/todos/{any_task_id}
Authorization: Bearer <admin_jwt_token>
Content-Type: application/json

Body (JSON):
{
  "task": "Updated task",
  "status": "DONE",
  "dueDate": "2024-12-31T23:59:59",
  "author": {
    "id": {any_user_id}
  }
}
```

### Step 8: Delete Any Task - Admin Only
```
DELETE http://localhost:8080/todos/{any_task_id}
Authorization: Bearer <admin_jwt_token>
```

### Step 9: Admin Endpoint
```
GET http://localhost:8080/admin
Authorization: Bearer <admin_jwt_token>
```

---

## 🔐 OAuth2 Login (Alternative to Email/Password)

### Step 1: Get Google OAuth Credentials
- Go to: https://console.cloud.google.com/apis/credentials
- Create OAuth 2.0 Client ID
- Set redirect URI: `http://localhost:8080/login/oauth2/code/google`
- Add credentials to `application.properties`

### Step 2: Login with Google (Browser Only)
```
Open Browser:
http://localhost:8080/oauth2/authorization/google

After authorization, you'll get JSON:
{
  "jwtToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### Step 3: Use Token (Same as Email/Password flow)
- Copy jwtToken from browser
- Use in Postman: `Authorization: Bearer <jwt_token>`
- Continue with Step 3 onwards from Normal User Flow

---

## 📋 Quick Reference

| Action | Method | Endpoint | Auth Required |
|--------|--------|----------|---------------|
| Register | POST | `/register` | No |
| Login | POST | `/authenticate` | No |
| OAuth2 Login | GET | `/oauth2/authorization/google` | No (Browser) |
| Create Task | POST | `/todos` | Yes |
| Get My Tasks | GET | `/todos/user/{user_id}` | Yes |
| Get Tasks by Status | GET | `/todos/user/{user_id}/{status}` | Yes |
| Get All Tasks | GET | `/todos` | Yes (Admin) |
| Get Single Task | GET | `/todos/{id}` | Yes |
| Update Task | PUT | `/todos/{id}` | Yes |
| Delete Task | DELETE | `/todos/{id}` | Yes |
| Get All Users | GET | `/users` | Yes |
| Admin Endpoint | GET | `/admin` | Yes (Admin) |

---

## ⚠️ Important Notes

1. **JWT Token expires in 12 hours** - Re-authenticate if expired
2. **Users can only access their own tasks** - Admin can access all
3. **Status values:** `PENDING`, `IN_PROGRESS`, `DONE`
4. **Default status on creation:** `IN_PROGRESS`
5. **Admin role:** Automatically assigned if email ends with `@admin.in` or `@admin.com` during registration

