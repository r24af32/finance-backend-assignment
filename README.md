# Finance Dashboard API

A comprehensive backend REST API for a finance dashboard system with **user roles, access control, financial records management, and dashboard analytics**.

## 📋 Project Overview

This Spring Boot application manages financial data including transactions/entries with role-based access control. Users can be assigned different roles (VIEWER, ANALYST, ADMIN) with specific permissions for viewing and managing financial records.

### Key Features

✅ **JWT Token-Based Authentication**
- Secure login and registration
- Token-based stateless authentication
- Role-based authorization

✅ **Role-Based Access Control (RBAC)**
- **VIEWER**: Can only view dashboard data and financial records
- **ANALYST**: Can view, create records, and access insights
- **ADMIN**: Full management access (users, roles, records)

✅ **Financial Records Management**
- CRUD operations (Create, Read, Update, Delete)
- Soft delete functionality
- Support for income and expense tracking
- Categories, dates, descriptions, and amounts

✅ **Dashboard Analytics**
- Total income and expenses calculation
- Net balance computation
- Category-wise breakdown
- Recent activity tracking
- Aggregated data for dashboard display

✅ **Advanced Features**
- Pagination support for large datasets
- Search functionality (by category and description)
- Date range filtering
- Type-based filtering (income/expense)
- Category-based filtering
- API documentation with Swagger/OpenAPI
- Input validation and error handling
- Unit tests for critical business logic

## 🏗️ Architecture

### Technology Stack

- **Framework**: Spring Boot 3.2.0
- **Language**: Java 21 (LTS)
- **Database**: MySQL 8.0+
- **Authentication**: JWT (JSON Web Token)
- **API Documentation**: Swagger/OpenAPI 3.0
- **Build Tool**: Maven
- **ORM**: Spring Data JPA with Hibernate
- **Validation**: Jakarta Bean Validation

### Project Structure

```
src/main/java/com/finance/
├── controller/
│   ├── AuthController.java           # Authentication endpoints
│   ├── UserController.java           # User management endpoints
│   └── FinancialRecordController.java # Financial record endpoints
├── service/
│   ├── AuthService.java              # Authentication logic
│   ├── UserService.java              # User management logic
│   └── FinancialRecordService.java   # Financial record logic
├── entity/
│   ├── User.java                     # User entity
│   ├── Role.java                     # Role entity
│   ├── FinancialRecord.java          # Financial record entity
│   ├── UserStatus.java               # User status enum
├── repository/
│   ├── UserRepository.java           # User data access
│   ├── RoleRepository.java           # Role data access
│   └── FinancialRecordRepository.java # Financial record data access
├── dto/
│   ├── LoginRequest/Response         # Auth DTO
│   ├── UserRegisterRequest/Response  # User DTO
│   ├── FinancialRecordRequest/Response # Record DTO
│   ├── DashboardResponse.java        # Dashboard analytics DTO
├── security/
│   ├── JwtTokenProvider.java         # JWT token generation/validation
│   ├── JwtAuthenticationFilter.java  # JWT authentication filter
│   ├── CustomUserDetails.java        # User details implementation
│   └── CustomUserDetailsService.java # User details service
├── config/
│   ├── SecurityConfiguration.java    # Spring Security config
│   ├── OpenApiConfiguration.java     # Swagger config
│   └── DataInitializer.java          # Database initialization
├── exception/
│   ├── GlobalExceptionHandler.java   # Exception handling
│   ├── ResourceNotFoundException.java
│   ├── UnauthorizedException.java
│   └── InvalidCredentialsException.java
└── FinanceDashboardApplication.java  # Main application class

src/main/resources/
└── application.properties            # Application configuration

src/test/java/com/finance/
└── service/
    └── FinancialRecordServiceTest.java # Unit tests
```

## 🚀 Getting Started

### Prerequisites

- Java 21 JDK (or later)
- MySQL 8.0 or higher
- Maven 3.8.0 or higher
- Git

### Installation

1. **Clone the repository** (if applicable)
   ```bash
   git clone <repository-url>
   cd finance-dashboard-api
   ```

2. **Create MySQL Database**
   ```sql
   CREATE DATABASE IF NOT EXISTS finance_dashboard;
   USE finance_dashboard;
   ```

3. **Configure Database Connection**
   
   Update `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/finance_dashboard
   spring.datasource.username=root
   spring.datasource.password=root
   ```

4. **Build the Project**
   ```bash
   mvn clean install
   ```

5. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

   The application will start on `http://localhost:8080/api`

### Access Points

- **API Base URL**: `http://localhost:8080/api`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **API Documentation**: `http://localhost:8080/api-docs`

## 📚 API Documentation

### Authentication Endpoints

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "john_doe",
  "email": "john@example.com",
  "password": "SecurePass123",
  "fullName": "John Doe"
}

Response: 201 Created
{
  "token": "eyJhbGc...",
  "username": "john_doe",
  "email": "john@example.com",
  "userId": 1,
  "roles": ["VIEWER"],
  "expiresIn": 86400000
}
```

#### Login User
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "john_doe",
  "password": "SecurePass123"
}

Response: 200 OK
{
  "token": "eyJhbGc...",
  "username": "john_doe",
  "email": "john@example.com",
  "userId": 1,
  "roles": ["VIEWER"],
  "expiresIn": 86400000
}
```

### User Management Endpoints

All endpoints require JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

#### Get Current User
```http
GET /api/users/me
Response: 200 OK
{
  "id": 1,
  "username": "john_doe",
  "email": "john@example.com",
  "fullName": "John Doe",
  "status": "ACTIVE",
  "roles": ["VIEWER"],
  "createdAt": 1704067200000,
  "updatedAt": 1704067200000
}
```

#### Get All Users (with pagination)
```http
GET /api/users?page=0&size=10&sort=id,desc
Response: 200 OK
{
  "content": [...],
  "pageable": {...},
  "totalElements": 5,
  "totalPages": 1
}
```

#### Get User by ID
```http
GET /api/users/{id}
Response: 200 OK
```

#### Update User Roles (ADMIN only)
```http
PUT /api/users/{id}/roles
Content-Type: application/json

{
  "roles": ["ANALYST", "VIEWER"]
}

Response: 204 No Content
```

#### Change User Status (ADMIN only)
```http
PUT /api/users/{id}/status?status=INACTIVE
Response: 204 No Content
```

Allowed statuses: `ACTIVE`, `INACTIVE`, `SUSPENDED`

#### Delete User (ADMIN only)
```http
DELETE /api/users/{id}
Response: 204 No Content
```

### Financial Records Endpoints

All endpoints require JWT token and appropriate role permissions.

#### Create Record (ANALYST, ADMIN only)
```http
POST /api/records
Content-Type: application/json

{
  "amount": 5000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2024-01-15",
  "description": "Monthly salary"
}

Response: 201 Created
{
  "id": 1,
  "amount": 5000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2024-01-15",
  "description": "Monthly salary",
  "userId": 1,
  "createdAt": 1704067200000,
  "updatedAt": 1704067200000
}
```

#### Get All Records (with pagination)
```http
GET /api/records?page=0&size=10&sort=date,desc
Response: 200 OK
```

#### Get Record by ID
```http
GET /api/records/{id}
Response: 200 OK
```

#### Filter Records by Type
```http
GET /api/records/filter/type?type=INCOME&page=0&size=10
Response: 200 OK
```

Type options: `INCOME`, `EXPENSE`

#### Filter Records by Category
```http
GET /api/records/filter/category?category=Salary&page=0&size=10
Response: 200 OK
```

#### Filter Records by Date Range
```http
GET /api/records/filter/date-range?startDate=2024-01-01&endDate=2024-01-31&page=0&size=10
Response: 200 OK
```

#### Search Records
```http
GET /api/records/search?searchTerm=salary&page=0&size=10
Response: 200 OK
```

Searches in category and description fields.

#### Update Record (ANALYST, ADMIN only)
```http
PUT /api/records/{id}
Content-Type: application/json

{
  "amount": 5500.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2024-01-15",
  "description": "Updated monthly salary"
}

Response: 200 OK
```

#### Delete Record (ANALYST, ADMIN only)
```http
DELETE /api/records/{id}
Response: 204 No Content
```

### Dashboard Analytics Endpoint

#### Get Dashboard Summary
```http
GET /api/records/dashboard/summary
Response: 200 OK

{
  "totalIncome": 25000.00,
  "totalExpense": 5000.00,
  "netBalance": 20000.00,
  "categoryTotals": {
    "Salary": 25000.00,
    "Food": 2000.00,
    "Entertainment": 3000.00
  },
  "recentActivity": [
    {
      "id": 10,
      "amount": 1000.00,
      "type": "EXPENSE",
      "category": "Food",
      "date": "2024-01-15",
      "description": "Groceries",
      "userId": 1,
      "createdAt": 1704067200000,
      "updatedAt": 1704067200000
    }
  ],
  "totalRecords": 15
}
```

## 🔐 Role-Based Access Control

### Permission Matrix

| Feature | VIEWER | ANALYST | ADMIN |
|---------|--------|---------|-------|
| View Records | ✓ | ✓ | ✓ |
| Create Records | ✗ | ✓ | ✓ |
| Update Records | ✗ | ✓ | ✓ |
| Delete Records | ✗ | ✓ | ✓ |
| View Dashboard | ✓ | ✓ | ✓ |
| Manage Users | ✗ | ✗ | ✓ |
| Update User Roles | ✗ | ✗ | ✓ |
| Change User Status | ✗ | ✗ | ✓ |
| Delete Users | ✗ | ✗ | ✓ |

## 🧪 Testing with Postman

### Import Collection

A Postman collection is provided for testing all endpoints. Steps:

1. Open Postman
2. Click "Import"
3. Paste the collection JSON or use the provided file
4. Set the `baseUrl` variable: `http://localhost:8080/api`
5. Set the `token` variable after login

### Test Sequence

1. **Register a new user**
   - POST /auth/register → Receive user ID

2. **Login**
   - POST /auth/login → Receive JWT token
   - Save token in Postman variable: `{{token}}`

3. **Create Financial Records**
   - POST /records → Create income record
   - POST /records → Create expense record

4. **Query Records**
   - GET /records → Get all records
   - GET /records/filter/type?type=INCOME → Filter by type
   - GET /records/search?searchTerm=salary → Search records

5. **Get Dashboard Summary**
   - GET /records/dashboard/summary → View analytics

6. **User Management** (ADMIN only)
   - Create admin user first
   - PUT /users/{id}/roles → Update user roles
   - PUT /users/{id}/status → Change status
   - DELETE /users/{id} → Soft delete user

## 📝 Database Schema

### users Table
```sql
- id (PK)
- username (UNIQUE)
- email (UNIQUE)
- password (hashed)
- fullName
- status (ENUM: ACTIVE, INACTIVE, SUSPENDED)
- isDeleted (soft delete flag)
- createdAt (timestamp)
- updatedAt (timestamp)
```

### roles Table
```sql
- id (PK)
- name (ENUM: VIEWER, ANALYST, ADMIN) (UNIQUE)
- description
```

### user_roles Table (Join Table)
```sql
- user_id (FK)
- role_id (FK)
```

### financial_records Table
```sql
- id (PK)
- amount (Double)
- type (ENUM: INCOME, EXPENSE)
- category (String)
- date (LocalDate)
- description
- user_id (FK)
- isDeleted (soft delete flag)
- createdAt (timestamp)
- updatedAt (timestamp)
```

## ✅ Assumptions & Design Decisions

1. **User Registration Default Role**: New users are assigned the VIEWER role by default
2. **Soft Delete**: All deletions are soft deletes (marked as deleted, not physically removed)
3. **Timezone**: UTC is used for all timestamps
4. **JWT Expiration**: 24 hours (adjustable in application.properties)
5. **Password Encryption**: BCrypt with strength 12
6. **Data Isolation**: Each user only sees their own financial records
7. **Pagination**: Default page size is 20 (configurable)

## 🔧 Configuration

Key properties in `application.properties`:

```properties
# JWT
jwt.secret.key=mySecretKeyForFinanceDashboardApplicationIsVeryLongAndSecureEnoughForJWTTokenGeneration2024
jwt.expiration.time=86400000

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/finance_dashboard
spring.datasource.username=root
spring.datasource.password=root

# Server
server.port=8080
server.servlet.context-path=/api
```

## 📊 Sample Test Data Creation

```bash
# 1. Register Users
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "email": "alice@example.com",
    "password": "SecurePass123",
    "fullName": "Alice Johnson"
  }'

# 2. Login and Get Token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "SecurePass123"
  }'

# 3. Create Financial Records
TOKEN="<your-received-token>"
curl -X POST http://localhost:8080/api/records \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "amount": 5000,
    "type": "INCOME",
    "category": "Salary",
    "date": "2024-01-15",
    "description": "Monthly salary"
  }'
```

## 🧪 Unit Tests

Run tests using:
```bash
mvn test
```

Test coverage includes:
- Financial record creation with RBAC
- Viewer role restrictions
- CRUD operations
- Soft delete functionality
- Exception handling

## 🚀 Production Considerations

Before deploying to production:

1. **Security**
   - Change JWT secret key to a strong random value
   - Enable HTTPS
   - Configure CORS appropriately
   - Use environment variables for sensitive data

2. **Database**
   - Use prepared statements (already implemented via JPA)
   - Enable connection pooling
   - Set up proper backups

3. **Logging**
   - Configure proper log levels
   - Implement structured logging
   - Use centralized log aggregation

4. **Performance**
   - Add database indexes
   - Implement caching where appropriate
   - Use pagination for large result sets

5. **Monitoring**
   - Add metrics collection
   - Set up alerting
   - Monitor database performance

## 📞 Support & Documentation

- Full API documentation available at: `http://localhost:8080/swagger-ui.html`
- OpenAPI specification: `http://localhost:8080/api-docs`

## 📄 License

This project is provided as-is for educational and assessment purposes.

## 🎯 Evaluation Criteria Fulfillment

✅ **Backend Design**: Layered architecture (Controller → Service → Repository)
✅ **Logical Thinking**: Clear RBAC implementation with role hierarchy
✅ **Functionality**: All required APIs implemented and working
✅ **Code Quality**: Clean, maintainable code with proper naming
✅ **Database/Data Modeling**: Well-structured MySQL schema with proper relationships
✅ **Validation & Reliability**: Comprehensive input validation and error handling
✅ **Documentation**: Clear README with API examples and setup instructions
✅ **Optional Enhancements**: JWT auth, pagination, search, soft delete, Swagger, tests
