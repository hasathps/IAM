# IAM Backend

Spring Boot backend for the Identity and Access Management system.

## Features

- 🔐 JWT Authentication
- 🔒 Spring Security
- 📦 MongoDB Integration
- 🎯 Role-Based Access Control
- ✅ Input Validation
- 🔄 Auto-reload with DevTools

## Tech Stack

- Spring Boot 3
- Spring Security
- Spring Data MongoDB
- JWT (jsonwebtoken)
- Lombok
- Maven

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.6+
- MongoDB (via Docker or local installation)

### Setup

1. Start MongoDB:
```bash
# From project root
docker-compose up -d
```

2. Build the project:
```bash
cd backend
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

## Project Structure

```
backend/
├── src/main/java/com/iam/
│   ├── config/           # Configuration classes
│   │   └── SecurityConfig.java
│   ├── controller/       # REST Controllers
│   │   ├── AuthController.java
│   │   └── TestController.java
│   ├── dto/              # Data Transfer Objects
│   │   ├── LoginRequest.java
│   │   ├── SignupRequest.java
│   │   ├── JwtResponse.java
│   │   └── MessageResponse.java
│   ├── model/            # Domain models
│   │   ├── User.java
│   │   └── Role.java
│   ├── repository/       # MongoDB repositories
│   │   └── UserRepository.java
│   ├── security/         # Security components
│   │   ├── JwtUtils.java
│   │   ├── UserDetailsImpl.java
│   │   ├── UserDetailsServiceImpl.java
│   │   ├── AuthTokenFilter.java
│   │   └── AuthEntryPointJwt.java
│   ├── service/          # Business logic
│   │   └── AuthService.java
│   └── IamApplication.java
└── src/main/resources/
    └── application.properties
```

## API Endpoints

### Public Endpoints

#### Register
```http
POST /api/auth/signup
Content-Type: application/json

{
  "username": "john",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "john",
  "password": "password123"
}
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "type": "Bearer",
  "id": "507f1f77bcf86cd799439011",
  "username": "john",
  "email": "john@example.com",
  "roles": ["ROLE_USER"]
}
```

### Protected Endpoints

#### User Board
```http
GET /api/test/user
Authorization: Bearer <token>
```

#### Moderator Board
```http
GET /api/test/mod
Authorization: Bearer <token>
```
Requires `ROLE_MODERATOR`

#### Admin Board
```http
GET /api/test/admin
Authorization: Bearer <token>
```
Requires `ROLE_ADMIN`

## Configuration

Edit `src/main/resources/application.properties`:

```properties
# MongoDB
spring.data.mongodb.uri=mongodb://admin:admin123@localhost:27017/iam_db?authSource=admin

# JWT
jwt.secret=your-secret-key
jwt.expiration=86400000

# CORS
cors.allowed.origins=http://localhost:3000
```

## Database

MongoDB collections:
- `users` - User accounts with roles

User schema:
```json
{
  "_id": "ObjectId",
  "username": "string",
  "email": "string",
  "password": "bcrypt_hash",
  "firstName": "string",
  "lastName": "string",
  "roles": ["ROLE_USER", "ROLE_ADMIN"],
  "enabled": true,
  "createdAt": "datetime",
  "updatedAt": "datetime"
}
```

## Roles

- `ROLE_USER` - Basic user access
- `ROLE_MODERATOR` - Moderator privileges
- `ROLE_ADMIN` - Full administrative access

## Testing

Run tests:
```bash
mvn test
```

## Building for Production

```bash
mvn clean package
java -jar target/iam-backend-1.0.0.jar
```

