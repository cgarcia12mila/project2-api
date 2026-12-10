# project2-api

REST API for a craft-workshop web application. It serves the product catalogue and stores simulated orders.

Built with Kotlin, Spring Boot 4.2.0, PostgreSQL, and Flyway. The exact dependencies are in `build.gradle.kts`.

## Requirements

- JDK 25
- PostgreSQL 14 or later
- Git

The Gradle wrapper (`./gradlew`) is included. IntelliJ IDEA imports the project directly.

## Database setup

Create the database user and database as a PostgreSQL superuser:

```sql
CREATE USER project2 WITH PASSWORD 'change-me';
CREATE DATABASE project2_db OWNER project2;
```

Flyway creates the schema and loads the seed data on the first application start.

## Configuration

The server reads settings from three sources. A higher source overrides a lower one for the same key.

| Priority | Source | Tracked in Git |
|---|---|---|
| 1 (highest) | Environment variables | n/a |
| 2 | `config/application.yaml` (optional) | No |
| 3 (lowest) | `src/main/resources/application.yaml` | Yes |

### Variables

| Variable | Required | Example | Description |
|---|---|---|---|
| `DB_HOST` | Yes* | `localhost` | PostgreSQL host |
| `DB_PORT` | Yes* | `5432` | PostgreSQL port |
| `DB_NAME` | Yes* | `project2_db` | Database name |
| `DB_USER` | Yes* | `project2` | Database user |
| `DB_PASSWORD` | Yes* | `change-me` | Database password |
| `CORS_ALLOWED_ORIGINS` | Yes* | `http://localhost:5173` | Allowed front-end origins, comma-separated |

\* Required unless `config/application.yaml` provides the value.

### External YAML file

To avoid exporting variables, copy `config/application.example.yaml` to `config/application.yaml` and edit the values. The real file is git-ignored because it can contain the database password.

Run the server from the project root so Spring finds `./config/`. IntelliJ uses the project root by default.

## Build, test, and run

```bash
./gradlew build
./gradlew test
./gradlew bootRun
```

The server listens on `http://localhost:8080`. Docker Compose publishes it on `http://localhost:8082`.

## Database migrations

Flyway runs these scripts from `src/main/resources/db/migration` on startup and records each one, so restarts do not reapply them.

| Script | Content |
|---|---|
| `V1__create_schema.sql` | Tables, constraints, and indexes |
| `V2__seed_data.sql` | VAT rates, 50 products, and 2 sample orders |

To reset the database:

1. Stop the application and close all database connections in IntelliJ.
2. Run:

```sql
DROP DATABASE project2_db;
CREATE DATABASE project2_db OWNER project2;
```

3. Start the application again.

## API

- **Base URL:** `http://localhost:8080`
- **Content type:** `application/json`
- **Errors:** RFC 7807 `ProblemDetail`

| Method | Path | Description | Success | Errors |
|---|---|---|---|---|
| `GET` | `/api/products` | List products, with optional filters | `200` | `400` |
| `GET` | `/api/products/{id}` | Get one product | `200` | `404` |

Order endpoints are planned but not yet implemented.

### List products

`GET /api/products`

| Parameter | Type | Description |
|---|---|---|
| `type` | `course`, `book`, `manufactured`, `material` | Returns only products of this type |
| `name` | string | Case-insensitive partial match on the name |

Results are sorted by `id` ascending. No matches returns `[]`.

```bash
curl "http://localhost:8080/api/products?type=book&name=torn"
```

### Get product

`GET /api/products/{id}`

```bash
curl "http://localhost:8080/api/products/1"
```

### Product response

The `details` object depends on `type`.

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
| `course` | `durationMinutes` |
| `book` | `editorial`, `isbn` |
| `manufactured` | `weightGrams`, `lengthCm`, `widthCm`, `heightCm` |
| `material` | `weightGrams` |

VAT codes from the seed data:

| `code` | `ratePercent` | Applies to |
|---|---|---|
| `GENERAL` | 21.00 | Courses and manufactured products |
| `REDUCED` | 10.00 | Materials |
| `SUPER_REDUCED` | 4.00 | Books |

### Errors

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
| `400 Bad Request` | `type` is not a valid product type |
| `404 Not Found` | No product has the requested `id` |