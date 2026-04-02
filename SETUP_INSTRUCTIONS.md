# Finance Dashboard API - Setup & Build Instructions

## 📋 Complete Step-by-Step Guide

### Phase 1: Prerequisites Installation

#### 1.1 Install Java 21 JDK
- Download from: https://jdk.java.net/21/
- Or use your package manager:
  ```bash
  # Windows (using choco)
  choco install openjdk21
  
  # macOS (using brew)
  brew install openjdk@21
  
  # Linux (Ubuntu/Debian)
  sudo apt-get install openjdk-21-jdk
  ```
- Verify installation:
  ```bash
  java -version
  # Should show Java 21.x
  ```

#### 1.2 Install Maven
- Download from: https://maven.apache.org/download.cgi
- Or use your package manager:
  ```bash
  # Windows (using choco)
  choco install maven
  
  # macOS (using brew)
  brew install maven
  
  # Linux (Ubuntu/Debian)
  sudo apt-get install maven
  ```
- Verify installation:
  ```bash
  mvn -version
  # Should show Maven 3.8.0 or later
  ```

#### 1.3 Install MySQL
- Download from: https://dev.mysql.com/downloads/mysql/
- Or use your package manager:
  ```bash
  # Windows (using choco)
  choco install mysql
  
  # macOS (using brew)
  brew install mysql
  
  # Linux (Ubuntu/Debian)
  sudo apt-get install mysql-server
  ```
- Verify installation:
  ```bash
  mysql --version
  ```
- Start MySQL Service:
  ```bash
  # Windows
  net start MySQL80
  
  # macOS
  brew services start mysql
  
  # Linux
  sudo systemctl start mysql
  ```

### Phase 2: Database Setup

#### 2.1 Connect to MySQL
```bash
mysql -u root -p
# Enter your password (default is usually empty or 'root')
```

#### 2.2 Create Database
```sql
CREATE DATABASE IF NOT EXISTS finance_dashboard CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE finance_dashboard;
SHOW DATABASES;
```

#### 2.3 Create Database User (Optional but Recommended)
```sql
CREATE USER 'finance_user'@'localhost' IDENTIFIED BY 'SecurePassword123!';
GRANT ALL PRIVILEGES ON finance_dashboard.* TO 'finance_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### Phase 3: Project Setup

#### 3.1 Navigate to Project Directory
```bash
cd path/to/finance-dashboard-api
```

#### 3.2 Configure Database Connection
Edit `src/main/resources/application.properties`:

**Option A: Using root user**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/finance_dashboard?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
```

**Option B: Using dedicated user**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/finance_dashboard?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=finance_user
spring.datasource.password=SecurePassword123!
```

### Phase 4: Build the Project

#### 4.1 Clean Previous Build
```bash
mvn clean
```

#### 4.2 Download Dependencies
```bash
mvn install -DskipTests
```

#### 4.3 Compile Project
```bash
mvn compile
```

#### 4.4 Full Build with Tests
```bash
mvn clean install
```

If tests fail and you want to skip them:
```bash
mvn clean install -DskipTests
```

### Phase 5: Run the Application

#### 5.1 Start Application with Maven
```bash
mvn spring-boot:run
```

You should see output like:
```
...
[INFO] Started FinanceDashboardApplication in 10.123 seconds (JVM running for 11.456)
```

#### 5.2 Alternative: Run with Java
```bash
java -jar target/finance-dashboard-api-1.0.0.jar
```

#### 5.3 Verify Application is Running
Open browser and navigate to:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

You should see the API documentation.

### Phase 6: Test with Postman

#### 6.1 Import Postman Collection
1. Open Postman
2. Click "File" → "Import"
3. Select `Finance_Dashboard_API.postman_collection.json`
4. Collection will be imported with all endpoints

#### 6.2 Set Collection Variables
1. Click the collection name
2. Go to "Variables" tab
3. Set `baseUrl` = `http://localhost:8080/api`
4. Save changes

#### 6.3 Test Authentication Flow
1. **Register User**: POST /auth/register
   ```json
   {
     "username": "testuser",
     "email": "test@example.com",
     "password": "SecurePass123",
     "fullName": "Test User"
   }
   ```

2. **Login**: POST /auth/login
   ```json
   {
     "username": "testuser",
     "password": "SecurePass123"
   }
   ```
   - Copy the `token` from response
   - Set Postman variable `token` = copied token

#### 6.4 Verify Endpoints Work
1. **Create Financial Record**: POST /records
2. **Get All Records**: GET /records
3. **Get Dashboard Summary**: GET /records/dashboard/summary
4. **Get Current User**: GET /users/me

### Phase 7: Database Tables Verification

After running the application, verify tables were created:

```bash
mysql -u root -p finance_dashboard

# List tables
SHOW TABLES;

# View table structures
DESCRIBE users;
DESCRIBE roles;
DESCRIBE user_roles;
DESCRIBE financial_records;

# Check data
SELECT * FROM roles;
```

You should see 3 roles: VIEWER, ANALYST, ADMIN

### Phase 8: Troubleshooting

#### Issue: MySQL Connection Refused
```bash
# Check if MySQL is running
mysql -u root -p -e "SELECT 1;"

# If not running, start MySQL
# Windows: net start MySQL80
# macOS: brew services start mysql
# Linux: sudo systemctl start mysql
```

#### Issue: Maven Build Failure - Dependencies not Found
```bash
# Clear Maven cache and rebuild
mvn clean install -U
```

#### Issue: "Port 8080 already in use"
```properties
# Edit application.properties
server.port=8081
```

#### Issue: Database Connection Timeout
1. Verify MySQL is running
2. Check credentials in application.properties
3. Ensure database exists: `CREATE DATABASE finance_dashboard;`
4. Clear Maven cache: `mvn clean`

#### Issue: "No such table" errors
1. Restart the application (will auto-create tables)
2. Or manually run: `mvn spring-boot:run`

### Phase 9: Development Tips

#### Console Logging
Change log level in `application.properties`:
```properties
logging.level.com.finance=DEBUG
logging.level.org.springframework.web=DEBUG
logging.level.org.springframework.security=DEBUG
```

#### Hot Reload (Development Mode)
Add Spring Boot DevTools:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```

Then changes to Java files will auto-compile.

#### View Generated SQL
Add to `application.properties`:
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### Phase 10: Sample Data Creation

After application is running, create test data:

#### Create Multiple Users
```bash
# User 1 - Viewer
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "viewer1",
    "email": "viewer1@example.com",
    "password": "SecurePass123",
    "fullName": "Viewer User"
  }'

# User 2 - Analyst
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "analyst1",
    "email": "analyst1@example.com",
    "password": "SecurePass123",
    "fullName": "Analyst User"
  }'

# User 3 - Admin
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin1",
    "email": "admin1@example.com",
    "password": "SecurePass123",
    "fullName": "Admin User"
  }'
```

#### Login & Create Records
```bash
# Login
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "analyst1",
    "password": "SecurePass123"
  }' | jq -r '.token')

echo "Token: $TOKEN"

# Create income record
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

# Get all records
curl -X GET http://localhost:8080/api/records \
  -H "Authorization: Bearer $TOKEN"
```

### Phase 11: Run Unit Tests

#### 11.1 Run All Tests
```bash
mvn test
```

#### 11.2 Run Specific Test
```bash
mvn test -Dtest=FinancialRecordServiceTest
```

#### 11.3 Run with Coverage Report
```bash
mvn clean test jacoco:report
# Coverage report will be in: target/site/jacoco/index.html
```

### Phase 12: Stop the Application

Press `Ctrl+C` in the terminal where the application is running.

### Quick Start Checklist

- [ ] Java 21 JDK installed
- [ ] Maven installed
- [ ] MySQL installed and running
- [ ] Database `finance_dashboard` created
- [ ] `application.properties` configured with correct database credentials
- [ ] Project built: `mvn clean install`
- [ ] Application started: `mvn spring-boot:run`
- [ ] Swagger UI accessible at http://localhost:8080/swagger-ui.html
- [ ] Postman collection imported and variables configured
- [ ] Test user created and login successful
- [ ] Financial record created successfully
- [ ] Dashboard summary endpoint working

## Additional Resources

- Spring Boot Documentation: https://spring.io/projects/spring-boot
- Spring Data JPA: https://spring.io/projects/spring-data-jpa
- Spring Security: https://spring.io/projects/spring-security
- JWT Guide: https://jwt.io/
- MySQL Documentation: https://dev.mysql.com/doc/

## Common Commands

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Test
mvn test

# Skip tests
mvn install -DskipTests

# Check dependencies
mvn dependency:tree

# Update dependencies
mvn invoke:invoke upgrade

# Format code
mvn spotless:apply

# Show errors
mvn clean compile
```

## Production Deployment Preparation

Before deploying to production:

1. Change JWT secret key to a strong, random value
2. Update database credentials
3. Set `spring.jpa.hibernate.ddl-auto=validate` (not update)
4. Enable HTTPS/SSL
5. Configure CORS appropriately
6. Use environment variables for sensitive data
7. Enable proper logging and monitoring
8. Set appropriate password encryption strength
9. Configure rate limiting
10. Set up database backups

---

**You're all set! The application should now be running and ready for testing.** 🚀
