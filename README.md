# Finance Dashboard API

Spring Boot backend for a finance dashboard with JWT authentication, role-based access control, financial record management, and dashboard analytics.

## What is implemented

- JWT-based login and registration
- Role-based authorization for `VIEWER`, `ANALYST`, and `ADMIN`
- User profile endpoints
- Financial record CRUD endpoints
- Soft delete for users and records
- Filtering and search for financial records
- Dashboard summary calculations
- Global validation and exception handling
- Swagger/OpenAPI documentation
- MySQL persistence with Spring Data JPA
- Data initialization for default roles
- Unit test coverage for financial record service logic

## Tech Stack

- Spring Boot 3.2.0
- Java 21
- MySQL 8
- Spring Security
- Spring Data JPA
- JWT (`jjwt` 0.12.3)
- Swagger/OpenAPI (`springdoc-openapi`)
- Lombok
- Maven

## Project Structure

```text
e:\assignment
├── pom.xml
├── README.md
└── src
    ├── main
    │   ├── java
    │   │   └── com
    │   │       └── finance
    │   │           ├── config
    │   │           ├── controller
    │   │           ├── dto
    │   │           ├── entity
    │   │           ├── exception
    │   │           ├── repository
    │   │           ├── security
    │   │           ├── service
    │   │           └── FinanceDashboardApplication.java
    │   └── resources
    │       └── application.properties
    └── test
        ├── java
        │   └── com
        │       └── finance
        │           └── service
        │               └── FinancialRecordServiceTest.java
        └── resources
            └── application.properties
```

## Implemented Modules

### Controllers

- Auth controller for registration and login
- User controller for profile and admin user management
- Financial record controller for CRUD, filtering, search, and dashboard summary

### Services

- Authentication service for registration and login
- User service for current user lookup, role updates, status changes, and soft delete
- Financial record service for record CRUD, filtering, search, soft delete, and dashboard summary

### Repositories

- User repository
- Role repository
- Financial record repository

### Entities

- User
- Role
- FinancialRecord
- UserStatus enum

### Security

- JWT token generation and validation
- Custom `UserDetails` implementation
- JWT authentication filter
- Spring Security configuration with method-level authorization

### Config

- OpenAPI configuration
- Security configuration
- Data initializer for default roles

### Exception Handling

- Global exception handler
- Resource not found exception
- Unauthorized exception
- Invalid credentials exception

## API Base URL

The application runs with context path `/api`, so the base URL is:

```text
http://localhost:8080/api
```

## Available Endpoints

### Authentication

- `POST /auth/register`
- `POST /auth/login`

### Users

- `GET /users/me`
- `GET /users`
- `GET /users/{id}`
- `PUT /users/{id}/roles` `ADMIN only`
- `PUT /users/{id}/status` `ADMIN only`
- `DELETE /users/{id}` `ADMIN only`

### Financial Records

- `POST /records` `ANALYST or ADMIN`
- `GET /records`
- `GET /records/{id}`
- `GET /records/filter/type?type=INCOME|EXPENSE`
- `GET /records/filter/category?category=...`
- `GET /records/filter/date-range?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD`
- `GET /records/search?searchTerm=...`
- `PUT /records/{id}` `ANALYST or ADMIN`
- `DELETE /records/{id}` `ANALYST or ADMIN`
- `GET /records/dashboard/summary`

## Swagger / API Docs

- Swagger UI: `http://localhost:8080/api/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/api/api-docs`

## Authentication Rules

- New users are registered with the `VIEWER` role by default.
- `VIEWER` can read profile data and financial records.
- `ANALYST` can create and update financial records.
- `ADMIN` can manage users, roles, statuses, and records.

## Request Examples

### Register

```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass123",
  "fullName": "John Doe"
}
```

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "SecurePass123"
}
```

### Create Financial Record

```http
POST /api/records
Authorization: Bearer <jwt-token>
Content-Type: application/json

{
  "recordType": "INCOME",
  "amount": 2500.00,
  "category": "Salary",
  "description": "Monthly salary",
  "recordDate": "2026-04-03"
}
```

## Database Configuration

The application is configured for local MySQL in `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/finance_dashboard?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
```

## Run Locally

1. Start MySQL and create the database if needed.
2. Run the application:

```bash
mvn spring-boot:run
```

3. Open Swagger UI:

```text
http://localhost:8080/api/swagger-ui/index.html
```

## Build

```bash
mvn clean install -DskipTests
```

## Test

Run the test suite with:

```bash
mvn test
```

Current test coverage is focused on `FinancialRecordService`.

## Notes

- The repository was cleaned to keep only the submission-ready source tree, `pom.xml`, `README.md`, and the test folder.
- The application has been compiled and started successfully during local verification.
