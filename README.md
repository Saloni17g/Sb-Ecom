# Spring Boot E-Commerce REST API

A RESTful backend for an e-commerce application built with Java 17 and Spring Boot 3.5.3. It uses PostgreSQL and Spring Data JPA for persistence, and Spring Security with JWT for authentication and authorization.

## Features

- User registration, sign-in and sign-out.
- JWT authentication using an HTTP cookie and role-based access for USER, SELLER and ADMIN.
- Product catalogue with create, update, delete, image upload, keyword search, category filtering, pagination and sorting.
- Category management.
- Shopping cart operations: add products, update quantities, view cart and remove items.
- Customer address management.
- Order placement with address and payment-method details, including payment-gateway reference/status fields.
- DTO-based API contracts, request validation and centralized exception handling.
- OpenAPI/Swagger documentation.

## Technology stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5.3 |
| REST APIs | Spring Web |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL |
| Security | Spring Security, JJWT 0.12.6 |
| Validation | Jakarta Bean Validation |
| Mapping | ModelMapper |
| Utilities | Lombok |
| API documentation | Springdoc OpenAPI 2.8.9 |
| Build | Maven |

## Project structure

    src/main/java/com/ecommerce/project
    ├── config/          # Application configuration and constants
    ├── controller/      # REST API controllers
    ├── exceptions/      # Custom exceptions and global handler
    ├── model/           # JPA entities
    ├── payLoad/         # DTOs and response models
    ├── repositories/    # Spring Data repositories
    ├── security/         # Security configuration and JWT support
    ├── service/         # Business logic
    └── util/            # Authentication utilities

    src/main/resources/
    └── application.properties

## Getting started

### Prerequisites

- JDK 17+
- PostgreSQL
- Maven 3.6+ (or use the included Maven wrapper)

### 1. Clone the repository

    git clone https://github.com/Saloni17g/Sb-Ecom.git
    cd Sb-Ecom

### 2. Create the database

Create a PostgreSQL database named ecommerce:

    CREATE DATABASE ecommerce;

### 3. Configure the application

Update src/main/resources/application.properties with your local database details and a strong, private JWT signing secret.

Example configuration (use your own values):

    spring.application.name=sb-ecom
    spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce
    spring.datasource.username=YOUR_DB_USERNAME
    spring.datasource.password=YOUR_DB_PASSWORD
    spring.jpa.hibernate.ddl-auto=update
    spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
    spring.app.jwtSecret=YOUR_BASE64_ENCODED_JWT_SECRET
    spring.app.jwtExpirationMs=30000000
    spring.app.jwtCookieName=springBootEcom

Never commit real passwords, tokens or signing secrets. For production, externalize secrets and use a managed database migration strategy.

### 4. Run the application

macOS/Linux:

    ./mvnw spring-boot:run

Windows:

    mvnw.cmd spring-boot:run

Build and run the JAR:

    ./mvnw clean package
    java -jar target/sb-ecom-0.0.1-SNAPSHOT.jar

The application uses port 8080 by default.

## Database

Database setup, environment variables, persistence configuration and schema notes are documented in [docs/database.md](docs/database.md). Copy the variable names from [.env.example](.env.example) into your local environment and provide your own values. Do not commit real credentials.

## API overview

| Feature | Method | Endpoint |
|---|---|---|
| Register | POST | /api/auth/signup |
| Sign in | POST | /api/auth/signin |
| Current user | GET | /api/auth/user |
| Sign out | POST | /api/auth/signOut |
| Browse products | GET | /api/public/products |
| Products by category | GET | /api/public/categories/{categoryId}/products |
| Search products | GET | /api/public/products/keyword/{keyword} |
| Create product | POST | /api/admin/categories/{categoryId}/product |
| Update/delete product | PUT / DELETE | /api/admin/products/{productId} |
| List categories | GET | /api/public/categories |
| Cart | GET | /api/carts |
| Add item to cart | POST | /api/carts/products/{productId}/quantity/{quantity} |
| Addresses | GET / POST | /api/addresses |
| Place order | POST | /api/order/users/payments/{paymentMethod} |

Product listing supports pageNumber, pageSize, sortBy and sortOrder parameters, plus optional keyword and category filters. Some endpoints require authentication and/or specific roles; see the security configuration for access rules.

## API documentation

Once the application is running, open:

- http://localhost:8080/swagger-ui.html
- http://localhost:8080/swagger-ui/index.html

## Tests

Run the test suite:

    ./mvnw test

## Potential next steps

- Add integration tests for end-to-end customer journeys.
- Introduce Flyway or Liquibase database migrations.
- Externalize secrets and environment-specific configuration.
- Add Docker Compose for repeatable local development.

## Author

**Saloni Goyal**

[GitHub – Saloni17g](https://github.com/Saloni17g)
