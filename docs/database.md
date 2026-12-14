# Database Documentation

## Overview

The backend uses **PostgreSQL** as its relational database and **Spring Data JPA / Hibernate** as its persistence layer.

| Setting | Value |
|---|---|
| Database engine | PostgreSQL |
| Database name used by the local configuration | `ecommerce` |
| JDBC driver | PostgreSQL JDBC driver (runtime dependency) |
| ORM / persistence | Hibernate through Spring Data JPA |
| Schema management currently configured | Hibernate `ddl-auto=update` |
| Application | Spring Boot 3.5.3, Java 17 |

## Create a local database

Connect to PostgreSQL as an administrator and run:

```sql
CREATE DATABASE ecommerce;
```

Then configure the environment variables described below before starting the application.

## Connection configuration

The application reads its database connection from environment variables:

| Environment variable | Purpose | Local example |
|---|---|---|
| `DB_URL` | JDBC connection URL | `jdbc:postgresql://localhost:5432/ecommerce` |
| `DB_USERNAME` | PostgreSQL username | `postgres` |
| `DB_PASSWORD` | PostgreSQL password | Set your own local password |

The application also reads `JWT_SECRET` for signing authentication tokens. Keep this value private and use a strong secret.

Example for macOS/Linux:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/ecommerce"
export DB_USERNAME="postgres"
export DB_PASSWORD="your-local-password"
export JWT_SECRET="replace-with-a-long-random-secret"
./mvnw spring-boot:run
```

For Windows PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/ecommerce"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your-local-password"
$env:JWT_SECRET="replace-with-a-long-random-secret"
./mvnw.cmd spring-boot:run
```

## Persistence and schema lifecycle

- JPA entities are maintained in the backend model package (`com.ecommerce.project.model`).
- Spring Data repositories provide database access.
- Hibernate is currently configured with `spring.jpa.hibernate.ddl-auto=update`. This allows Hibernate to update the schema based on mapped entities when the application starts.
- No Flyway or Liquibase migration dependency is currently declared in the Maven build. For a shared or production database, introduce versioned migrations and review schema changes rather than relying on automatic schema updates.
- Do not run destructive schema-generation settings such as `create` or `create-drop` against data you need to keep.

## Domain data represented by the backend

The API currently exposes these persistence-related business areas:

- Users and roles (USER, SELLER, ADMIN)
- Product catalogue
- Product categories
- Shopping carts and cart items
- Customer addresses
- Orders and payment-related details

The exact table names, columns, constraints, indexes and foreign-key mappings should be taken from the current JPA entity annotations. This document intentionally does not guess physical table names or column definitions. Update this section and add an ER diagram after reviewing all entity classes.

## Schema inspection

You can inspect the schema created by Hibernate using a database client such as pgAdmin or DBeaver. In PostgreSQL, list tables with:

```sql
\\dt
```

Inspect a table definition in the `psql` client with:

```sql
\\d+ table_name
```

## Security notes

- Never commit database passwords, JWT signing keys, access tokens, or production connection strings.
- Use separate credentials for local development, testing and production.
- If a credential has ever been committed to Git, changing the file is not enough: rotate the credential at its source. Consider the old value compromised, including in repository history and clones.
- Do not commit production database dumps or real customer data.
