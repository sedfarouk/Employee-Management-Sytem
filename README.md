# Employee Management REST API

A Spring Boot 3 / Java 21 REST API for managing employees, with JWT authentication,
role-based authorization (ADMIN / HR / EMPLOYEE), PostgreSQL persistence, bean
validation, global exception handling, and OpenAPI/Swagger documentation.

## Prerequisites

- JDK 21
- Maven 3.9+ (or use the included `mvnw` wrapper, if you generate one with `mvn -N wrapper:wrapper`)
- PostgreSQL running locally, with a database created for this app:

```sql
CREATE DATABASE employee_management;
```

## Configuration

Connection and JWT settings are externalized in `src/main/resources/application.yml`
and can be overridden with environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `employee_management` | Database name |
| `DB_USERNAME` | `postgres` | Database user |
| `DB_PASSWORD` | `postgres` | Database password |
| `JWT_SECRET` | (dev default, base64) | HMAC signing key — **override in production** |
| `JWT_ACCESS_EXPIRATION_MS` | `3600000` (1h) | Access token lifetime |
| `JWT_REFRESH_EXPIRATION_MS` | `604800000` (7d) | Refresh token lifetime |
| `ADMIN_USERNAME` / `ADMIN_PASSWORD` / `ADMIN_EMAIL` | `admin` / `Admin@12345` / `admin@company.com` | Seeded default ADMIN account |

Hibernate is configured with `ddl-auto: update`, so tables are created/updated
automatically on startup — no separate migration step is required for local dev.

On first startup, a default `ADMIN` user is seeded automatically (see table above).
Public self-registration (`POST /api/auth/register`) always creates `EMPLOYEE`-role
accounts, by design, to prevent privilege escalation through an open endpoint;
promote users to `HR`/`ADMIN` directly in the `users` table if needed.

## Running

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI spec: `http://localhost:8080/v3/api-docs`

## Running tests

```bash
mvn test
```

Tests run against an in-memory H2 database (`application-test.yml`), so no
PostgreSQL instance is required to run the test suite.

## Authentication flow

```bash
# Register (always created as EMPLOYEE)
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"jdoe","password":"password123","email":"jdoe@company.com"}'

# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@12345"}'

# Use the returned accessToken as a Bearer token
curl http://localhost:8080/api/employees \
  -H "Authorization: Bearer <accessToken>"

# Refresh
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<refreshToken>"}'
```

## Endpoints

| Method | Path | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | public | Register (EMPLOYEE role) |
| POST | `/api/auth/login` | public | Authenticate, get tokens |
| POST | `/api/auth/refresh` | public | Exchange refresh token for new tokens |
| GET | `/api/employees` | authenticated | Paginated employee list (`?page&size&sort`) |
| POST | `/api/employees` | ADMIN, HR | Create employee |
| GET | `/api/employees/{id}` | authenticated | Get employee by ID |
| PUT | `/api/employees/{id}` | ADMIN, HR | Update employee |
| DELETE | `/api/employees/{id}` | ADMIN | Delete employee |
| GET | `/api/employees/search?name=&department=&position=` | authenticated | Search (paginated) |
| GET | `/api/employees/department/{dept}` | authenticated | Employees by department (paginated) |
| PUT | `/api/employees/{id}/promote` | ADMIN, HR | Promote (update position/salary) |

## Project layout

```
src/main/java/com/company/employeemanagement/
├── EmployeeManagementApplication.java
├── config/        SecurityConfig, JwtConfig, SwaggerConfig, DataInitializer
├── controller/     EmployeeController, AuthController
├── dto/            Request/response DTOs
├── entity/         Employee, User, Role
├── repository/     EmployeeRepository, UserRepository, EmployeeSpecifications
├── service/        EmployeeService, AuthService (+ impl/)
├── exception/       GlobalExceptionHandler, custom exceptions
└── security/        JwtTokenProvider, JwtAuthenticationFilter, CustomUserDetailsService
```
