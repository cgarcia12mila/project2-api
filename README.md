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
| `GET` | `/api/products` | List products, with optional filters and sorting | `200` | `400` |
| `GET` | `/api/products/{id}` | Get one product | `200` | `404` |

Order endpoints are planned but not yet implemented.

### List products

`GET /api/products`

All parameters are optional. Filters combine with AND.

| Parameter | Type | Applies to | Description |
|---|---|---|---|
| `type` | `course`, `book`, `manufactured`, `material` | All products | Returns only products of this type |
| `name` | string | All products | Case-insensitive partial match on the name |
| `vatCode` | `GENERAL`, `REDUCED`, `SUPER_REDUCED` | All products | Returns only products with this VAT code |
| `minPrice` | decimal, `>= 0` | All products | Price greater than or equal to the value |
| `maxPrice` | decimal, `>= 0` | All products | Price less than or equal to the value |
| `minDurationMinutes` | integer, `>= 0` | `type=course` | Duration greater than or equal to the value |
| `maxDurationMinutes` | integer, `>= 0` | `type=course` | Duration less than or equal to the value |
| `minWeightGrams` | decimal, `>= 0` | `type=manufactured` or `type=material` | Weight greater than or equal to the value |
| `maxWeightGrams` | decimal, `>= 0` | `type=manufactured` or `type=material` | Weight less than or equal to the value |
| `editorial` | string | `type=book` | Case-insensitive partial match on the publisher |
| `isbn` | string | `type=book` | Exact match on the ISBN |
| `sort` | `field,direction` | All products | Sort field: `id`, `name`, or `price`. Direction: `asc` or `desc`. Default: `id,asc` |

Validation rules:

- `minPrice`, `minWeightGrams`, and `minDurationMinutes` must not exceed their `max` counterparts. Otherwise the server returns `400`.
- Numeric filters must not be negative. Otherwise the server returns `400`.
- Type-specific filters require the matching `type`. Otherwise the server returns `400`.
- An unknown `type`, `vatCode`, or `sort` value, or a non-numeric number, returns `400`.

Results are sorted by `sort`. Ties are broken by `id` ascending. No matches returns `[]`.

```bash
# Products taxed at the reduced rate, most expensive first
curl "http://localhost:8080/api/products?vatCode=REDUCED&sort=price,desc"

# Courses between 2 and 8 hours
curl "http://localhost:8080/api/products?type=course&minDurationMinutes=120&maxDurationMinutes=480"

# Materials between 100 g and 1 kg
curl "http://localhost:8080/api/products?type=material&minWeightGrams=100&maxWeightGrams=1000"

# Book by ISBN
curl "http://localhost:8080/api/products?type=book&isbn=978-84-000-0001-1"

# Invalid: minPrice greater than maxPrice, returns 400
curl "http://localhost:8080/api/products?minPrice=50&maxPrice=20"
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
  "vatAmount": 25.20,
  "priceWithVat": 145.20,
  "type": "course",
  "vat": { "code": "GENERAL", "ratePercent": 21.00 },
  "details": { "durationMinutes": 480 }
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

### Get product image

`GET /api/products/{id}/image`

```bash
curl "http://localhost:8080/api/products/1/image"
```

### Errors

All errors use RFC 7807 `ProblemDetail`. Example for an invalid filter:

```json
{
  "type": "about:blank",
  "title": "Invalid filter",
  "status": 400,
  "detail": "minPrice must not be greater than maxPrice",
  "instance": "/api/products"
}
```

| Status | `title` | When |
|---|---|---|
| `400 Bad Request` | `Invalid filter` | A range is inverted, a value is negative, a type-specific filter lacks its matching `type`, or `sort` is malformed |
| `400 Bad Request` | `Invalid parameter` | A parameter cannot be converted, for example `type=dvd`, `vatCode=FOO`, or `minPrice=abc` |
| `404 Not Found` | `Product not found` | No product has the requested `id` |