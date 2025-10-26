# OWASP API Vulnerability Lab - Security Fixes

## Overview

This repository contains the security-hardened version of the OWASP API Vulnerability Lab. All OWASP API Security Top 10 vulnerabilities have been identified and fixed with comprehensive security controls.

## Security Fixes Summary

✅ **API1 - Broken Object Level Authorization**: Implemented ownership checks and proper authorization  
✅ **API2 - Broken Authentication**: Added BCrypt password hashing and rate limiting  
✅ **API3 - Excessive Data Exposure**: Created DTOs to control data exposure  
✅ **API4 - Unrestricted Resource Consumption**: Implemented rate limiting with Bucket4j  
✅ **API5 - Broken Function Level Authorization**: Added role-based access control  
✅ **API6 - Mass Assignment**: Created secure request DTOs preventing privilege escalation  
✅ **API7 - Security Misconfiguration**: Tightened security config and error handling  
✅ **API8 - Security Misconfiguration**: Hardened JWT implementation  
✅ **API9 - Improper Assets Management**: Secured error responses and logging  
✅ **API10 - Unsafe Consumption of APIs**: Added comprehensive input validation

## Prerequisites

- Java 17+
- Maven 3.6+
- Git

## Quick Start

### 1. Clone and Build

```bash
git clone <repository-url>
cd owasp-api-vuln-lab
mvn clean install
```

### 2. Run Application

```bash
mvn spring-boot:run
```

### 3. Environment Variables (Optional)

```bash
export JWT_SECRET="YourVeryStrongSecretKeyHere"
export JWT_TTL=3600
```

## API Endpoints

### Authentication

- `POST /api/auth/signup` - User registration with validation
- `POST /api/auth/login` - Secure authentication with rate limiting

### Users (Authenticated)

- `GET /api/users/{id}` - Get user (ownership check)
- `GET /api/users` - List users (admin only)
- `GET /api/users/search?q=query` - Search users (admin only)
- `POST /api/users` - Create user (mass assignment protected)
- `DELETE /api/users/{id}` - Delete user (admin only)

### Accounts (Authenticated)

- `GET /api/accounts/mine` - Get own accounts
- `GET /api/accounts/{id}/balance` - Get account balance (ownership check)
- `POST /api/accounts/{id}/transfer` - Transfer funds (rate limited, validated)

## Testing

### Run All Tests

```bash
mvn test
```

### Run Security Tests

```bash
mvn test -Dtest=SecurityFixesIntegrationTest
```

### Manual Testing

#### 1. Test User Registration

```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "securepass123",
    "email": "test@example.com"
  }'
```

#### 2. Test Authentication

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "alice123"
  }'
```

#### 3. Test Protected Endpoint

```bash
curl -X GET http://localhost:8080/api/accounts/mine \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### 4. Test Rate Limiting

Make 6+ rapid requests to `/api/auth/login` with wrong credentials to trigger rate limiting.

## Security Features

### 🔐 Authentication & Authorization

- BCrypt password hashing
- JWT with strong secrets and short TTL
- Ownership-based access control
- Role-based function authorization
- Rate limiting on sensitive endpoints

### 🛡️ Data Protection

- DTO layer preventing data exposure
- Input validation and sanitization
- Mass assignment protection
- Secure error handling

### 📊 Monitoring & Logging

- Error ID tracking
- Comprehensive security logging
- Rate limiting metrics
- Authentication attempt monitoring

## Default Users

After startup, the following users are available:

- **alice** / alice123 (USER role)
- **bob** / bob123 (ADMIN role)

## Rate Limits

- **Login attempts**: 5 per minute per IP
- **Transfer operations**: 10 per minute per user
- **General API calls**: 100 per minute per user

## Development Notes

### Project Structure

```
src/main/java/edu/nu/owaspapivulnlab/
├── config/          # Security configuration
├── dto/             # Data Transfer Objects
├── model/           # Entity classes
├── repo/            # Repository interfaces
├── service/         # Business logic with security
└── web/             # REST controllers
```

### Key Security Classes

- `SecurityConfig`: Spring Security configuration
- `RateLimitingService`: API rate limiting
- `UserService`: User management with security
- `AccountService`: Account operations with ownership checks
- `GlobalErrorHandler`: Secure error handling

## Production Deployment

### Environment Variables

```bash
JWT_SECRET=your-256-bit-secret-key
JWT_TTL=3600
SPRING_PROFILES_ACTIVE=prod
```

### Security Checklist

- [ ] Set strong JWT secret in environment
- [ ] Enable HTTPS/TLS
- [ ] Configure proper CORS settings
- [ ] Set up external rate limiting (Redis)
- [ ] Enable security logging
- [ ] Regular dependency updates
- [ ] API documentation with security notes

## Vulnerability Report

See `SECURITY_FIXES_REPORT.md` for detailed vulnerability analysis and fix documentation.

## Contributing

When contributing to this project:

1. Maintain security-first approach
2. Add tests for security controls
3. Update documentation for security changes
4. Follow secure coding practices
5. Validate all inputs and outputs

## License

This project is for educational purposes to demonstrate API security vulnerabilities and fixes.

---

**⚠️ Security Notice**: This application has been hardened against OWASP API Top 10 vulnerabilities. However, regular security assessments and updates are recommended for production use.
