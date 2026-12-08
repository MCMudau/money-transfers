# Wiremit Transfers Service

First version of Wiremit's transfers service. Customers send USD to saved recipients.
Fee is 3% of the amount (minimum USD 2.00). Amounts must be between USD 10 and USD 1,000.

## Where I chose to focus

TODO: Backend / Data / DevOps / Web, and one or two sentences on why.

## How to start the service

Requirements: Docker Desktop.

```bash
cp .env.example .env      # then set your own local password in .env
docker compose up --build
```

This starts PostgreSQL and the API, and loads `db/schema.sql` and `db/seed.sql` on first start.
The API runs on `http://localhost:TODO_PORT`. Check it with `GET /health`.

To reset the database to the sample data:

```bash
docker compose down -v
docker compose up --build
```

### Without Docker (database only)

1. Create a database called `wiremit_db` in PostgreSQL 16.
2. Run `db/schema.sql`, then `db/seed.sql` (in pgAdmin's Query Tool, or with `psql -d wiremit_db -f db/schema.sql`).
3. Run the queries in `db/queries.sql`.

## How to run the tests

```bash
TODO: test command
```

The tests also run on every push via GitHub Actions (`.github/workflows/ci.yml`).

## Assumptions

- Sample data is kept in `db/seed.sql`, separate from the table definitions in `db/schema.sql`.
- Sample data dates are relative to `now()`, so the queries in `queries.sql` return results whenever the data is loaded.
- Recipients have a `country` and an optional `phone`. These were not in the brief but a real recipient would need them.
- A recipient must belong to the customer who sends the transfer. This is enforced in the database with a composite foreign key, not only in the API.
- Fees are rounded to 2 decimal places (cents).
- `schema.sql` drops and recreates the tables. It is for development and first setup only.

## Not finished

TODO: list anything not done, or "Nothing, all tasks completed."

## What I would do next

- Replace `schema.sql` with versioned migrations (e.g. Flyway), so schema changes can be deployed without losing data.
- TODO: add more as the API is built.
