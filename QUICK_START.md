# Quick Build & Test Guide

## Prerequisites Check
```bash
java -version          # Should be Java 21+
mvn -version          # Should be Maven 3.8+
mysql --version       # Should be MySQL 8.0+
```

## Database Setup
```bash
# Connect to MySQL
mysql -u root -p

# Create database
CREATE DATABASE finance_dashboard CHARACTER SET utf8mb4;
EXIT;
```

## Build & Run

### Step 1: Clean Build
```bash
cd e:\assignment
mvn clean install
```

### Step 2: Run Application
```bash
mvn spring-boot:run
```

### Expected Output
```
...
[INFO] Started FinanceDashboardApplication in X.XXX seconds
[INFO] Tomcat started on port(s): 8080
```

## Test Endpoints (After Application Starts)

### Access Points
- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/api-docs
- API Base: http://localhost:8080/api

### Test Sequence

#### 1. Register User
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

#### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "SecurePass123"
  }'
```
**Save the `token` from response**

#### 3. Create Financial Record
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

#### 4. Get All Records
```bash
curl -X GET http://localhost:8080/api/records \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

#### 5. Get Dashboard Summary
```bash
curl -X GET http://localhost:8080/api/records/dashboard/summary \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

## Run Unit Tests
```bash
mvn test
```

## Build Jar File
```bash
mvn clean package -DskipTests
# Jar will be at: target/finance-dashboard-api-1.0.0.jar
```

## Run from Jar
```bash
java -jar target/finance-dashboard-api-1.0.0.jar
```

## Stop Application
```bash
Ctrl + C (in terminal)
```

## Troubleshooting

### Port 8080 Already in Use
```properties
# Edit: src/main/resources/application.properties
server.port=8081
```

### MySQL Connection Error
```bash
# Check if MySQL is running
mysql -u root -p -e "SELECT 1;"

# If not running on Windows:
net start MySQL80

# If not running on macOS:
brew services start mysql

# If not running on Linux:
sudo systemctl start mysql
```

### Database Not Found
```bash
mysql -u root -p
CREATE DATABASE finance_dashboard;
EXIT;
```

### Dependencies Not Downloaded
```bash
mvn clean install -U
```

### Permission Denied (Linux/macOS)
```bash
chmod +x mvnw
./mvnw clean install
```

## Use Postman for Easier Testing

1. Open Postman
2. Click `File` → `Import`
3. Select `Finance_Dashboard_API.postman_collection.json`
4. Click the collection settings
5. Set `baseUrl` variable = `http://localhost:8080/api`
6. Run requests in order: Register → Login → Create Record → Get Records → Dashboard

## Key Endpoints

| Method | Endpoint | Role Required |
|--------|----------|---------------|
| POST | /auth/register | None |
| POST | /auth/login | None |
| GET | /users/me | Anyone |
| GET | /records | Anyone |
| POST | /records | ANALYST, ADMIN |
| PUT | /records/{id} | ANALYST, ADMIN |
| DELETE | /records/{id} | ANALYST, ADMIN |
| GET | /records/dashboard/summary | Anyone |
| PUT | /users/{id}/roles | ADMIN |
| DELETE | /users/{id} | ADMIN |

## Performance Tips

### Development
- Enable hot reload: Add spring-boot-devtools
- Show SQL: Set `spring.jpa.show-sql=true`
- Debug logging: Set logging levels to DEBUG

### Production
- Set `spring.jpa.show-sql=false`
- Set logging levels to WARN
- Use connection pooling
- Enable caching
- Add database indexes

## Docker (Optional)

If you prefer Docker over local MySQL:

```bash
# Install Docker Desktop from https://www.docker.com/products/docker-desktop

# Build and run with Docker Compose
docker-compose up

# This starts:
# - MySQL on port 3306
# - Application on port 8080 (after build)

# Stop
docker-compose down
```

## Maven Commands Reference

```bash
# Build
mvn clean                   # Clean build
mvn compile                 # Compile only
mvn package                 # Create jar
mvn install                 # Install dependencies

# Testing
mvn test                    # Run all tests
mvn test -Dtest=TestName   # Run specific test

# Running
mvn spring-boot:run        # Run application
mvn spring-boot:build-image # Build Docker image

# Cleanup
mvn clean                  # Remove target/
mvn dependency:purge-local-repository # Clear cache

# Analysis
mvn dependency:tree        # Show dependencies
mvn enforcer:enforce       # Check rules
```

## Verify Installation After Build

Open browser and check:
1. ✅ http://localhost:8080/swagger-ui.html (Swagger UI)
2. ✅ http://localhost:8080/api-docs (OpenAPI docs)
3. ✅ MySQL connection in logs

---

**You're all set! Happy testing! 🚀**
