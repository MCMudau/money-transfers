# Wiremit Transfers Service

First version of Wiremit's transfers service. Customers send USD to saved recipients.
Fee is 3% of the amount (minimum USD 2.00). Amounts must be between USD 10 and USD 1,000.

## Where I chose to focus

I chose to focus on the backend because i am more familiar with java and springboot for API development

## How to start the service

Requirements: Docker Desktop.

```bash
cp .env.example .env      # then set your own local password in .env
docker compose down -v  
docker compose up --build

docker compose down -v   # when done
```

## How to stop and restart the database container

To check how the web app reacts without a connection to the database

```bash
docker compose stop db  # then refresh the web page and try check connection

docker compose start db # then restart the database container again and refresh the page

```



This starts PostgreSQL and the API, and loads `db/schema.sql` on first start.
The API runs on `http://localhost:8080`.

## Running the queries

With the containers running, run the reporting queries in `db/queries.sql` against the database container.

```powershell
# Windows (PowerShell)
Get-Content db\queries.sql | docker compose exec -T db psql -U wiremit -d wiremit_db

# macOS / Linux
docker compose exec -T db psql -U wiremit -d wiremit_db < db/queries.sql
```

`wiremit` and `wiremit_db` are the `POSTGRES_USER` and `POSTGRES_DB` values from `.env`. Change them if you set different ones.

## How to run the tests

Requirements: Java 21. You do not need Docker or a database: the tests use an
in-memory H2 database that is created when the tests start and deleted when they finish.

From the project root:

```bash
# Windows (PowerShell)
.\mvnw clean test

# macOS / Linux
./mvnw clean test
```

You should see `Tests run: 13, Failures: 0, Errors: 0` and `BUILD SUCCESS`.


### What is tested

- **FeeCalculatorTest** - unit tests for the fee calculation (Task 2), including all
  five expected results from the brief.
- **TransferApiTest** - API tests that start the full application on a random port:
  - `POST /transfers` with an amount below 10 returns **400**.
  - `GET /transfers/1` returns **200** and the transfer.
- **TransfersApplicationTests** - checks the application starts.

Test data for the API tests is in `src/test/resources/test-data.sql`.

The tests also run automatically on every push via GitHub Actions, using this github actions workflow file `.github/workflows/ci.yml`.

## Assumptions

- A recipient must belong to the customer who sends the transfer.
- Fees are rounded to 2 decimal places (cents).
- `schema.sql` drops and recreates the tables. It is for development and first setup only.



## What I would do next

- Replace `schema.sql` with versioned migrations (e.g. Flyway), so schema changes can be deployed without losing data.
- I would develop another data analytics service that collects the necessary data from the transfers service and uses machine learning to predict things like seeing which custormers are more likely to stop using our services. A service that is used to answer business questions that need data to be answered
