# Time deposits

A REST API and database around the existing time deposit calculator, whose results are unchanged.

[The assignment](docs/ASSIGNMENT.md) · [Assumptions](ASSUMPTIONS.md) · [AI usage](AI_USAGE.md)

Java 17 · Spring Boot 4.2 · PostgreSQL 19 · Flyway · OpenAPI · Testcontainers

## Requirements

- JDK 17
- Maven 3.8 or later
- Docker with Docker Compose, **running**

You don't need to install PostgreSQL: it runs in Docker.

## Run the application

```sh
cd java
mvn spring-boot:run
```

This starts PostgreSQL in Docker, creates the tables, loads sample data and serves the API on
port 8080. Stop it with `Ctrl + C`.

Run the command from the `java` folder, where `compose.yaml` is. If port 8080 is taken, add
`-Dspring-boot.run.arguments=--server.port=8081` and use that port below.

## Try the API with Swagger UI

Open <http://localhost:8080/swagger-ui.html>.

1. **See the deposits.** Open `GET /time-deposits`, click **Try it out**, then **Execute**.
2. **Update the balances.** Open `POST /time-deposits/balance-updates`, click **Try it out**, then
   **Execute**. The answer is `204 No Content`. Leave `date` empty to use today, or give one as
   `yyyy-mm-dd`.
3. **See the result.** Execute the `GET` again.

Each call adds one month of interest. With the sample data and today's date, the first call does
this:

| id | Plan | Balance before | Balance after | Why |
|----|------|----------------|---------------|-----|
| 1 | basic | 1000.00 | 1000.83 | earns interest |
| 2 | basic | 5000.00 | 5000.00 | 30 days old or less |
| 3 | student | 2000.00 | 2005.00 | earns interest |
| 4 | student | 3000.00 | 3000.00 | more than a year old |
| 5 | premium | 10000.00 | 10041.67 | earns interest |
| 6 | premium | 8000.00 | 8000.00 | 45 days old or less |

The same with `curl`:

```sh
curl http://localhost:8080/time-deposits
curl -X POST http://localhost:8080/time-deposits/balance-updates
curl -X POST "http://localhost:8080/time-deposits/balance-updates?date=2030-01-31"
```

The database keeps its data between runs. To start again, run `docker compose down -v` in `java`.

## Run the tests

```sh
cd java
mvn test
```

Docker must be running: the database tests start their own PostgreSQL with Testcontainers.

## Design

The API contract is [`time-deposits.yaml`](java/src/main/resources/static/openapi/time-deposits.yaml).
The build generates the controller interface and the response classes from it, and Swagger UI
shows the same file.

The code follows hexagonal architecture:

```mermaid
flowchart LR
    client([Swagger UI or curl])

    subgraph web [adapter.web]
        controller[TimeDepositController]
    end

    subgraph app [application]
        listDeposits[ListTimeDeposits]
        updateBalances[UpdateBalances]
        port{{TimeDepositRepository<br/>port}}
    end

    subgraph domain [domain]
        calculator[TimeDepositCalculator]
        strategies[InterestStrategy<br/>basic, student, premium]
    end

    subgraph persistence [adapter.persistence]
        adapter[TimeDepositPersistenceAdapter]
    end

    database[(PostgreSQL)]

    client -->|HTTP| controller
    controller --> listDeposits
    controller --> updateBalances
    listDeposits --> port
    updateBalances --> port
    updateBalances --> calculator
    calculator --> strategies
    port -. implemented by .- adapter
    adapter -->|JPA| database
```

The packages are under `java/src/main/java/org/ikigaidigital`:

| Package | Contents |
|---------|----------|
| `domain` | `TimeDeposit`, `Withdrawal`, `TimeDepositCalculator`, and one strategy per plan in `domain.interest` |
| `application` | use cases, and the `TimeDepositRepository` port |
| `adapter.web` | REST controller |
| `adapter.persistence` | the port implemented with JPA |

ArchUnit tests fail the build if code outside the adapters depends on them, or if the domain uses
anything but plain Java.

- **Adding a plan:** implement `InterestStrategy` and add it to the list in
  `TimeDepositCalculator`. The calculation loop doesn't change.
- **Existing behaviour:** tests that assert literal values were written before the refactoring.
- **Money:** the existing `TimeDeposit` class uses `Double` and is unchanged. The database stores
  exact decimals, and the persistence adapter converts between them.
- **Updates:** one transaction reads, calculates and saves, locking the rows so that two updates
  can't overwrite each other.

At startup Flyway warns that PostgreSQL 19 is newer than the versions it has been verified with,
and springdoc notes that the documentation pages are enabled. Both are expected.
