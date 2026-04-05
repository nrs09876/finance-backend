# Finance Dashboard Backend

A Spring Boot REST API for a finance dashboard with JWT authentication and role-based access control.

---

## Tech Stack

| Layer        | Technology                        |
|--------------|-----------------------------------|
| Framework    | Spring Boot 3.2, Java 17          |
| Security     | Spring Security + JWT (jjwt)      |
| Database     | H2 In-Memory (dev) / MySQL (prod) |
| ORM          | Spring Data JPA + Hibernate       |
| Validation   | Jakarta Bean Validation           |
| Build        | Maven                             |

---

## Quick Start

```bash
# 1. Clone & build
mvn clean install -DskipTests

# 2. Run
mvn spring-boot:run

# Server starts at http://localhost:8080
# H2 Console at http://localhost:8080/h2-console
#   JDBC URL: jdbc:h2:mem:financedb   User: sa   Password: (empty)
```

---

## Seed Users (auto-created on startup)

| Username | Password    | Role    |
|----------|-------------|---------|
| admin    | admin123    | ADMIN   |
| analyst  | analyst123  | ANALYST |
| viewer   | viewer123   | VIEWER  |

---

## Role Permissions

| Endpoint Group         | VIEWER | ANALYST | ADMIN |
|------------------------|--------|---------|-------|
| POST /api/auth/**      | ✅     | ✅      | ✅    |
| GET  /api/dashboard/** | ✅     | ✅      | ✅    |
| GET  /api/transactions | ✅     | ✅      | ✅    |
| POST /api/transactions | ❌     | ❌      | ✅    |
| PUT  /api/transactions | ❌     | ❌      | ✅    |
| DELETE /api/transactions | ❌   | ❌      | ✅    |
| GET  /api/users        | ❌     | ❌      | ✅    |
| PATCH /api/users/**    | ❌     | ❌      | ✅    |

---

## API Reference

### Auth

#### Register
```
POST /api/auth/register
Content-Type: application/json

{
  "username": "john",
  "email": "john@example.com",
  "password": "secret123",
  "role": "ANALYST"
}
```

#### Login
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}

Response:
{
  "success": true,
  "data": {
    "token": "eyJhbGci...",
    "username": "admin",
    "email": "admin@finance.com",
    "role": "ADMIN"
  }
}
```

> Use the token in all subsequent requests:
> `Authorization: Bearer <token>`

---

### Transactions

#### List (with filters & pagination)
```
GET /api/transactions?type=INCOME&category=Salary&startDate=2024-01-01&endDate=2024-03-31&page=0&size=10&sort=date,desc
```

#### Get by ID
```
GET /api/transactions/{id}
```

#### Create (ADMIN only)
```
POST /api/transactions
{
  "amount": 5000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2024-04-01",
  "notes": "April salary"
}
```

#### Update (ADMIN only)
```
PUT /api/transactions/{id}
{
  "amount": 5500.00,
  "notes": "Updated amount"
}
```

#### Delete (ADMIN only — soft delete)
```
DELETE /api/transactions/{id}
```

---

### Dashboard

#### Full Summary
```
GET /api/dashboard/summary?year=2024

Response:
{
  "success": true,
  "data": {
    "totalIncome": 17300.00,
    "totalExpenses": 3350.00,
    "netBalance": 13950.00,
    "categoryTotals": {
      "Salary": 16500.00,
      "Freelance": 800.00,
      "Rent": 1200.00,
      "Food": 900.00
    },
    "monthlyTrends": [
      { "year": 2024, "month": 1, "monthName": "JANUARY", "income": 5000, "expenses": 1500 },
      ...
    ],
    "recentTransactions": [ ... ]
  }
}
```

---

### Users (ADMIN only)

```
GET    /api/users                        # List all users (paginated)
GET    /api/users/{id}                   # Get user by ID
PATCH  /api/users/{id}/role              # { "role": "ANALYST" }
PATCH  /api/users/{id}/status            # { "active": false }
DELETE /api/users/{id}                   # Soft deactivate
```

---

## Error Responses

All errors follow this format:
```json
{
  "success": false,
  "message": "Descriptive error message",
  "timestamp": "2024-04-01T10:30:00"
}
```

| HTTP Code | Meaning                        |
|-----------|-------------------------------|
| 400       | Validation error               |
| 401       | Invalid or missing token       |
| 403       | Role not permitted             |
| 404       | Resource not found             |
| 409       | Duplicate username/email       |
| 500       | Internal server error          |

---

## Assumptions & Design Decisions

1. **H2 in-memory database** — used for simplicity. Switch to MySQL/PostgreSQL by updating `application.properties`.
2. **Soft delete** — transactions are flagged `deleted=true` instead of being physically removed. Same for users (set `active=false`).
3. **Roles are fixed** — VIEWER, ANALYST, ADMIN. Role assignment is done at registration or via admin API.
4. **Dates cannot be in the future** — business rule enforced via `@PastOrPresent` validation.
5. **JWT expiry** — 24 hours. Configurable via `app.jwt.expiration-ms` in properties.
6. **Auditing** — `createdAt` and `updatedAt` are auto-managed via Spring Data JPA Auditing.

---

## Switching to MySQL (Production)

1. Add MySQL dependency to `pom.xml`:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

2. Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/financedb
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
```
