# Personal Finance Manager

A RESTful API built with Spring Boot for managing personal finances. Supports user registration, transaction tracking, savings goals, and financial reports.

## Tech Stack

- Java 17
- Spring Boot 3.2
- Spring Security (JWT authentication)
- Spring Data JPA + Hibernate
- H2 (local dev) / PostgreSQL (production)
- Swagger UI for API documentation

## Getting Started

### Prerequisites
- Java 17+
- Gradle 8+ (or use the included wrapper)

### Run Locally

```bash
./gradlew bootRun
```

The app starts on `http://localhost:8080`

- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:financedb`)

### Build JAR

```bash
./gradlew bootJar
java -jar build/libs/finance-manager-1.0.0.jar
```

## API Endpoints

### Auth (public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | Login & get JWT token |

### Transactions (requires JWT)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/transactions` | List transactions (filterable) |
| POST | `/api/transactions` | Add a transaction |
| GET | `/api/transactions/{id}` | Get single transaction |
| PUT | `/api/transactions/{id}` | Update transaction |
| DELETE | `/api/transactions/{id}` | Delete transaction |

### Savings Goals (requires JWT)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/goals` | List goals |
| POST | `/api/goals` | Create goal |
| GET | `/api/goals/{id}` | Get single goal |
| PUT | `/api/goals/{id}` | Update goal |
| DELETE | `/api/goals/{id}` | Delete goal |

### Reports (requires JWT)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/reports/monthly-summary?month=YYYY-MM` | Monthly income/expense summary |
| GET | `/api/reports/category-summary?month=YYYY-MM` | Spending by category |

## Sample Usage

### Register
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"john","email":"john@example.com","password":"pass123"}'
```

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"pass123"}'
```

### Add Transaction
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Authorization: Bearer <your-token>" \
  -H "Content-Type: application/json" \
  -d '{"amount":500,"type":"EXPENSE","category":"Food","description":"Groceries","date":"2025-05-20"}'
```

## Deployment

Deployed on Render using Docker. Set these env vars on Render:

- `SPRING_PROFILES_ACTIVE=prod`
- `SPRING_DATASOURCE_URL` — PostgreSQL JDBC URL
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET` — a long random string for signing tokens
