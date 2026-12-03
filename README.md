# project2-api

REST API for a craft-workshop web application. It serves the product catalogue and stores simulated orders. The server is built with Kotlin and Spring Boot and persists data in PostgreSQL.

## Tech stack

- Kotlin 2.4.21 (JVM)
- Spring Boot 4.2.0
- JDK 25 (Gradle toolchain)
- PostgreSQL 14 or later
- Flyway for schema creation and seed data
- Gradle with the Kotlin DSL

## Dependencies

### Plugins

| Plugin | Version | Purpose |
|---|---|---|
| `kotlin("jvm")` | 2.4.21 | Kotlin compilation |
| `kotlin("plugin.spring")` | 2.4.21 | Opens Spring-annotated classes |
| `kotlin("plugin.jpa")` | 2.4.21 | No-arg constructors for JPA entities |
| `org.springframework.boot` | 4.2.0 | Packaging and `bootRun` |
| `io.spring.dependency-management` | 1.1.7 | Dependency version management |

### Runtime dependencies

| Dependency | Purpose |
|---|---|
| `spring-boot-starter-webmvc` | REST controllers, JSON handling, error handling |
| `spring-boot-starter-data-jpa` | Hibernate and Spring Data JPA |
| `spring-boot-starter-validation` | Bean validation |
| `spring-boot-starter-flyway` | Runs migrations on startup |
| `flyway-database-postgresql` | Flyway support for PostgreSQL |
| `kotlin-reflect` | Kotlin reflection for Spring and JPA |
| `jackson-module-kotlin` | Kotlin support for JSON serialization |
| `postgresql` (runtime only) | JDBC driver |

### Test dependencies

| Dependency | Purpose |
|---|---|
| `spring-boot-starter-data-jpa-test` | JPA test slice |
| `spring-boot-starter-flyway-test` | Flyway test support |
| `spring-boot-starter-validation-test` | Validation test support |
| `spring-boot-starter-webmvc-test` | MockMvc and web test slice |
| `kotlin-test-junit5` | Kotlin test assertions with JUnit 5 |
| `junit-platform-launcher` (runtime only) | JUnit platform launcher |

## Prerequisites

- JDK 25
- PostgreSQL 14 or later
- Git

Use the Gradle wrapper (`./gradlew`) included with the project. If the wrapper is missing, run `gradle wrapper` once to generate it.

## Database setup

Create the database user and database as a PostgreSQL superuser:

```sql
CREATE USER project2 WITH PASSWORD 'change-me';
CREATE DATABASE project2_db OWNER project2;
```

Flyway creates the schema and loads the seed data on the first application start. See [Database migrations](#database-migrations).

## Configuration

The application reads its settings from environment variables. The file `src/main/resources/application.properties` maps them to Spring properties.

| Environment variable | Spring property | Required | Example | Description |
|---|---|---|---|---|
| `DB_HOST` | `spring.datasource.url` (host) | Yes | `localhost` | PostgreSQL host |
| `DB_PORT` | `spring.datasource.url` (port) | Yes | `5432` | PostgreSQL port |
| `DB_NAME` | `spring.datasource.url` (database) | Yes | `project2_db` | Database name |
| `DB_USER` | `spring.datasource.username` | Yes | `project2` | Database user |
| `DB_PASSWORD` | `spring.datasource.password` | Yes | `change-me` | Database password |

The application fails to start if any required variable is unset.

Set the variables before you run the application:

```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=project2_db
export DB_USER=project2
export DB_PASSWORD='change-me'
```

CORS is set in `application.properties` as `app.cors.allowed-origins=*`, which allows requests from any origin. Use this value only during development. Before deployment, replace it with the exact front-end origin, for example `https://shop.example.com`. Spring also reads the `APP_CORS_ALLOWEDORIGINS` environment variable, which overrides the property. Use a comma-separated list for multiple origins.

## Build and test

```bash
./gradlew build
./gradlew test
```

## Run

```bash
./gradlew bootRun
```

The server listens on `http://localhost:8080` by default.

## Database migrations

Flyway runs these scripts from `src/main/resources/db/migration` when the application starts:

| Script | Content |
|---|---|
| `V1__create_schema.sql` | Tables, constraints, and indexes |
| `V2__seed_data.sql` | VAT rates, 50 products, and 2 sample orders |

Flyway records each applied script. Restarts do not run them again.

To reset the database, drop and recreate it, then restart the application:

```sql
DROP DATABASE project2_db;
CREATE DATABASE project2_db OWNER project2;
```

## API reference

- **Base URL:** `http://localhost:8080`
- **Content type:** `application/json`
- **Errors:** RFC 7807 `ProblemDetail` objects

### Endpoints

| Method | Path | Description | Success | Errors |
|---|---|---|---|---|
| `GET` | `/api/products` | List products with optional filters | `200` | `400` |
| `GET` | `/api/products/{id}` | Get one product | `200` | `404` |

Order endpoints are planned but not yet implemented.

### List products

`GET /api/products`

Query parameters:

| Name | Type | Required | Description |
|---|---|---|---|
| `type` | `course`, `book`, `manufactured`, `material` | No | Returns only products of this type |
| `name` | string | No | Case-insensitive partial match on the product name |

Results are sorted by `id` in ascending order. If no product matches, the response is an empty array (`[]`).

```bash
curl "http://localhost:8080/api/products"
curl "http://localhost:8080/api/products?type=book"
curl "http://localhost:8080/api/products?name=torn"
curl "http://localhost:8080/api/products?type=course&name=torn"
```

### Get product

`GET /api/products/{id}`

Path parameters:

| Name | Type | Description |
|---|---|---|
| `id` | integer (64-bit) | Product identifier |

```bash
curl "http://localhost:8080/api/products/1"
```

### Product response

Both endpoints return products in this shape. The `details` object depends on `type`.

```json
{
  "id": 1,
  "name": "Iniciació al torn de ceramista",
  "description": "Curs pràctic de quatre sessions per aprendre a centrar i modelar el fang al torn.",
  "price": 120.00,
  "imageUrl": "https://example.com/images/curs-torn.png",
  "type": "course",
  "vat": {
    "code": "GENERAL",
    "ratePercent": 21.00
  },
  "details": {
    "durationMinutes": 480
  }
}
```

| `type` | `details` fields |
|---|---|
| `course` | `durationMinutes` (integer) |
| `book` | `editorial` (string), `isbn` (string) |
| `manufactured` | `weightGrams`, `lengthCm`, `widthCm`, `heightCm` (decimal) |
| `material` | `weightGrams` (decimal) |

VAT codes from the seed data:

| `code` | `ratePercent` | Applies to |
|---|---|---|
| `GENERAL` | 21.00 | Courses and manufactured products |
| `REDUCED` | 10.00 | Materials |
| `SUPER_REDUCED` | 4.00 | Books |

### Error responses

All errors use the `ProblemDetail` format. Example for an unknown product:

```json
{
  "type": "about:blank",
  "title": "Product not found",
  "status": 404,
  "detail": "Product 999 not found",
  "instance": "/api/products/999"
}
```

| Status | When |
|---|---|
| `400 Bad Request` | `type` is not one of `course`, `book`, `manufactured`, or `material` |
| `404 Not Found` | No product exists with the requested `id` |

## Postman

The API contract is documented as a Postman collection. Import the collection and environment files from the `postman/` directory. The environment defines `baseUrl`, so you can point the requests at any host that runs the server.

## Project structure

```
org.milaifontanals.project2.api
├── common.error   ApiExceptionHandler, ProductNotFoundException
├── config         CorsConfig
├── product        Product, Course, Book, Material, ManufacturedProduct,
│                  ProductType, ProductController, ProductService,
│                  ProductRepository, ProductSpecifications, ProductDtos
└── vat            VatRate
```