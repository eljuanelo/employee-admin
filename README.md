# Employee Admin API

## 1. Project Overview

Employee Admin is a REST API developed as a technical assessment for employee management.

The application provides functionality to create, retrieve, update, delete, and search employees. It supports single and multiple employee registration, partial updates, data validation, centralized exception handling, and JWT-based authentication.

## 2. Technology Stack

| Technology | Version |
|---|---|
| Java | 17 |
| Spring Boot | 2.7.18 |
| Spring Data JPA | Managed by Spring Boot |
| Hibernate | 5.6.15.Final |
| MySQL | 8.0 |
| Spring Security | Managed by Spring Boot |
| Springdoc OpenAPI | 1.8.0 |
| JUnit | 5 |
| Mockito | Managed by Spring Boot |
| Maven | Build and dependency management |
| Lombok | Boilerplate code reduction |
| Docker | Containerization |
| Docker Compose | Container orchestration |
| Git | Version control |

## 3. Architecture

The application follows a layered architecture to separate responsibilities and improve maintainability.

```text
com.invex.employee_admin
├── config
├── controller
├── dto
├── entity
├── exception
├── mapper
├── repository
└── service
    └── impl
```

| Layer | Responsibility |
|---|---|
| Controller | HTTP requests and responses |
| Service | Business logic and transaction management |
| Repository | Database access using Spring Data JPA |
| Entity | Database entity representation |
| DTO | Request and response data transfer |
| Mapper | Conversion between entities and DTOs |
| Exception | Custom exceptions and centralized error handling |
| Config | Security and OpenAPI configuration |

Constructor-based dependency injection is used to manage application dependencies.

## 4. Prerequisites

The following tools are required:

- Java 17 JDK
- Maven 3.x
- Docker
- Docker Compose
- Git
- Postman (optional)

## 5. Environment Configuration

Create a local `.env` file using the provided template:

```bash
cp .env.example .env
```

Configure the following environment variables:

| Variable | Description |
|---|---|
| DB_URL | Database connection URL for local execution |
| DB_USERNAME | MySQL application username |
| DB_PASSWORD | MySQL application password |
| MYSQL_ROOT_PASSWORD | MySQL root password |
| AUTH_USERNAME | Application authentication username |
| AUTH_PASSWORD | Application authentication password |
| JWT_SECRET | Secret key used to sign and validate JWTs |

The JWT secret must contain at least 32 bytes. Use a securely generated random value.

The `.env` file is excluded from version control to prevent sensitive information from being exposed.

## 6. Local Execution

### 6.1 Start the database

```bash
docker compose up -d mysql
```

### 6.2 Load environment variables

Using Bash or Git Bash:

```bash
set -a
source .env
set +a
```

### 6.3 Start the application

```bash
mvn spring-boot:run
```

The application will be available at:

```text
http://localhost:8080
```

### 6.4 Stop the application

Press `Ctrl + C` to stop the Spring Boot application.

To stop the database:

```bash
docker compose down
```

## 7. Docker Execution

The application and database can be executed together using Docker Compose.

### 7.1 Build the application

```bash
mvn clean package -DskipTests
```

This command generates the executable JAR:

```text
target/employee-admin-0.0.1-SNAPSHOT.jar
```

### 7.2 Build and start the containers

```bash
docker build -t employee-admin:1.0 .
docker compose up -d
```

### 7.3 Verify container status

```bash
docker compose ps
```

The following containers should be running:

| Container | Port |
|---|---|
| employee-admin-app | 8080 |
| employee-admin-mysql | 3306 |

### 7.4 View application logs

```bash
docker compose logs -f employee-admin
```

### 7.5 Stop the containers

```bash
docker compose down
```

MySQL data is stored in a persistent Docker volume. Stopping and recreating the containers does not remove existing employee records.

**Warning:** Running `docker compose down -v` removes the associated database volume and its stored data.

## 8. Authentication

The API uses Spring Security and JWT-based stateless authentication.

### 8.1 Generate an access token

Send a POST request to:

```text
POST /auth/login
```

Request body:

```json
{
    "username": "your-username",
    "password": "your-password"
}
```

Successful response:

```json
{
    "token": "your-jwt-token",
    "tokenType": "Bearer",
    "expiresIn": 3600
}
```

Tokens are signed using the HS256 algorithm and expire after one hour.

### 8.2 Access protected endpoints

Include the generated token in the Authorization header:

```http
Authorization: Bearer your-jwt-token
```

Requests to protected endpoints without a valid token return HTTP 401 Unauthorized.

Swagger, the authentication endpoint, and the health endpoint are publicly accessible.

## 9. API Endpoints

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| POST | /auth/login | Authenticate and generate JWT | 200 |
| GET | /employees | Retrieve all employees | 200 |
| GET | /employees/{id} | Retrieve an employee by ID | 200 |
| POST | /employees | Create one or multiple employees | 201 |
| PUT | /employees/{id} | Update an employee | 200 |
| DELETE | /employees/{id} | Delete an employee | 204 |
| GET | /employees/search?name={name} | Search employees by partial name | 200 |
| GET | /actuator/health | Check application health | 200 |

### 9.1 Create an employee

```json
{
    "firstName": "Juan",
    "middleName": "Carlos",
    "lastName": "Garcia",
    "secondLastName": "Lopez",
    "age": 35,
    "sex": "MALE",
    "birthDate": "15-05-1991",
    "position": "Software Engineer",
    "active": true
}
```

The age must match the birth date at the time of the request.

The API also accepts an array of employees in a single POST request.

### 9.2 Update an employee

Partial updates are supported through the PUT endpoint.

Example:

```json
{
    "position": "Senior Software Engineer",
    "active": false
}
```

Fields that are omitted or provided as null remain unchanged.

### 9.3 Search employees

```text
GET /employees/search?name=garcia
```

The search is case-insensitive and supports partial matches across employee name fields.

## 10. Data Validation and Exception Handling

The application implements request validation using Bean Validation and business rules in the service layer.

Main validations include:

- Required employee fields.
- Maximum field lengths.
- Non-negative age.
- Birth date must be in the past.
- Age must match the birth date.
- Valid sex enumeration values.
- Non-empty employee registration requests.
- Non-blank search parameters.

Custom exceptions are handled through a centralized exception handler.

| HTTP Status | Description |
|---|---|
| 400 Bad Request | Invalid request or business validation failure |
| 401 Unauthorized | Invalid credentials or missing/invalid authentication token |
| 404 Not Found | Employee not found |
| 500 Internal Server Error | Unexpected application error |

Example application error response:

```json
{
    "status": 404,
    "message": "Employee not found with id: 100"
}
```

Authentication errors originating in the security filter chain are handled directly by Spring Security.

## 11. Automated Tests

The project includes unit tests developed with JUnit 5 and Mockito.

The tests cover:

- Employee retrieval.
- Employee creation.
- Employee updates.
- Employee deletion.
- Employee search.
- Employee not found scenarios.
- Business validation failures.

The project also includes a Spring Boot application context test.

### Run all tests

Start the MySQL container and load the environment variables as described in the local execution section.

```bash
mvn clean test
```

### Run service unit tests only

```bash
mvn test -Dtest=EmployeeServiceImplTest
```

### Test Results

```text
Tests run: 14
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

The service unit tests use mocked dependencies to isolate business logic.

## 12. API Documentation

Interactive API documentation is available through Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

The OpenAPI specification is available at:

```text
http://localhost:8080/v3/api-docs
```

To access protected endpoints from Swagger:

1. Execute the `/auth/login` endpoint.
2. Copy the generated JWT.
3. Click the Authorize button.
4. Paste the token.
5. Execute the desired employee endpoint.

## 13. Logging and Monitoring

The application uses SLF4J and Spring Boot logging configuration.

Logging levels:

- Root: INFO
- Application package: DEBUG

Application logs are written to:

```text
logs/employee-admin.log
```

For containerized execution, logs can also be accessed using Docker Compose.

Spring Boot Actuator provides the application health endpoint:

```text
http://localhost:8080/actuator/health
```

Expected response:

```json
{
    "status": "UP",
    "groups": [
        "liveness",
        "readiness"
    ]
}
```

## 14. Git Branching Strategy

The project uses a simplified Git Flow strategy.

| Branch | Purpose |
|---|---|
| main | Stable delivery version |
| develop | Integration branch |
| feature/* | Individual development tasks |

Feature changes are integrated into the develop branch and subsequently merged into main for delivery.

## 15. Postman Collection and Evidence

postman/employee-admin.postman_collection.json

## 16. Author

José Juan Juárez Rodríguez

Software Engineer

Technical Assessment — Employee Management API
