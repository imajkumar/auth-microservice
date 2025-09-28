# Chakra ERP - Authentication Microservice

A comprehensive authentication microservice built with Spring Boot, providing secure user authentication, authorization, and session management for the Chakra ERP system.

## 📖 Documentation

- **[Front Page Documentation](index.html)** - Interactive API documentation with examples
- **[Markdown Documentation](FRONT_PAGE.md)** - Complete API reference in markdown format
- **[Docker Setup Guide](DOCKER_SETUP.md)** - Infrastructure setup and configuration

## 🚀 Features

### Core Authentication
- **User Registration** - Email, phone, and username-based registration
- **Multi-Method Login** - Username/email/phone + password authentication
- **Google OAuth2** - Social login integration
- **LDAP Support** - Enterprise directory integration (future)
- **Password Reset** - Secure password recovery via email
- **Email Verification** - Account activation system

### Security Features
- **JWT Tokens** - Secure access and refresh token management
- **4-Digit PIN System** - System lock/unlock functionality
- **Role-Based Access Control** - Granular permission management
- **Session Management** - Multi-device session tracking
- **Audit Logging** - Comprehensive security event tracking
- **Rate Limiting** - Brute force protection
- **Account Lockout** - Security breach protection

### Advanced Features
- **Remember Me** - Extended session functionality
- **Multi-Device Support** - Device-specific PINs and sessions
- **Security Monitoring** - Real-time threat detection
- **API Documentation** - Swagger/OpenAPI integration
- **Health Monitoring** - Service health checks
- **Caching** - Redis-based session caching

## 🏗️ Architecture

### Technology Stack
- **Java 21** - Modern Java features
- **Spring Boot 3.5.6** - Application framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence
- **PostgreSQL** - Primary database
- **Redis** - Caching and session storage
- **JWT** - Token-based authentication
- **Maven** - Dependency management

### Project Structure
```
src/
├── main/
│   ├── java/com/bellpatra/auth/
│   │   ├── controller/          # REST controllers
│   │   ├── dto/                 # Data transfer objects
│   │   ├── entity/              # JPA entities
│   │   ├── exception/           # Custom exceptions
│   │   ├── repository/          # Data access layer
│   │   ├── security/            # Security configuration
│   │   ├── service/             # Business logic
│   │   └── AuthApplication.java # Main application class
│   └── resources/
│       ├── application.properties # Configuration
│       └── static/
│           └── index.html       # Frontend interface
└── test/                        # Test classes
```

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Maven 3.6+
- PostgreSQL 12+
- Redis 6+

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd auth-service
   ```

2. **Configure the database**
   ```bash
   # Create PostgreSQL database
   createdb chakra_auth_db
   
   # Update application.properties with your database credentials
   ```

3. **Configure Redis**
   ```bash
   # Start Redis server
   redis-server
   ```

4. **Build and run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

5. **Access the application**
   - Frontend: http://localhost:8060
   - API Documentation: http://localhost:8060/swagger-ui.html
   - Health Check: http://localhost:8060/actuator/health

## 📚 API Documentation

### Authentication Endpoints

#### 1. User Registration
**Endpoint:** `POST /api/v1/auth/register`

**Request:**
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "SecurePass123!",
  "confirmPassword": "SecurePass123!",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "registrationMethod": "EMAIL",
  "acceptTerms": true,
  "acceptPrivacyPolicy": true,
  "marketingConsent": false,
  "preferredLanguage": "en",
  "timezone": "UTC",
  "device": {
    "deviceId": "550e8400-e29b-41d4-a716-446655440000",
    "deviceName": "Chrome Browser",
    "deviceType": "DESKTOP",
    "operatingSystem": "Windows 10",
    "browser": "Chrome",
    "ipAddress": "192.168.1.100",
    "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
  }
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 201,
  "message": "Registration successful. Please check your email for verification link.",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440001"
}
```

#### 2. User Login
**Endpoint:** `POST /api/v1/auth/login`

**Request:**
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "identifier": "john@example.com",
  "password": "SecurePass123!",
  "rememberMe": false,
  "deviceId": "550e8400-e29b-41d4-a716-446655440000",
  "deviceName": "Chrome Browser",
  "ipAddress": "192.168.1.100",
  "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36",
  "loginMethod": "EMAIL_PASSWORD",
  "captchaToken": "captcha-token-123"
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "refreshExpiresIn": 604800,
    "user": {
      "id": "550e8400-e29b-41d4-a716-446655440002",
      "username": "johndoe",
      "email": "john@example.com",
      "phone": "+1234567890",
      "firstName": "John",
      "lastName": "Doe",
      "fullName": "John Doe",
      "profilePictureUrl": null,
      "status": "ACTIVE",
      "emailVerified": true,
      "lastLoginAt": "2024-01-15T10:30:00",
      "preferences": {
        "language": "en",
        "timezone": "UTC",
        "theme": "light",
        "notifications": {
          "emailEnabled": true,
          "smsEnabled": false,
          "pushEnabled": true,
          "securityEnabled": true
        }
      }
    },
    "roles": ["USER"],
    "permissions": ["USER_READ", "USER_UPDATE", "PIN_CREATE", "PIN_VALIDATE"],
    "session": {
      "sessionId": "550e8400-e29b-41d4-a716-446655440003",
      "deviceId": "550e8400-e29b-41d4-a716-446655440000",
      "deviceName": "Chrome Browser",
      "ipAddress": "192.168.1.100",
      "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36",
      "createdAt": "2024-01-15T10:30:00",
      "expiresAt": "2024-01-16T10:30:00",
      "rememberMe": false,
      "timeoutMinutes": 480
    },
    "security": {
      "twoFactorEnabled": false,
      "pinEnabled": false,
      "linkedProviders": [],
      "lastPasswordChange": "2024-01-15T10:30:00",
      "securityScore": 85,
      "securityRecommendations": ["Add a phone number for better security"],
      "failedLoginAttempts": 0,
      "lockedUntil": null
    }
  },
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440004"
}
```

#### 3. Forgot Password
**Endpoint:** `POST /api/v1/auth/forgot-password`

**Request:**
```http
POST /api/v1/auth/forgot-password
Content-Type: application/json

{
  "email": "john@example.com",
  "resetMethod": "EMAIL",
  "captchaToken": "captcha-token-123",
  "device": {
    "deviceId": "550e8400-e29b-41d4-a716-446655440000",
    "deviceName": "Chrome Browser",
    "ipAddress": "192.168.1.100",
    "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
  }
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "If the account exists, a password reset link has been sent.",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440005"
}
```

#### 4. Reset Password
**Endpoint:** `POST /api/v1/auth/reset-password`

**Request:**
```http
POST /api/v1/auth/reset-password
Content-Type: application/json

{
  "resetToken": "550e8400-e29b-41d4-a716-446655440006",
  "newPassword": "NewSecurePass123!",
  "confirmPassword": "NewSecurePass123!",
  "captchaToken": "captcha-token-123",
  "device": {
    "deviceId": "550e8400-e29b-41d4-a716-446655440000",
    "deviceName": "Chrome Browser",
    "ipAddress": "192.168.1.100",
    "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
  }
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Password reset successful. Please login with your new password.",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440007"
}
```

#### 5. Refresh Token
**Endpoint:** `POST /api/v1/auth/refresh-token`

**Request:**
```http
POST /api/v1/auth/refresh-token
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Token refreshed successfully",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "refreshExpiresIn": 604800,
    "user": {
      "id": "550e8400-e29b-41d4-a716-446655440002",
      "username": "johndoe",
      "email": "john@example.com",
      "firstName": "John",
      "lastName": "Doe",
      "fullName": "John Doe"
    },
    "roles": ["USER"],
    "permissions": ["USER_READ", "USER_UPDATE", "PIN_CREATE", "PIN_VALIDATE"]
  },
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440008"
}
```

#### 6. User Logout
**Endpoint:** `POST /api/v1/auth/logout`

**Request:**
```http
POST /api/v1/auth/logout
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Logout successful",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440009"
}
```

#### 7. Email Verification
**Endpoint:** `GET /api/v1/auth/verify-email`

**Request:**
```http
GET /api/v1/auth/verify-email?token=550e8400-e29b-41d4-a716-446655440010
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Email verified successfully",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440011"
}
```

#### 8. Resend Email Verification
**Endpoint:** `POST /api/v1/auth/resend-verification`

**Request:**
```http
POST /api/v1/auth/resend-verification
Content-Type: application/json

{
  "email": "john@example.com"
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Verification email sent successfully",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440012"
}
```

#### 9. Change Password
**Endpoint:** `POST /api/v1/auth/change-password`

**Request:**
```http
POST /api/v1/auth/change-password
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "currentPassword": "CurrentPass123!",
  "newPassword": "NewSecurePass123!",
  "confirmPassword": "NewSecurePass123!"
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Password changed successfully",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440013"
}
```

#### 10. Get User Profile
**Endpoint:** `GET /api/v1/auth/profile`

**Request:**
```http
GET /api/v1/auth/profile
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Profile retrieved successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440002",
    "username": "johndoe",
    "email": "john@example.com",
    "phone": "+1234567890",
    "firstName": "John",
    "lastName": "Doe",
    "profilePictureUrl": null,
    "status": "ACTIVE",
    "emailVerified": true,
    "preferredLanguage": "en",
    "timezone": "UTC"
  },
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440014"
}
```

#### 11. Update User Profile
**Endpoint:** `PUT /api/v1/auth/profile`

**Request:**
```http
PUT /api/v1/auth/profile
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+1234567890",
  "profilePictureUrl": "https://example.com/profile.jpg",
  "preferredLanguage": "en",
  "timezone": "UTC"
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Profile updated successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440002",
    "username": "johndoe",
    "email": "john@example.com",
    "phone": "+1234567890",
    "firstName": "John",
    "lastName": "Doe",
    "profilePictureUrl": "https://example.com/profile.jpg",
    "status": "ACTIVE",
    "emailVerified": true,
    "preferredLanguage": "en",
    "timezone": "UTC"
  },
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440015"
}
```

#### 12. Get User Sessions
**Endpoint:** `GET /api/v1/auth/sessions`

**Request:**
```http
GET /api/v1/auth/sessions
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Sessions retrieved successfully",
  "data": {
    "sessions": [
      {
        "sessionId": "550e8400-e29b-41d4-a716-446655440003",
        "deviceId": "550e8400-e29b-41d4-a716-446655440000",
        "deviceName": "Chrome Browser",
        "ipAddress": "192.168.1.100",
        "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36",
        "createdAt": "2024-01-15T10:30:00",
        "lastUsedAt": "2024-01-15T11:30:00",
        "expiresAt": "2024-01-16T10:30:00",
        "active": true
      }
    ]
  },
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440016"
}
```

#### 13. Revoke Session
**Endpoint:** `DELETE /api/v1/auth/sessions/{sessionId}`

**Request:**
```http
DELETE /api/v1/auth/sessions/550e8400-e29b-41d4-a716-446655440003
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "Session revoked successfully",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440017"
}
```

#### 14. Revoke All Sessions
**Endpoint:** `DELETE /api/v1/auth/sessions`

**Request:**
```http
DELETE /api/v1/auth/sessions
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "All sessions revoked successfully",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440018"
}
```

### PIN Management Endpoints

#### 15. Create PIN
**Endpoint:** `POST /api/v1/pin/create`

**Request:**
```http
POST /api/v1/pin/create
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "pin": "1234",
  "operation": "CREATE",
  "device": {
    "deviceId": "550e8400-e29b-41d4-a716-446655440000",
    "deviceName": "Chrome Browser",
    "ipAddress": "192.168.1.100",
    "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
  }
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "PIN created successfully",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440019"
}
```

#### 16. Update PIN
**Endpoint:** `PUT /api/v1/pin/update`

**Request:**
```http
PUT /api/v1/pin/update
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "pin": "5678",
  "operation": "UPDATE",
  "device": {
    "deviceId": "550e8400-e29b-41d4-a716-446655440000",
    "deviceName": "Chrome Browser",
    "ipAddress": "192.168.1.100",
    "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
  }
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "PIN updated successfully",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440020"
}
```

#### 17. Validate PIN
**Endpoint:** `POST /api/v1/pin/validate`

**Request:**
```http
POST /api/v1/pin/validate
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "pin": "1234",
  "operation": "VALIDATE",
  "device": {
    "deviceId": "550e8400-e29b-41d4-a716-446655440000",
    "deviceName": "Chrome Browser",
    "ipAddress": "192.168.1.100",
    "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
  }
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "PIN validation successful",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440021"
}
```

#### 18. Delete PIN
**Endpoint:** `DELETE /api/v1/pin/delete`

**Request:**
```http
DELETE /api/v1/pin/delete
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "pin": "1234",
  "operation": "DELETE",
  "device": {
    "deviceId": "550e8400-e29b-41d4-a716-446655440000",
    "deviceName": "Chrome Browser",
    "ipAddress": "192.168.1.100",
    "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
  }
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "PIN deleted successfully",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440022"
}
```

#### 19. Unlock with PIN
**Endpoint:** `POST /api/v1/pin/unlock`

**Request:**
```http
POST /api/v1/pin/unlock
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
Content-Type: application/json

{
  "pin": "1234",
  "operation": "UNLOCK",
  "device": {
    "deviceId": "550e8400-e29b-41d4-a716-446655440000",
    "deviceName": "Chrome Browser",
    "ipAddress": "192.168.1.100",
    "userAgent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
  }
}
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "System unlocked successfully",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440023"
}
```

#### 20. Get PIN Status
**Endpoint:** `GET /api/v1/pin/status`

**Request:**
```http
GET /api/v1/pin/status
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "PIN status retrieved",
  "data": {
    "pinSet": true,
    "pinLocked": false,
    "pinExpired": false,
    "failedAttempts": 0,
    "maxFailedAttempts": 5,
    "lockedUntil": null,
    "lastUsedAt": "2024-01-15T10:30:00",
    "createdAt": "2024-01-15T09:30:00",
    "status": "ACTIVE"
  },
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440024"
}
```

#### 21. Reset PIN (Admin)
**Endpoint:** `POST /api/v1/pin/reset`

**Request:**
```http
POST /api/v1/pin/reset?userId=550e8400-e29b-41d4-a716-446655440002
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "PIN reset successfully",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440025"
}
```

#### 22. Unlock PIN (Admin)
**Endpoint:** `POST /api/v1/pin/unlock-admin`

**Request:**
```http
POST /api/v1/pin/unlock-admin?userId=550e8400-e29b-41d4-a716-446655440002
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "PIN unlocked successfully",
  "data": null,
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440026"
}
```

#### 23. Get PIN History
**Endpoint:** `GET /api/v1/pin/history`

**Request:**
```http
GET /api/v1/pin/history
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Response:**
```json
{
  "status": "SUCCESS",
  "statusCode": 200,
  "message": "PIN history retrieved",
  "data": {
    "history": [
      {
        "action": "PIN_CREATED",
        "deviceId": "550e8400-e29b-41d4-a716-446655440000",
        "deviceName": "Chrome Browser",
        "ipAddress": "192.168.1.100",
        "timestamp": "2024-01-15T09:30:00",
        "success": true
      },
      {
        "action": "PIN_VALIDATION_SUCCESS",
        "deviceId": "550e8400-e29b-41d4-a716-446655440000",
        "deviceName": "Chrome Browser",
        "ipAddress": "192.168.1.100",
        "timestamp": "2024-01-15T10:30:00",
        "success": true
      }
    ]
  },
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440027"
}
```

### Error Responses

#### Validation Error
```json
{
  "status": "VALIDATION_ERROR",
  "statusCode": 400,
  "message": "Validation failed",
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Validation failed",
    "fieldErrors": [
      {
        "field": "email",
        "rejectedValue": "invalid-email",
        "message": "Email should be valid",
        "code": "Email"
      }
    ]
  },
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440028"
}
```

#### Authentication Error
```json
{
  "status": "AUTHENTICATION_ERROR",
  "statusCode": 401,
  "message": "Invalid credentials",
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440029"
}
```

#### Authorization Error
```json
{
  "status": "AUTHORIZATION_ERROR",
  "statusCode": 403,
  "message": "Access denied",
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440030"
}
```

#### Not Found Error
```json
{
  "status": "NOT_FOUND",
  "statusCode": 404,
  "message": "User not found",
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440031"
}
```

#### Conflict Error
```json
{
  "status": "CONFLICT",
  "statusCode": 409,
  "message": "Email already exists",
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440032"
}
```

#### Internal Server Error
```json
{
  "status": "INTERNAL_ERROR",
  "statusCode": 500,
  "message": "An unexpected error occurred",
  "timestamp": "2024-01-15T10:30:00",
  "requestId": "req-550e8400-e29b-41d4-a716-446655440033"
}
```

## 🔧 Configuration

### Application Properties

```properties
# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/chakra_auth_db
spring.datasource.username=your_username
spring.datasource.password=your_password

# JWT Configuration
app.jwt.secret=your-secret-key
app.jwt.expiration=86400000
app.jwt.refresh-expiration=604800000

# Redis Configuration
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Email Configuration
spring.mail.host=smtp.gmail.com
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

### Environment Variables

```bash
export DB_URL=jdbc:postgresql://localhost:5432/chakra_auth_db
export DB_USERNAME=your_username
export DB_PASSWORD=your_password
export JWT_SECRET=your-secret-key
export REDIS_HOST=localhost
export REDIS_PORT=6379
```

## 🧪 Testing

### Run Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=AuthenticationServiceTest

# Run with coverage
mvn test jacoco:report
```

### Test Categories
- **Unit Tests** - Individual component testing
- **Integration Tests** - Service integration testing
- **Security Tests** - Authentication and authorization testing
- **Performance Tests** - Load and stress testing

## 🔒 Security

### Security Features
- **Password Hashing** - BCrypt with salt
- **JWT Security** - HMAC-SHA256 signing
- **CORS Protection** - Configurable cross-origin policies
- **CSRF Protection** - Token-based CSRF prevention
- **Rate Limiting** - Request throttling
- **Input Validation** - Comprehensive data validation
- **SQL Injection Prevention** - Parameterized queries
- **XSS Protection** - Output encoding

### Security Best Practices
- Use strong passwords (8+ characters, mixed case, numbers, symbols)
- Enable HTTPS in production
- Regularly rotate JWT secrets
- Monitor audit logs
- Implement proper error handling
- Use environment variables for secrets

## 📊 Monitoring

### Health Checks
- **Database Health** - Connection status
- **Redis Health** - Cache availability
- **Memory Usage** - JVM metrics
- **Disk Space** - Storage monitoring

### Metrics
- **Request Count** - API call statistics
- **Response Time** - Performance metrics
- **Error Rate** - Failure tracking
- **Active Sessions** - User activity

### Logging
- **Structured Logging** - JSON format
- **Log Levels** - Configurable verbosity
- **Audit Trail** - Security event tracking
- **Error Tracking** - Exception monitoring

## 🚀 Deployment

### Docker Deployment
```dockerfile
FROM openjdk:21-jdk-slim
COPY target/auth-service-*.jar app.jar
EXPOSE 8060
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Docker Compose
```yaml
version: '3.8'
services:
  auth-service:
    build: .
    ports:
      - "8060:8060"
    environment:
      - DB_URL=jdbc:postgresql://postgres:5432/chakra_auth_db
      - REDIS_HOST=redis
    depends_on:
      - postgres
      - redis
  
  postgres:
    image: postgres:15
    environment:
      POSTGRES_DB: chakra_auth_db
      POSTGRES_USER: auth_user
      POSTGRES_PASSWORD: secure_password
    volumes:
      - postgres_data:/var/lib/postgresql/data
  
  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"

volumes:
  postgres_data:
```

### Kubernetes Deployment
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: auth-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: auth-service
  template:
    metadata:
      labels:
        app: auth-service
    spec:
      containers:
      - name: auth-service
        image: chakra/auth-service:latest
        ports:
        - containerPort: 8060
        env:
        - name: DB_URL
          valueFrom:
            secretKeyRef:
              name: auth-secrets
              key: db-url
```

## 🤝 Contributing

### Development Setup
1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

### Code Standards
- Follow Java naming conventions
- Write comprehensive tests
- Document public APIs
- Use meaningful commit messages
- Follow security best practices

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

### Documentation
- [API Documentation](http://localhost:8060/swagger-ui.html)
- [Health Check](http://localhost:8060/actuator/health)
- [Metrics](http://localhost:8060/actuator/metrics)

### Contact
- **Email**: support@chakra-erp.com
- **Issues**: [GitHub Issues](https://github.com/chakra-erp/auth-service/issues)
- **Documentation**: [Wiki](https://github.com/chakra-erp/auth-service/wiki)

## 🔄 Changelog

### Version 1.0.0
- Initial release
- User registration and login
- JWT token management
- PIN system implementation
- Google OAuth2 integration
- Comprehensive security features
- API documentation
- Frontend interface

---

**Built with ❤️ by the Chakra ERP Team**
