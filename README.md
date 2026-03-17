# Payment Processing API

A production-grade RESTful API for managing payment gateway workflows, built with Spring Boot, Java 17, and PostgreSQL.

## Architecture

This project follows **Layered Clean Architecture** principles:

- **Controller**: REST API endpoints and request validation.
- **Service**: Core business logic and state machine transitions.
- **Repository**: Data access layer using Spring Data JPA.
- **Model**: JPA Entities representing the domain.
- **DTO**: Data Transfer Objects for decoupled API communication.
- **Exception**: Centralized error handling and custom exceptions.
- **Security**: Basic authentication with Spring Security.
- **Config**: Externalized configuration for Swagger/OpenAPI.

## Tech Stack

- **Java 17+**
- **Spring Boot 3.2.x** (Web, Data JPA, Security, Validation, Actuator)
- **PostgreSQL** (Main Database)
- **H2** (In-memory database for testing)
- **Lombok** (Boilerplate reduction)
- **OpenAPI / Swagger UI** (API Documentation)
- **JUnit 5 / Mockito** (Testing)
- **Docker & Docker Compose** (Containerization)

## How to Run

### Prerequisites

- Java 17+
- Maven
- Docker & Docker Compose (optional)

### Running with Docker Compose (Recommended)

1. Clone the repository.
2. Run the following command in the project root:
   ```bash
   docker-compose up --build
   ```
3. The API will be available at `http://localhost:8080`.

### Running Locally (Development)

1. Ensure you have a running PostgreSQL instance (or change `application.properties` to use H2).
2. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

## API Documentation

Once the application is running, you can access the Swagger UI at:
`http://localhost:8080/swagger-ui.html`

## Example API Requests

All requests require **Basic Authentication**:
- **Username**: `admin`
- **Password**: `admin`

### 1. Create a Payment
**POST** `/payments`
```json
{
  "amount": 150.50,
  "currency": "USD"
}
```

### 2. Authorize a Payment
**POST** `/payments/{id}/authorize`

### 3. Confirm a Payment
**POST** `/payments/{id}/confirm`

### 4. Cancel a Payment
**POST** `/payments/{id}/cancel`

### 5. Get Payment Details
**GET** `/payments/{id}`

### 6. List All Payments
**GET** `/payments`

## Business Rules & State Machine

The system enforces strict state transitions:

- `CREATED` -> Only can go to `AUTHORIZED` or `CANCELLED`.
- `AUTHORIZED` -> Only can go to `CONFIRMED` or `CANCELLED`.
- `CONFIRMED`, `FAILED`, `CANCELLED` -> Final states, no further transitions allowed.
