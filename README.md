# Employee Management System (EMS)

A complete, production-style RESTful API built with **Java 17**, **Spring Boot 3.x**, and **Maven**. This project serves as an ideal repository for learning modern Java development, relational databases (MySQL), containerization (Docker & Compose), testing (JUnit 5 & Mockito), and DevOps/CI/CD pipelines.

---

## Table of Contents
1. [Project Overview](#project-overview)
2. [Key Features](#key-features)
3. [Technology Stack](#technology-stack)
4. [System Architecture](#system-architecture)
5. [Project Structure](#project-structure)
6. [Prerequisites](#prerequisites)
7. [Configuration & Environment Variables](#configuration--environment-variables)
8. [Getting Started & Local Development](#getting-started--local-development)
9. [Running Tests](#running-tests)
10. [Packaging & Deployment](#packaging--deployment)
11. [Running with Docker & Docker Compose](#running-with-docker--docker-compose)
12. [API Documentation & Examples](#api-documentation--examples)
13. [Health Check & Monitoring](#health-check--monitoring)
14. [DevOps Interview Talking Points](#devops-interview-talking-points)
15. [Troubleshooting](#troubleshooting)
16. [Future Improvements](#future-improvements)

---

## Project Overview
The **Employee Management System** is a microservice-style REST API designed for corporate HR teams to manage employee records. The backend logic enforces data integrity, performs input validation, validates email uniqueness, logs operations with SLF4J, and handles system failures gracefully using a centralized global exception handler.

---

## Key Features
*   **Full CRUD Operations**: Create, Read, Update, and Delete employee profiles.
*   **Search Filters**: Retrieve employees by department or search for matching names (first name or last name).
*   **Robust Input Validation**: Strict checks on field patterns (e.g., email syntax, phone formats, non-empty fields, positive salary amounts).
*   **Global Exception Handling**: Structured, standard JSON error envelopes for errors such as Resource Not Found (404) or Validation Failures (400).
*   **Production Logging**: Consistent logging of database operations, inputs, updates, deletions, and failures.
*   **DevOps Ready**: Built-in container support (`Dockerfile` + multi-service `docker-compose.yml`), environment-driven configurations, and a health actuator.

---

## Technology Stack
*   **Language**: Java 17
*   **Framework**: Spring Boot 3.2.3
    *   *Spring Web* (REST APIs)
    *   *Spring Data JPA* (Object Relational Mapping)
    *   *Spring Boot Validation* (JSR-380 input validation)
    *   *Spring Boot Actuator* (Health checks and telemetry)
*   **Database**: MySQL 8.0
*   **Build Tool**: Maven (bundled wrapper `mvnw`)
*   **Testing**: JUnit 5, Mockito, AssertJ, Spring Boot Test
*   **Utility**: Lombok
*   **Containerization**: Docker & Docker Compose
*   **Version Control**: Git

---

## System Architecture

The application adopts a classic, clean **layered architecture** to separate concerns:

```text
       [ Clients / curl / Postman ]
                     │ (HTTP REST Requests)
                     ▼
           ┌──────────────────┐
           │    Controller    │  <-- REST Endpoints, @Valid Validation
           └─────────┬────────┘
                     │ (DTO)
                     ▼
           ┌──────────────────┐
           │  Service Layer   │  <-- Interfaces, Core Business Logic, Transactions
           └─────────┬────────┘
                     │ (JPA Entities)
                     ▼
           ┌──────────────────┐
           │ Repository Layer │  <-- JpaRepository Interfaces (Spring Data JPA)
           └─────────┬────────┘
                     │ (SQL / JDBC)
                     ▼
           ┌──────────────────┐
           │  MySQL Database  │  <-- Persistent Relational Storage
           └──────────────────┘
```

*   **Controller Layer**: Exposes endpoints, parses JSON requests, validates body annotations, and responds with HTTP status codes.
*   **Service Layer**: Encapsulates business actions, handles DTO-to-entity translations, validates rules (e.g., email uniqueness), and writes application logs.
*   **Repository Layer**: Interacts with MySQL through Spring Data JPA to perform queries, abstracts SQL queries.

---

## Project Structure

```text
employee-management-system/
│
├── pom.xml                        # Maven configuration file containing dependencies
├── Dockerfile                     # Multi-stage Docker build recipe
├── docker-compose.yml             # Orchestration for the app container & MySQL service
├── README.md                      # Complete project manual (this file)
├── .gitignore                     # Git ignore rules
├── mvnw                           # Maven wrapper script for Linux/macOS
├── mvnw.cmd                       # Maven wrapper script for Windows
│
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/example/employeemanagement/
    │   │       ├── EmployeeManagementApplication.java  # Boot entrypoint class
    │   │       │
    │   │       ├── controller/
    │   │       │   └── EmployeeController.java         # REST end-points definition
    │   │       │
    │   │       ├── service/
    │   │       │   ├── EmployeeService.java            # Service contract interface
    │   │       │   └── EmployeeServiceImpl.java        # Core business operations
    │   │       │
    │   │       ├── repository/
    │   │       │   └── EmployeeRepository.java         # Data access methods
    │   │       │
    │   │       ├── entity/
    │   │       │   └── Employee.java                   # JPA entity representing SQL table
    │   │       │
    │   │       ├── dto/
    │   │       │   └── EmployeeDTO.java                # Input/Output API model with rules
    │   │       │
    │   │       └── exception/
    │   │           ├── ResourceNotFoundException.java  # Custom 404 Exception
    │   │           ├── EmailAlreadyExistsException.java# Custom 400 Exception
    │   │           ├── ErrorDetails.java               # Standard API Error Payload
    │   │           └── GlobalExceptionHandler.java     # Centralized controller interceptor
    │   │
    │   └── resources/
    │       ├── application.properties                  # Main config file (uses env vars)
    │       └── application-example.properties          # Template properties file
    │
    └── test/
        └── java/
            └── com/example/employeemanagement/
                ├── controller/
                │   └── EmployeeControllerTest.java     # Web integration / MockMvc tests
                └── service/
                    └── EmployeeServiceTest.java         # Service layer unit tests with Mockito
```

---

## Prerequisites
To build and run this application locally, you will need:
*   **Java 17 SE Development Kit (JDK)** or newer
*   **MySQL Server 8.x** (if running directly on the host without Docker)
*   **Docker** & **Docker Compose** (if running in containers)
*   *Note: Maven is not required to be installed globally on your machine, as the project includes the Maven Wrapper (`mvnw`).*

---

## Configuration & Environment Variables

The application properties are defined in `src/main/resources/application.properties` and utilize **environment variables** with sensible fallbacks for local execution. This is critical for security to prevent committing passwords to source control.

| Environment Variable | Description | Default Local Value |
|---|---|---|
| `SPRING_DATASOURCE_URL` | MySQL Connection URL | `jdbc:mysql://localhost:3306/employeedb` |
| `SPRING_DATASOURCE_USERNAME` | Database username | `root` |
| `SPRING_DATASOURCE_PASSWORD` | Database password | *(Empty string)* |
| `SPRING_JPA_DDL_AUTO` | Hibernate schema sync mode | `update` |
| `SPRING_JPA_SHOW_SQL` | Output SQL statements to log | `true` |
| `SERVER_PORT` | Port the Spring Boot application listens on | `8080` |

### To use custom properties locally:
Copy `application-example.properties` to `application.properties` (or set environment variables in your terminal) and insert your credentials.

---

## Getting Started & Local Development

### 1. Database Setup (Host Running MySQL)
Log into your local MySQL server and create the database:
```sql
CREATE DATABASE employeedb;
```

### 2. Building the Project
Navigate to the root directory and use the Maven Wrapper to build the project:
*   **On Linux / macOS:**
    ```bash
    chmod +x mvnw
    ./mvnw clean compile
    ```
*   **On Windows (Command Prompt or PowerShell):**
    ```cmd
    mvnw.cmd clean compile
    ```

### 3. Launching the Application
Run the Boot jar or build process using Maven Wrapper:
*   **On Linux / macOS:**
    ```bash
    ./mvnw spring-boot:run
    ```
*   **On Windows:**
    ```cmd
    mvnw.cmd spring-boot:run
    ```
The application will start on port `8080`.

---

## Running Tests

Automated tests include Mockito service unit tests and Spring MockMvc integration tests.

*   **On Linux / macOS:**
    ```bash
    ./mvnw clean test
    ```
*   **On Windows:**
    ```cmd
    mvnw.cmd clean test
    ```

---

## Packaging & Deployment

To package the application into a standalone executable JAR:
*   **On Linux / macOS:**
    ```bash
    ./mvnw clean package
    ```
*   **On Windows:**
    ```cmd
    mvnw.cmd clean package
    ```

Once packaged, the executable JAR will be generated in the `target/` folder. You can execute it directly:
```bash
java -jar target/employee-management-system-0.0.1-SNAPSHOT.jar
```

---

## Running with Docker & Docker Compose

This is the recommended setup as it provisions both the MySQL database and the Java application inside isolated containers.

### Multi-stage Dockerfile Overview
The project features a **multi-stage Docker build** located in the root [Dockerfile](file:///c:/Users/acer/Documents/projects/employee-management-system/Dockerfile). 
1.  **Build Stage**: Uses `maven:3.9-eclipse-temurin-17-alpine` to compile and package the application from source, meaning you don't even need Java or Maven installed on the host.
2.  **Run Stage**: Pulls a lightweight JRE runtime (`eclipse-temurin:17-jre-alpine`), copies only the built JAR, and starts the JVM. This minimizes the image size (approx. 180MB) and reduces the security attack surface.

### Step-by-Step Execution

1.  **Build and Start Containers** (Detached Mode):
    ```bash
    docker compose up -d --build
    ```
    *This builds the Spring Boot app container and downloads the MySQL 8.0 image, starting both services in the background.*

2.  **Check Container Status**:
    ```bash
    docker compose ps
    ```
    *Due to `depends_on` health conditions, the `app` container waits for the MySQL `db` container to pass its health check ping (`mysqladmin ping`) before executing.*

3.  **Inspect Logs**:
    ```bash
    docker compose logs -f app
    ```

4.  **Stop and Clean Containers & Volumes**:
    ```bash
    docker compose down -v
    ```
    *`-v` deletes the database volume, giving you a completely fresh state next time.*

---

## API Documentation & Examples

Use the following `curl` command templates to perform API operations.

### 1. Add Employee (POST)
Creates a new record. Business rules require a unique email, positive salary, and formatted phone number (10-15 digits).
```bash
curl -X POST http://localhost:8080/api/employees \
     -H "Content-Type: application/json" \
     -d '{
       "firstName": "Rahul",
       "lastName": "Sharma",
       "email": "rahul.sharma@example.com",
       "phone": "9876543210",
       "department": "IT",
       "designation": "Software Engineer",
       "salary": 50000.0,
       "joiningDate": "2026-08-18"
     }'
```
**Response (201 Created):**
```json
{
  "id": 1,
  "firstName": "Rahul",
  "lastName": "Sharma",
  "email": "rahul.sharma@example.com",
  "phone": "9876543210",
  "department": "IT",
  "designation": "Software Engineer",
  "salary": 50000.0,
  "joiningDate": "2026-08-18"
}
```

### 2. Get All Employees (GET)
```bash
curl -X GET http://localhost:8080/api/employees
```
**Response (200 OK):**
```json
[
  {
    "id": 1,
    "firstName": "Rahul",
    "lastName": "Sharma",
    "email": "rahul.sharma@example.com",
    "phone": "9876543210",
    "department": "IT",
    "designation": "Software Engineer",
    "salary": 50000.0,
    "joiningDate": "2026-08-18"
  }
]
```

### 3. Get Employee By ID (GET)
```bash
curl -X GET http://localhost:8080/api/employees/1
```

### 4. Search by Department (GET)
Partial, case-insensitive match on department name.
```bash
curl -X GET http://localhost:8080/api/employees/department/it
```

### 5. Search by Name (GET)
Partial, case-insensitive query matching first name or last name.
```bash
curl -X GET http://localhost:8080/api/employees/search?name=Rahul
```

### 6. Update Employee (PUT)
Updates an existing employee. Email uniqueness checks are evaluated against all other existing user profiles.
```bash
curl -X PUT http://localhost:8080/api/employees/1 \
     -H "Content-Type: application/json" \
     -d '{
       "firstName": "Rahul",
       "lastName": "Sharma",
       "email": "rahul.new@example.com",
       "phone": "9876543210",
       "department": "Engineering",
       "designation": "Senior Engineer",
       "salary": 75000.0,
       "joiningDate": "2026-08-18"
     }'
```

### 7. Delete Employee (DELETE)
```bash
curl -X DELETE http://localhost:8080/api/employees/1
```
**Response (244 No Content):** HTTP 204.

---

## Health Check & Monitoring

This project exposes system health metadata using **Spring Boot Actuator** at:
```bash
curl http://localhost:8080/actuator/health
```

**Response (200 OK):**
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "MySQL",
        "validationQuery": "isValid()"
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 511082487808,
        "free": 302094200832,
        "threshold": 10485760
      }
    },
    "ping": {
      "status": "UP"
    }
  }
}
```
*If MySQL goes down, the database component and overall status will toggle to `DOWN` (HTTP 503 Service Unavailable), which is standard for Kubernetes/AWS load balancers to trigger automatic container restarts.*

---

## DevOps Interview Talking Points

If you are explaining this project in a **DevOps / fresher engineer interview**, highlight these configurations to show you understand real-world systems engineering:

1.  **Multi-Stage Docker Builds**:
    *   *Explain*: "I didn't just pack the JAR. I used a two-stage Dockerfile. Stage 1 compiles the Java code inside a container. Stage 2 copies the packaged JAR into a bare-bones Alpine JRE image. This keeps the final image size extremely small and eliminates build-tool security vulnerabilities in production."
2.  **Container Dependency Orchestration**:
    *   *Explain*: "The application cannot start until MySQL is ready to accept connections. In the `docker-compose.yml`, I configured a DB `healthcheck` utilizing `mysqladmin ping`. The Java application specifies `depends_on: db: condition: service_healthy` so it won't crash-loop on startup while waiting for the database port."
3.  **Environment Variable Injection**:
    *   *Explain*: "I followed the *Twelve-Factor App* methodology. All database credentials and properties are injected via environment variables at runtime with sensible default fallbacks. Hardcoded passwords are excluded from Git by design, and `application-example.properties` serves as a blueprint."
4.  **Health Checks & Liveness Probes**:
    *   *Explain*: "I included `Spring Boot Actuator` and exposed the `/actuator/health` endpoint. It queries the database dynamically. If this app were deployed to Kubernetes or AWS ECS, the health check would serve as a liveness/readiness probe to manage traffic."

---

## Troubleshooting

### Issue: "Dialect / Driver not found" or "Connection Refused"
*   **Cause**: MySQL server is not running on the expected host/port, or database `employeedb` has not been created.
*   **Fix**: Verify your credentials and ensure the database exists. If running on host, check if MySQL service is running. If running Compose, verify logs via `docker compose logs db`.

### Issue: Validation errors showing in response but user wants cleaner format
*   **Cause**: The controller interceptor handles `MethodArgumentNotValidException`.
*   **Behavior**: Inspect the `validationErrors` map in the HTTP 400 response body to pinpoint exact properties causing failure.

---

## Future Improvements
*   **Add Database Migration Tool**: Integrate Liquibase or Flyway to version-control the MySQL schema rather than using `hibernate.ddl-auto=update` in production.
*   **API Security**: Secure the endpoints using JWT token authentication (Spring Security).
*   **API Documentation**: Integrate OpenAPI / Swagger-UI for interactive documentation.
*   **CI/CD Pipeline**: Add a GitHub Actions workflow to run `./mvnw clean test`, build the Docker image, and push it to Docker Hub on every commit.
