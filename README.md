# Mini Banking API

[![Tests](https://github.com/ahmad-youness-2005/mini-banking/actions/workflows/tests.yml/badge.svg)](https://github.com/ahmad-youness-2005/mini-banking/actions/workflows/tests.yml)

Mini Banking API is a small banking-style backend application built with Spring Boot. I built it to practice backend concepts that are common in finance-related applications, such as authentication, account ownership, balance updates, transfers, transaction history, validation, and clean error handling.

This is a portfolio project, not a production banking platform. I intentionally kept the scope focused so I could spend more time on the backend logic, security, testing, and project structure instead of adding too many features.

## Why I Built This Project

I wanted to build a backend project that goes beyond simple CRUD operations.

Most beginner backend projects only create, update, delete, and list records. With this project, I wanted to practice logic that has more rules around it, especially money-related operations. For example, a user should not be able to withdraw more than their balance, transfer from another user's account, or create invalid transactions.

The goal was to build something small, but structured in a way that feels close to a real backend service.

## What This Project Covers

- User registration and login
- JWT-based authentication
- Account creation
- Deposits
- Withdrawals
- Transfers between accounts
- Transaction history
- Account ownership checks
- Validation for incoming requests
- Consistent JSON error responses
- Unit and controller tests for core backend logic
- Docker Compose setup for one-command local deployment

## What I Learned

While building this project, I practiced:

- Organizing a Spring Boot project using a layered architecture
- Securing APIs with Spring Security and JWT
- Using DTOs instead of exposing entities directly
- Validating request bodies with Bean Validation
- Working with PostgreSQL using Spring Data JPA and Hibernate
- Handling balances and transaction amounts with `BigDecimal`
- Adding ownership checks before allowing account operations
- Using `@Transactional` for operations that update balances
- Using optimistic locking (`@Version`) so two requests can't overwrite the same balance
- Writing unit tests with JUnit 5 and Mockito
- Returning clean error responses from a global exception handler

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Security
- JWT
- Spring Data JPA
- Hibernate
- PostgreSQL
- H2 Database for tests
- Swagger / OpenAPI
- Docker & Docker Compose
- JUnit 5
- Mockito

## Features

### Authentication

Users can register and log in. After login, the API returns a JWT token that must be sent with protected requests.

### Accounts

Authenticated users can create and view their own accounts. Account access is protected so users cannot manage accounts that do not belong to them.

### Deposits and Withdrawals

Users can deposit and withdraw money from their own accounts. The app validates the amount and prevents invalid operations such as zero, negative, or over-balance withdrawals.

### Transfers

Users can transfer money from one of their accounts to another account. The transfer logic checks account ownership, receiver account existence, and available balance.

### Transaction History

Each money operation creates a transaction record. Users can view their account transaction history with balance snapshots.

## API Endpoints

| Method | Endpoint                                     | Auth Required | Description                       |
| ------ | -------------------------------------------- | ------------- | --------------------------------- |
| POST   | `/api/auth/register`                         | No            | Register a new user               |
| POST   | `/api/auth/login`                            | No            | Log in and receive a JWT token    |
| POST   | `/api/accounts`                              | Yes           | Create a new account              |
| GET    | `/api/accounts`                              | Yes           | Get authenticated user's accounts |
| GET    | `/api/accounts/{accountNumber}`              | Yes           | Get account details               |
| POST   | `/api/accounts/{accountNumber}/deposit`      | Yes           | Deposit money                     |
| POST   | `/api/accounts/{accountNumber}/withdraw`     | Yes           | Withdraw money                    |
| POST   | `/api/transfers`                             | Yes           | Transfer money between accounts   |
| GET    | `/api/accounts/{accountNumber}/transactions` | Yes           | Get account transaction history   |

## Getting Started

You can run the project with Docker (fastest) or locally with Java and PostgreSQL.

### Option 1: Run with Docker (Recommended)

**Requirements:** Docker Desktop (or Docker Engine + Docker Compose)

1. Start the app and PostgreSQL:

```bash
docker compose up --build
```

The first run builds the Spring Boot image and may take a few minutes. After that, the API is available at:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

2. Stop the containers:

```bash
docker compose down
```

To remove the database volume as well:

```bash
docker compose down -v
```

**Docker notes:**

- The app waits for PostgreSQL to be healthy before starting.
- Default credentials are provided in `docker-compose.yml` for local use only.
- Override settings by creating a `.env` file in the project root (see table below).
- Inside Docker, the app connects to the database at `jdbc:postgresql://db:5432/minibanking` — not `localhost`.

### Option 2: Run Locally

**Requirements:**

- Java 17+
- PostgreSQL 14+
- Maven Wrapper included in the project (`./mvnw`)

1. Create a PostgreSQL database:

```sql
CREATE DATABASE minibanking;
```

2. Copy the environment template:

```bash
cp .env.example .env
```

3. Fill in your local database values:

```env
DB_URL=jdbc:postgresql://localhost:5432/minibanking
DB_USERNAME=postgres
DB_PASSWORD=postgres
JWT_SECRET=your-local-secret-at-least-32-characters
JWT_EXPIRATION_MS=86400000
DDL_AUTO=update
```

4. Export the environment variables:

```bash
export $(grep -v '^#' .env | xargs)
```

5. Run the application:

```bash
./mvnw spring-boot:run
```

The API will be available at:

```text
http://localhost:8080
```

Swagger UI will be available at:

```text
http://localhost:8080/swagger-ui.html
```

## Environment Variables

### Application (local or Docker)

| Variable            | Required | Description                                 |
| ------------------- | -------- | ------------------------------------------- |
| `DB_URL`            | Yes      | PostgreSQL JDBC connection URL              |
| `DB_USERNAME`       | Yes      | Database username                           |
| `DB_PASSWORD`       | Yes      | Database password                           |
| `JWT_SECRET`        | Yes      | Secret key used to sign JWT tokens (min 32 characters) |
| `JWT_EXPIRATION_MS` | No       | JWT expiration time in milliseconds         |
| `DDL_AUTO`          | No       | Hibernate schema mode for local development |
| `SERVER_PORT`       | No       | HTTP port (default: `8080`)                 |

### Docker Compose only (optional overrides)

| Variable            | Default      | Description                    |
| ------------------- | ------------ | ------------------------------ |
| `POSTGRES_DB`       | `minibanking`| PostgreSQL database name       |
| `POSTGRES_USER`     | `postgres`   | PostgreSQL username            |
| `POSTGRES_PASSWORD` | `postgres`   | PostgreSQL password            |
| `DB_PORT`           | `5432`       | Host port mapped to PostgreSQL |

Do not commit a real `.env` file. Use `.env.example` only as a template.

## Database Notes

For local development, this project uses:

```properties
spring.jpa.hibernate.ddl-auto=update
```

This is convenient while developing because Hibernate can update the schema automatically.

For production, I would replace this with Flyway or Liquibase migrations so database changes are versioned and easier to review.

## Run Tests

The test setup uses an in-memory H2 database.

Run all tests:

```bash
./mvnw test
```

Build the project:

```bash
./mvnw clean package
```

## API Examples

### Register

Request:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "ahmad-younes",
    "email": "ahmad@example.com",
    "password": "password123"
  }'
```

Example response:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "username": "ahmad-younes"
}
```

### Login

Request:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "ahmad-younes",
    "password": "password123"
  }'
```

Example response:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "username": "ahmad-younes"
}
```

Save the token:

```bash
export TOKEN="paste-token-here"
```

### Create Account

Request:

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Authorization: Bearer $TOKEN"
```

Example response:

```json
{
  "accountNumber": "4829103746",
  "balance": 0.00,
  "ownerUsername": "ahmad-younes",
  "createdAt": "2026-06-28T12:00:00Z"
}
```

### Deposit

Request:

```bash
curl -X POST http://localhost:8080/api/accounts/4829103746/deposit \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 500.00,
    "description": "Initial deposit"
  }'
```

Example response:

```json
{
  "id": 1,
  "accountNumber": "4829103746",
  "type": "DEPOSIT",
  "amount": 500.00,
  "balanceAfter": 500.00,
  "relatedAccountNumber": null,
  "description": "Initial deposit",
  "timestamp": "2026-06-28T12:05:00Z"
}
```

### Withdraw

Request:

```bash
curl -X POST http://localhost:8080/api/accounts/4829103746/withdraw \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "description": "ATM withdrawal"
  }'
```

Example response:

```json
{
  "id": 2,
  "accountNumber": "4829103746",
  "type": "WITHDRAW",
  "amount": 100.00,
  "balanceAfter": 400.00,
  "relatedAccountNumber": null,
  "description": "ATM withdrawal",
  "timestamp": "2026-06-28T12:10:00Z"
}
```

### Transfer

Request:

```bash
curl -X POST http://localhost:8080/api/transfers \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "fromAccountNumber": "4829103746",
    "toAccountNumber": "1092837465",
    "amount": 50.00,
    "description": "Payment to friend"
  }'
```

Example response:

```json
{
  "id": 4,
  "accountNumber": "1092837465",
  "type": "TRANSFER_IN",
  "amount": 50.00,
  "balanceAfter": 50.00,
  "relatedAccountNumber": "4829103746",
  "description": "Payment to friend",
  "timestamp": "2026-06-28T12:15:00Z"
}
```

> The transfer response represents the receiver-side transaction record. The sender-side `TRANSFER_OUT` record can be viewed in the sender account transaction history.

### Transaction History

Request:

```bash
curl "http://localhost:8080/api/accounts/4829103746/transactions?page=0&size=20" \
  -H "Authorization: Bearer $TOKEN"
```

Example response:

```json
{
  "content": [
    {
      "id": 3,
      "accountNumber": "4829103746",
      "type": "TRANSFER_OUT",
      "amount": 50.00,
      "balanceAfter": 350.00,
      "relatedAccountNumber": "1092837465",
      "description": "Payment to friend",
      "timestamp": "2026-06-28T12:15:00Z"
    },
    {
      "id": 2,
      "accountNumber": "4829103746",
      "type": "WITHDRAW",
      "amount": 100.00,
      "balanceAfter": 400.00,
      "relatedAccountNumber": null,
      "description": "ATM withdrawal",
      "timestamp": "2026-06-28T12:10:00Z"
    }
  ],
  "totalElements": 2,
  "totalPages": 1,
  "size": 20,
  "number": 0
}
```

Replace the account numbers with values returned by your own API.

## Error Response Format

Errors are returned in a consistent JSON format.

Example:

```json
{
  "timestamp": "2026-06-28T12:00:00Z",
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "Insufficient balance to complete this transaction",
  "fieldErrors": null
}
```

Common status codes:

| Status | Meaning                                   |
| ------ | ----------------------------------------- |
| `400`  | Validation failed                         |
| `401`  | Missing or invalid authentication         |
| `403`  | User is not allowed to access the account |
| `404`  | User or account was not found             |
| `409`  | Username or email already exists, or the account was changed by another request at the same time (retry) |
| `422`  | Transaction cannot be completed           |
| `500`  | Unexpected server error                   |

## Project Structure

```text
.
├── Dockerfile
├── docker-compose.yml
├── postman/
└── src/main/java/com/ahmadyounes/minibanking/
    ├── config/
    ├── controller/
    ├── dto/
    ├── entity/
    ├── exception/
    ├── repository/
    ├── security/
    └── service/
```

The project follows a simple layered structure:

- `controller`: receives HTTP requests and returns responses
- `service`: contains the business logic
- `repository`: handles database access
- `entity`: maps Java objects to database tables
- `dto`: defines request and response objects
- `security`: contains JWT and Spring Security logic
- `exception`: contains custom exceptions and global error handling
- `config`: contains application configuration

## Testing Focus

The most important tests are around the banking logic, especially:

- successful deposit
- successful withdrawal
- successful transfer
- insufficient balance
- zero or negative amounts
- account not found
- user not found
- unauthorized account access

These tests are important because the main value of the project is in the business rules, not only the endpoints.

## Notes

A few things I would improve in a larger version:

- Add Flyway or Liquibase migrations
- Add refresh tokens
- Add role-based admin endpoints
- Add integration tests with Testcontainers
- Add pagination and filtering improvements for transactions
- Add audit logging for sensitive operations