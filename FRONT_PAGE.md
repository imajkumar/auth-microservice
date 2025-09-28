# 🔐 Authentication Service - API Documentation

<div style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 20px; border-radius: 10px; margin-bottom: 20px; color: white;">
  <h1 style="margin: 0; display: flex; align-items: center; gap: 10px;">
    <span style="font-size: 2em;">🔐</span>
    <span>Authentication Service</span>
  </h1>
  <p style="margin: 10px 0 0 0; opacity: 0.9;">API Endpoints Documentation</p>
</div>

## 📋 Service Information

<div style="background: #f8f9fa; border-left: 4px solid #28a745; padding: 20px; margin-bottom: 20px; border-radius: 5px;">
  <h3 style="margin-top: 0; color: #28a745;">Service Details</h3>
  <ul style="list-style: none; padding: 0;">
    <li><strong>Service Name:</strong> Authentication Service</li>
    <li><strong>Port:</strong> 8061</li>
    <li><strong>Base URL:</strong> <code>http://localhost:8061</code></li>
    <li><strong>Context Path:</strong> <code>/api/v1</code></li>
    <li><strong>Description:</strong> Handles user authentication, registration, password management, JWT tokens, and PIN-based security</li>
    <li><strong>Features:</strong> JWT Authentication, OAuth2 (Google), PIN Security, Email Verification, Password Reset, Remember Me</li>
  </ul>
</div>

---

## 🔑 Authentication Endpoints

### 1. POST /api/v1/auth/register
**Description:** Register a new user account

**Request Example:**
```bash
curl -X POST http://localhost:8061/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "SecurePass123!",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "+1234567890",
    "rememberMe": true
  }'
```

**Request Body:**
```json
{
  "username": "string (required, 3-50 chars)",
  "email": "string (required, valid email)",
  "password": "string (required, min 8 chars)",
  "firstName": "string (required, 2-50 chars)",
  "lastName": "string (required, 2-50 chars)",
  "phone": "string (optional, valid phone)",
  "rememberMe": "boolean (optional, default: false)"
}
```

**Response Codes:**
- `201 - Success` - User registered successfully
- `400 - Bad Request` - Invalid input data
- `409 - Conflict` - Username or email already exists
- `500 - Server Error` - Internal server error

---

### 2. POST /api/v1/auth/login
**Description:** Authenticate user and return JWT tokens

**Request Example:**
```bash
curl -X POST http://localhost:8061/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "john@example.com",
    "password": "SecurePass123!",
    "rememberMe": true,
    "device": {
      "ipAddress": "192.168.1.100",
      "userAgent": "Mozilla/5.0..."
    }
  }'
```

**Request Body:**
```json
{
  "identifier": "string (required, email/username/phone)",
  "password": "string (required)",
  "rememberMe": "boolean (optional, default: false)",
  "device": {
    "ipAddress": "string (optional)",
    "userAgent": "string (optional)"
  }
}
```

**Response Example:**
```json
{
  "status": "SUCCESS",
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "refreshExpiresIn": 604800,
    "user": {
      "id": "123e4567-e89b-12d3-a456-426614174000",
      "username": "john_doe",
      "email": "john@example.com",
      "firstName": "John",
      "lastName": "Doe",
      "status": "ACTIVE",
      "lastLogin": "2024-01-15T10:30:00Z"
    },
    "role": "USER",
    "session": {
      "sessionId": "123e4567-e89b-12d3-a456-426614174001",
      "deviceId": "device_123",
      "ipAddress": "192.168.1.100",
      "userAgent": "Mozilla/5.0...",
      "loginTime": "2024-01-15T10:30:00Z",
      "rememberMe": true,
      "status": "ACTIVE"
    }
  }
}
```

**Response Codes:**
- `200 - Success` - Login successful
- `401 - Unauthorized` - Invalid credentials
- `423 - Locked` - Account locked
- `429 - Too Many Requests` - Rate limit exceeded
- `500 - Server Error` - Internal server error

---

### 3. POST /api/v1/auth/refresh
**Description:** Refresh access token using refresh token

**Request Example:**
```bash
curl -X POST http://localhost:8061/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }'
```

**Request Body:**
```json
{
  "refreshToken": "string (required)"
}
```

**Response Codes:**
- `200 - Success` - Token refreshed successfully
- `401 - Unauthorized` - Invalid refresh token
- `500 - Server Error` - Internal server error

---

### 4. POST /api/v1/auth/logout
**Description:** Logout user and invalidate tokens

**Request Example:**
```bash
curl -X POST http://localhost:8061/api/v1/auth/logout \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }'
```

**Headers:**
- `Authorization: Bearer <access_token>` (required)

**Request Body:**
```json
{
  "refreshToken": "string (optional)"
}
```

**Response Codes:**
- `200 - Success` - Logout successful
- `401 - Unauthorized` - Invalid token
- `500 - Server Error` - Internal server error

---

## 🔒 Password Management

### 5. POST /api/v1/auth/forgot-password
**Description:** Request password reset email

**Request Example:**
```bash
curl -X POST http://localhost:8061/api/v1/auth/forgot-password \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com"
  }'
```

**Request Body:**
```json
{
  "email": "string (required, valid email)"
}
```

**Response Codes:**
- `200 - Success` - Reset email sent
- `404 - Not Found` - Email not found
- `429 - Too Many Requests` - Rate limit exceeded
- `500 - Server Error` - Internal server error

---

### 6. POST /api/v1/auth/reset-password
**Description:** Reset password using reset token

**Request Example:**
```bash
curl -X POST http://localhost:8061/api/v1/auth/reset-password \
  -H "Content-Type: application/json" \
  -d '{
    "token": "reset_token_123",
    "newPassword": "NewSecurePass123!"
  }'
```

**Request Body:**
```json
{
  "token": "string (required, reset token)",
  "newPassword": "string (required, min 8 chars)"
}
```

**Response Codes:**
- `200 - Success` - Password reset successful
- `400 - Bad Request` - Invalid token or password
- `410 - Gone` - Token expired
- `500 - Server Error` - Internal server error

---

### 7. POST /api/v1/auth/change-password
**Description:** Change password for authenticated user

**Request Example:**
```bash
curl -X POST http://localhost:8061/api/v1/auth/change-password \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "currentPassword": "OldPass123!",
    "newPassword": "NewSecurePass123!"
  }'
```

**Headers:**
- `Authorization: Bearer <access_token>` (required)

**Request Body:**
```json
{
  "currentPassword": "string (required)",
  "newPassword": "string (required, min 8 chars)"
}
```

**Response Codes:**
- `200 - Success` - Password changed successfully
- `400 - Bad Request` - Invalid current password
- `401 - Unauthorized` - Invalid token
- `500 - Server Error` - Internal server error

---

## 📱 PIN Management

### 8. POST /api/v1/pin/set
**Description:** Set or update user PIN

**Request Example:**
```bash
curl -X POST http://localhost:8061/api/v1/pin/set \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "pin": "1234",
    "confirmPin": "1234"
  }'
```

**Headers:**
- `Authorization: Bearer <access_token>` (required)

**Request Body:**
```json
{
  "pin": "string (required, 4 digits)",
  "confirmPin": "string (required, must match pin)"
}
```

**Response Codes:**
- `200 - Success` - PIN set successfully
- `400 - Bad Request` - Invalid PIN format
- `401 - Unauthorized` - Invalid token
- `500 - Server Error` - Internal server error

---

### 9. POST /api/v1/pin/verify
**Description:** Verify user PIN

**Request Example:**
```bash
curl -X POST http://localhost:8061/api/v1/pin/verify \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "pin": "1234"
  }'
```

**Headers:**
- `Authorization: Bearer <access_token>` (required)

**Request Body:**
```json
{
  "pin": "string (required, 4 digits)"
}
```

**Response Codes:**
- `200 - Success` - PIN verified successfully
- `400 - Bad Request` - Invalid PIN
- `401 - Unauthorized` - Invalid token
- `423 - Locked` - Too many failed attempts
- `500 - Server Error` - Internal server error

---

### 10. POST /api/v1/pin/unlock
**Description:** Unlock PIN after failed attempts

**Request Example:**
```bash
curl -X POST http://localhost:8061/api/v1/pin/unlock \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "pin": "1234"
  }'
```

**Headers:**
- `Authorization: Bearer <access_token>` (required)

**Request Body:**
```json
{
  "pin": "string (required, 4 digits)"
}
```

**Response Codes:**
- `200 - Success` - PIN unlocked successfully
- `400 - Bad Request` - Invalid PIN
- `401 - Unauthorized` - Invalid token
- `500 - Server Error` - Internal server error

---

## 🔐 OAuth2 Integration

### 11. GET /api/v1/auth/oauth2/authorization/google
**Description:** Initiate Google OAuth2 login

**Request Example:**
```bash
curl -X GET "http://localhost:8061/api/v1/auth/oauth2/authorization/google"
```

**Response:**
- `302 - Redirect` - Redirects to Google OAuth2 consent screen

---

### 12. GET /api/v1/auth/oauth2/callback/google
**Description:** Handle Google OAuth2 callback

**Query Parameters:**
- `code` - Authorization code from Google
- `state` - State parameter for security

**Response:**
- `302 - Redirect` - Redirects to frontend with tokens
- `400 - Bad Request` - Invalid authorization code
- `500 - Server Error` - Internal server error

---

## 📊 User Profile Management

### 13. GET /api/v1/auth/profile
**Description:** Get current user profile

**Request Example:**
```bash
curl -X GET http://localhost:8061/api/v1/auth/profile \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

**Headers:**
- `Authorization: Bearer <access_token>` (required)

**Response Codes:**
- `200 - Success` - Profile retrieved successfully
- `401 - Unauthorized` - Invalid token
- `500 - Server Error` - Internal server error

---

### 14. PUT /api/v1/auth/profile
**Description:** Update user profile

**Request Example:**
```bash
curl -X PUT http://localhost:8061/api/v1/auth/profile \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "phone": "+1234567890"
  }'
```

**Headers:**
- `Authorization: Bearer <access_token>` (required)

**Request Body:**
```json
{
  "firstName": "string (optional, 2-50 chars)",
  "lastName": "string (optional, 2-50 chars)",
  "phone": "string (optional, valid phone)"
}
```

**Response Codes:**
- `200 - Success` - Profile updated successfully
- `400 - Bad Request` - Invalid input data
- `401 - Unauthorized` - Invalid token
- `500 - Server Error` - Internal server error

---

## 🔍 System Information

### 15. GET /api/v1/health
**Description:** Check service health status

**Request Example:**
```bash
curl -X GET http://localhost:8061/api/v1/health
```

**Response Example:**
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "validationQuery": "isValid()"
      }
    },
    "redis": {
      "status": "UP"
    },
    "kafka": {
      "status": "UP"
    }
  }
}
```

**Response Codes:**
- `200 - Success` - Service is healthy
- `503 - Service Unavailable` - Service is down

---

## 📚 API Documentation

### Swagger UI
- **URL:** `http://localhost:8061/api/v1/swagger-ui.html`
- **Description:** Interactive API documentation and testing interface

### OpenAPI Specification
- **URL:** `http://localhost:8061/api/v1/api-docs`
- **Description:** OpenAPI 3.0 specification in JSON format

---

## 🔧 Configuration

### Environment Variables
```bash
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/chakra_erp
SPRING_DATASOURCE_USERNAME=chakra_user
SPRING_DATASOURCE_PASSWORD=chakra_secure_password_123

# Redis
SPRING_DATA_REDIS_HOST=localhost
SPRING_DATA_REDIS_PORT=6379
SPRING_DATA_REDIS_PASSWORD=chakra_redis_password_123

# Kafka
SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# JWT
APP_JWT_SECRET=your-secret-key
APP_JWT_EXPIRATION=86400000
APP_JWT_REFRESH_EXPIRATION=604800000
```

---

## 🚀 Quick Start

1. **Start the service:**
   ```bash
   mvn spring-boot:run
   ```

2. **Test registration:**
   ```bash
   curl -X POST http://localhost:8061/api/v1/auth/register \
     -H "Content-Type: application/json" \
     -d '{"username":"testuser","email":"test@example.com","password":"password123","firstName":"Test","lastName":"User"}'
   ```

3. **Test login:**
   ```bash
   curl -X POST http://localhost:8061/api/v1/auth/login \
     -H "Content-Type: application/json" \
     -d '{"identifier":"test@example.com","password":"password123"}'
   ```

---

## 📞 Support

For technical support or questions about the Authentication Service, please contact the development team or refer to the internal documentation.

---

<div style="text-align: center; margin-top: 40px; padding: 20px; background: #f8f9fa; border-radius: 10px;">
  <p style="margin: 0; color: #6c757d;">
    <strong>Chakra ERP Authentication Service</strong> | Version 1.0 | © 2024
  </p>
</div>
