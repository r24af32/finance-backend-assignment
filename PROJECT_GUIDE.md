# Finance Dashboard API Guide

This document explains the project in simple terms so you can understand what it does, why it exists, how the code is organized, and how to test it.

## 1. What This Project Is

This project is a backend REST API for a finance dashboard.

Its job is to store and manage financial records such as income and expenses, keep users separate from each other, and show summary information like total income, total expense, and net balance.

Think of it as the server side of a personal finance or company finance app. The frontend or Postman sends requests to this backend, and the backend reads/writes data in the database.

## 2. Why We Built It

The project demonstrates common backend concepts used in real applications:

- User registration and login
- JWT token-based authentication
- Role-based access control
- CRUD operations for data
- Database persistence with MySQL
- Validation and error handling
- Dashboard analytics from stored records

It is not just about storing data. It also shows how to protect data so different users see only what they are allowed to see.

## 3. Main Features

### Authentication

- Register a new user
- Login with username and password
- Receive a JWT token after login
- Use that token in later requests

### Authorization

The app uses roles:

- VIEWER: can view data
- ANALYST: can view and create/update records
- ADMIN: full access, including user management

Important: if you log in as VIEWER, you cannot create financial records. That is why you may get blocked when trying to insert a record.

### Financial Records

- Create a record
- Read records
- Update a record
- Delete a record using soft delete
- Filter by type, category, and date range
- Search records

### Dashboard Summary

- Total income
- Total expense
- Net balance
- Category totals
- Recent activity

### Quality and Safety

- Input validation
- Centralized error handling
- Soft delete instead of hard delete
- JPA entities for database mapping
- Swagger/OpenAPI documentation

## 4. High-Level Request Flow

When you use the API, the flow is usually:

1. Send a request to register or login.
2. Login returns a JWT token.
3. Send the token in the Authorization header.
4. The security filter checks the token.
5. The controller receives the request.
6. The service layer performs the business logic.
7. The repository layer reads or writes the database.
8. A response is returned to Postman or the frontend.

## 5. Folder and File Guide

This is the most important section if you want to understand why each file exists.

### Root files

- [pom.xml](pom.xml): Maven configuration. It lists dependencies such as Spring Boot, JPA, Security, JWT, MySQL, Swagger, and testing tools.
- [README.md](README.md): Main project overview.
- [QUICK_START.md](QUICK_START.md): Short guide to build and test quickly.
- [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md): Feature checklist and implementation summary.
- [docker-compose.yml](docker-compose.yml): Starts MySQL and the app with Docker.
- [Dockerfile](Dockerfile): Builds the app into a Docker image.
- [Finance_Dashboard_API.postman_collection.json](Finance_Dashboard_API.postman_collection.json): Prebuilt Postman requests for testing.

### Main application

- [src/main/java/com/finance/FinanceDashboardApplication.java](src/main/java/com/finance/FinanceDashboardApplication.java): The Spring Boot entry point.

### Controllers

Controllers expose HTTP endpoints.

- [AuthController.java](src/main/java/com/finance/controller/AuthController.java): Handles register and login.
- [FinancialRecordController.java](src/main/java/com/finance/controller/FinancialRecordController.java): Handles record CRUD and dashboard APIs.
- [UserController.java](src/main/java/com/finance/controller/UserController.java): Handles user profile and admin user management.

Why controllers matter: Postman and frontend apps call these endpoints. Controllers are the API entry points.

### Services

Services contain business logic.

- [AuthService.java](src/main/java/com/finance/service/AuthService.java): Registration, login, password encoding, token response.
- [UserService.java](src/main/java/com/finance/service/UserService.java): Current user lookup, role changes, status changes, access checks.
- [FinancialRecordService.java](src/main/java/com/finance/service/FinancialRecordService.java): Create/update/delete/search records and build dashboard summary.

Why services matter: they keep business rules out of the controller so code stays organized and testable.

### Entities

Entities map Java objects to database tables.

- [User.java](src/main/java/com/finance/entity/User.java): User table.
- [Role.java](src/main/java/com/finance/entity/Role.java): Role table and role enum.
- [FinancialRecord.java](src/main/java/com/finance/entity/FinancialRecord.java): Financial record table.
- [UserStatus.java](src/main/java/com/finance/entity/UserStatus.java): User status values like ACTIVE or INACTIVE.

Why entities matter: JPA uses them to read/write rows in MySQL.

### Repositories

Repositories talk to the database.

- [UserRepository.java](src/main/java/com/finance/repository/UserRepository.java): Finds users by username, email, status, and custom conditions.
- [RoleRepository.java](src/main/java/com/finance/repository/RoleRepository.java): Finds roles by name.
- [FinancialRecordRepository.java](src/main/java/com/finance/repository/FinancialRecordRepository.java): Reads records using filters and analytics queries.

Why repositories matter: they remove raw SQL from service code and let Spring Data JPA generate much of the database logic.

### DTOs

DTO means Data Transfer Object. These classes are used to send data in requests and responses.

- [LoginRequest.java](src/main/java/com/finance/dto/LoginRequest.java): Login input.
- [LoginResponse.java](src/main/java/com/finance/dto/LoginResponse.java): Login/register output.
- [UserRegisterRequest.java](src/main/java/com/finance/dto/UserRegisterRequest.java): Register input.
- [UserResponse.java](src/main/java/com/finance/dto/UserResponse.java): Safe user output.
- [FinancialRecordRequest.java](src/main/java/com/finance/dto/FinancialRecordRequest.java): Create/update record input.
- [FinancialRecordResponse.java](src/main/java/com/finance/dto/FinancialRecordResponse.java): Record output.
- [DashboardResponse.java](src/main/java/com/finance/dto/DashboardResponse.java): Dashboard summary output.
- [RoleUpdateRequest.java](src/main/java/com/finance/dto/RoleUpdateRequest.java): Admin role update input.
- [ErrorResponse.java](src/main/java/com/finance/dto/ErrorResponse.java): Standard error output.

Why DTOs matter: they keep API payloads separate from database entities and avoid exposing sensitive fields accidentally.

### Security

- [JwtTokenProvider.java](src/main/java/com/finance/security/JwtTokenProvider.java): Creates and validates JWT tokens.
- [JwtAuthenticationFilter.java](src/main/java/com/finance/security/JwtAuthenticationFilter.java): Reads the token from the request and sets authentication.
- [CustomUserDetails.java](src/main/java/com/finance/security/CustomUserDetails.java): Adapts your User entity for Spring Security.
- [CustomUserDetailsService.java](src/main/java/com/finance/security/CustomUserDetailsService.java): Loads a user by username for authentication.

Why security files matter: they protect endpoints and make sure only valid users with the right roles can access protected APIs.

### Configuration

- [SecurityConfiguration.java](src/main/java/com/finance/config/SecurityConfiguration.java): Security rules, stateless session setup, and filter chain.
- [OpenApiConfiguration.java](src/main/java/com/finance/config/OpenApiConfiguration.java): Swagger/OpenAPI configuration.
- [DataInitializer.java](src/main/java/com/finance/config/DataInitializer.java): Creates default roles at startup if they are missing.

Why config files matter: they tell Spring Boot how to behave when the application starts.

### Exception handling

- [GlobalExceptionHandler.java](src/main/java/com/finance/exception/GlobalExceptionHandler.java): Converts exceptions into clean API responses.
- [ResourceNotFoundException.java](src/main/java/com/finance/exception/ResourceNotFoundException.java): Used when a record/user does not exist.
- [UnauthorizedException.java](src/main/java/com/finance/exception/UnauthorizedException.java): Used when a user is not allowed to do something.
- [InvalidCredentialsException.java](src/main/java/com/finance/exception/InvalidCredentialsException.java): Used for login failures.

Why exception files matter: they stop the API from returning random stack traces and make errors easier to understand.

### Resources and tests

- [src/main/resources/application.properties](src/main/resources/application.properties): Main runtime configuration.
- [src/test/java/com/finance/service/FinancialRecordServiceTest.java](src/test/java/com/finance/service/FinancialRecordServiceTest.java): Unit tests for the record service.

## 6. Core Technical Concepts Explained Simply

### Spring Boot

Spring Boot is the framework that runs the application and wires all the components together automatically.

### REST API

The app exposes URLs like `/api/auth/login` and `/api/records`. These URLs accept HTTP methods such as GET, POST, PUT, and DELETE.

### JWT

JWT is a token that proves a user is logged in. After login, you copy the token into the Authorization header:

`Authorization: Bearer <token>`

### JPA / Hibernate

JPA maps Java objects to database tables. Hibernate is the implementation that actually performs the database work.

### MySQL

MySQL stores users, roles, and financial records permanently.

### Validation

Fields like username, email, amount, and date are checked before the request reaches the business logic.

### Soft Delete

Instead of deleting a record forever, the app marks it as deleted. This preserves history.

### Method Security

Annotations like `@PreAuthorize` check roles before allowing an operation.

## 7. How Authentication and Authorization Work

1. Register a user through `/api/auth/register`.
2. Login through `/api/auth/login`.
3. The response contains a token.
4. Use the token for protected endpoints.
5. Spring Security checks the token.
6. Your role decides what you can do.

Role example:

- VIEWER: can view data only
- ANALYST: can create and update records
- ADMIN: can manage users and roles too

If you log in as VIEWER and try to create a record, the request should be denied.

## 8. How Records Are Saved

When you create a record:

1. The controller receives JSON.
2. Validation checks the fields.
3. The service checks the current user role.
4. The service builds a FinancialRecord entity.
5. The repository saves it to MySQL.
6. A response is returned.

The record includes:

- amount
- type: INCOME or EXPENSE
- category
- date
- description
- user owner

## 9. How To Test The Project

### Option A: Postman

1. Open Postman.
2. Import [Finance_Dashboard_API.postman_collection.json](Finance_Dashboard_API.postman_collection.json).
3. Run Register.
4. Run Login.
5. Copy the token from the response.
6. Add it to the Authorization header for protected endpoints.
7. Try creating a record.

Important: if your logged-in user has only VIEWER role, record creation will fail by design. Use ANALYST or ADMIN.

### Option B: curl

Register:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "SecurePass123",
    "fullName": "Test User"
  }'
```

Login:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "SecurePass123"
  }'
```

Create a record:

```bash
curl -X POST http://localhost:8080/api/records \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 5000,
    "type": "INCOME",
    "category": "Salary",
    "date": "2024-01-15",
    "description": "Monthly salary"
  }'
```

Dashboard summary:

```bash
curl -X GET http://localhost:8080/api/records/dashboard/summary \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## 10. How To Run The Project Locally

1. Install Java 21.
2. Install MySQL.
3. Create the database `finance_dashboard`.
4. Update `src/main/resources/application.properties` if needed.
5. Run:

```bash
mvn spring-boot:run
```

Or on Windows with the wrapper:

```bash
mvnw.cmd spring-boot:run
```

## 11. How To Run Tests

Run all tests:

```bash
mvn test
```

Compile without tests:

```bash
mvn test-compile
```

Specific test class:

```bash
mvn -Dtest=FinancialRecordServiceTest test
```

## 12. Why You May See Common Errors

### 401 Unauthorized

You forgot the token or the token is invalid.

### 403 Forbidden

You are logged in, but your role does not allow the action.

### 400 Bad Request

Validation failed, such as missing username or invalid email.

### 404 Not Found

A user or record was not found.

### 500 Internal Server Error

The server crashed because of an unhandled exception or database problem.

## 13. Simple Way To Think About The Whole System

If you want a short mental model:

- Controllers are the door.
- Services are the brain.
- Repositories are the hands that talk to the database.
- Entities are the data shape.
- DTOs are the request/response boxes.
- Security checks who you are.
- Exception handling cleans up errors.

## 14. Best Order To Explore The Code

If you are reading the code for the first time, this order is easiest:

1. [FinanceDashboardApplication.java](src/main/java/com/finance/FinanceDashboardApplication.java)
2. [AuthController.java](src/main/java/com/finance/controller/AuthController.java)
3. [AuthService.java](src/main/java/com/finance/service/AuthService.java)
4. [SecurityConfiguration.java](src/main/java/com/finance/config/SecurityConfiguration.java)
5. [JwtAuthenticationFilter.java](src/main/java/com/finance/security/JwtAuthenticationFilter.java)
6. [FinancialRecordController.java](src/main/java/com/finance/controller/FinancialRecordController.java)
7. [FinancialRecordService.java](src/main/java/com/finance/service/FinancialRecordService.java)
8. [GlobalExceptionHandler.java](src/main/java/com/finance/exception/GlobalExceptionHandler.java)

## 15. Final Summary

This project is a secure backend for finance data.

It teaches how to build:

- login and registration
- role-based permissions
- secure record management
- database-backed APIs
- error handling
- API testing with Postman

If you understand the request flow, the role rules, and the controller-service-repository split, you will understand most of the project.