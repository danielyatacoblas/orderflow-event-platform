# OrderFlow Event Platform

Java 21 and Spring Boot platform for omnichannel order orchestration. This is
the first executable project from the Java-only portfolio roadmap. Flutter is
intentionally postponed.

## Current status

Version `0.1.0-SNAPSHOT` is a walking skeleton, not the finished platform. It
currently demonstrates:

- Multi-project Gradle build with a reproducible Java 21 toolchain.
- Spring Boot 4.1 and PostgreSQL with Flyway migrations.
- `POST /api/v1/orders` and `GET /api/v1/orders/{id}`.
- Idempotent create requests through the `Idempotency-Key` header.
- Order and outbox event persisted in the same transaction.
- Hexagonal boundaries between use cases, domain and persistence adapters.
- Unit tests, health endpoints, Docker Compose and CI.

Kafka, inventory, payment, fulfillment, gateway and React micro-frontends are
planned increments and are not represented as completed work.

## Requirements

- Java 17 or newer to launch Gradle. The wrapper downloads a Java 21 toolchain
  into the Gradle user cache when JDK 21 is not installed.
- Docker Desktop for PostgreSQL.

No global Maven or Gradle installation is required after the wrapper exists.

## Run locally

```bash
docker compose up -d postgres
./gradlew :services:order-service:bootRun
```

On Windows PowerShell use `gradlew.bat`.

Create an order:

```bash
curl -i http://localhost:8081/api/v1/orders \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: demo-order-001" \
  -d '{
    "customerId": "a8058f91-bdeb-4bd7-b054-3c069d6e7d16",
    "lines": [
      {"sku": "SKU-PORTFOLIO", "quantity": 2, "unitPrice": 19.90}
    ]
  }'
```

Retrying the same request returns the existing order and does not insert a
second outbox event.

## Verify

```bash
./gradlew clean test
```

## Repository map

```text
services/order-service/   Executable order vertical slice
docs/adr/                 Architecture decisions
docs/backlog/             Evidence-based Java roadmap
.github/workflows/        CI checks
compose.yaml              Local PostgreSQL
```

## GitFlow

- `main`: demonstrable releases.
- `develop`: integration for the next increment.
- `feature/*`: short-lived implementation branches.
- `release/*` and `hotfix/*`: stabilization and production fixes.

The repository will receive tag `v0.1.0` only after the build, tests and local
database flow are verified.
