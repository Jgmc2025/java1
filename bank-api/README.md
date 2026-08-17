# Bank API

A REST API simulating basic banking operations, built with **Java 21** and **Spring Boot 3**. Developed as a portfolio project to demonstrate backend fundamentals commonly required by digital banks: account management, transactions, data validation, and API documentation.

## Features

- Create bank accounts with an auto-generated account number
- Deposit funds
- Withdraw funds (with insufficient-balance validation)
- Transfer funds between accounts
- Transaction statement per account
- Input validation with clear error messages
- Interactive API documentation (Swagger UI)
- In-memory H2 database (no external setup required)
- Automated tests covering the core business rules

## Tech Stack

- Java 21
- Spring Boot 3.3
- Spring Data JPA
- Spring Validation
- H2 Database (in-memory)
- springdoc-openapi (Swagger UI)
- Lombok
- JUnit 5

## Project Structure

```
src/main/java/com/jgmc/bankapi
├── controller     # REST endpoints
├── service        # Business logic
├── repository     # Spring Data JPA repositories
├── model          # JPA entities (Account, Transaction)
├── dto            # Request/response objects
├── exception      # Custom exceptions + global error handler
└── config
```

## Running the project

### Prerequisites
- Java 21+
- Maven 3.8+ (or use the included `mvnw` wrapper if you generate one)

### Steps

```bash
# Clone the repository
git clone <your-repo-url>
cd bank-api

# Run the application
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`.

### API Documentation

Once running, open:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 Console (dev database): `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:bankdb`
  - Username: `sa` / Password: *(empty)*

## API Endpoints

| Method | Endpoint                          | Description                     |
|--------|------------------------------------|----------------------------------|
| POST   | `/api/accounts`                   | Create a new account            |
| GET    | `/api/accounts`                   | List all accounts               |
| GET    | `/api/accounts/{id}`              | Get account details             |
| POST   | `/api/accounts/{id}/deposit`      | Deposit an amount               |
| POST   | `/api/accounts/{id}/withdraw`     | Withdraw an amount              |
| POST   | `/api/accounts/{id}/transfer`     | Transfer to another account     |
| GET    | `/api/accounts/{id}/statement`    | Get transaction statement       |

### Example requests

**Create account**
```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"ownerName": "João Gabriel", "initialBalance": 100.00}'
```

**Deposit**
```bash
curl -X POST http://localhost:8080/api/accounts/{id}/deposit \
  -H "Content-Type: application/json" \
  -d '{"amount": 50.00}'
```

**Transfer**
```bash
curl -X POST http://localhost:8080/api/accounts/{id}/transfer \
  -H "Content-Type: application/json" \
  -d '{"toAccountNumber": "123456789", "amount": 20.00}'
```

## Running tests

```bash
mvn test
```

## Author

João Gabriel Medeiros Caldas
[LinkedIn](https://www.linkedin.com/in/joão-gabriel-medeiros-caldas) · [GitHub](https://github.com/Jgmc2025)
