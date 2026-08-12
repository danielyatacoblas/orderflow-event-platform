# OrderFlow Event Platform

## Objetivo del proyecto

Demostrar una plataforma Full Stack de comercio omnicanal capaz de coordinar
pedidos, inventario, pagos y despacho mediante microservicios Java 21, eventos
Kafka, consistencia eventual e idempotencia. La consola React permite observar
la saga, sus métricas y compensaciones desde una interfaz responsiva.

## Evidencia visual

![Consola de operaciones OrderFlow](docs/screenshots/dashboard-desktop.png)

| Arquitectura | Flujo funcional | GitFlow |
|---|---|---|
| ![Arquitectura](diagrams/rendered/architecture.svg) | ![Flujo](diagrams/rendered/flow.svg) | ![GitFlow](diagrams/rendered/gitflow.svg) |

También se incluye la [captura móvil](docs/screenshots/dashboard-mobile.png) y
la fuente reproducible de cada diagrama en [diagrams](diagrams).

## Consola web

```bash
cd frontend
npm ci
npm run dev
```

Vite publica la consola en `http://localhost:5173` y redirige las llamadas al
gateway `http://localhost:8080`. Si el backend no está iniciado, la interfaz
lo indica y conserva fixtures sintéticos para la demostración visual.

Java 21 and Spring Boot platform for omnichannel order orchestration, part of
the eight-project Java portfolio. Flutter remains intentionally postponed.

## Current status

The executable Java backend MVP demonstrates:

- Multi-project Gradle build with a reproducible Java 21 toolchain.
- Spring Boot 4.1 and PostgreSQL with Flyway migrations.
- `POST /api/v1/orders` and `GET /api/v1/orders/{id}`.
- Inventory administration through `PUT` and `GET /api/v1/inventory/{sku}`.
- Idempotent create requests through the `Idempotency-Key` header.
- Order and outbox event persisted in the same transaction.
- `OrderCreated` publication to Apache Kafka through an outbox relay.
- Idempotent inventory consumption, pessimistic stock locking and a second
  transactional outbox for `InventoryReserved`/`InventoryRejected`.
- Choreographed order saga: inventory reservation, payment authorization and
  payment rejection with asynchronous inventory compensation.
- Independent `payment-service` database with pessimistic credit locking,
  idempotent consumption and payment outbox.
- Idempotent fulfillment creation with a unique tracking code and final
  `FULFILLED` order transition.
- Spring Cloud Gateway Server Web MVC on port `8080`, using the release train
  compatible with Spring Boot 4.1.
- Prometheus metrics from the gateway and every business service.
- Hexagonal boundaries between use cases, domain and persistence adapters.
- Shared versioned event contracts, unit/integration tests, health endpoints,
  Docker Compose and CI.

OIDC, deployment manifests and la separación en micro-frontends desplegables
de forma independiente quedan como incrementos de endurecimiento productivo.

## Requirements

- Java 17 or newer to launch Gradle. The wrapper downloads a Java 21 toolchain
  into the Gradle user cache when JDK 21 is not installed.
- Docker Desktop for PostgreSQL and Kafka.

No global Maven or Gradle installation is required after the wrapper exists.

## Run locally

```bash
docker compose up -d postgres inventory-postgres payment-postgres \
  fulfillment-postgres kafka
./gradlew :services:order-service:bootRun
./gradlew :services:inventory-service:bootRun
./gradlew :services:payment-service:bootRun
./gradlew :services:fulfillment-service:bootRun
./gradlew :services:api-gateway:bootRun
```

On Windows PowerShell use `gradlew.bat`.

Create an order:

```bash
curl -i http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: demo-order-001" \
  -d '{
    "customerId": "a8058f91-bdeb-4bd7-b054-3c069d6e7d16",
    "lines": [
      {"sku": "SKU-PORTFOLIO", "quantity": 2, "unitPrice": 19.90}
    ]
  }'
```

Before creating it, load stock through the inventory service on port `8082`:

```bash
curl -X PUT http://localhost:8082/api/v1/inventory/SKU-PORTFOLIO \
  -H "Content-Type: application/json" \
  -d '{"available":10}'
```

Load available credit for the customer through the payment service on port
`8083`:

```bash
curl -X PUT \
  http://localhost:8083/api/v1/payments/accounts/a8058f91-bdeb-4bd7-b054-3c069d6e7d16 \
  -H "Content-Type: application/json" \
  -d '{"availableCredit":100.00}'
```

Retrying the same request returns the existing order and does not insert a
second outbox event. The inventory consumer reserves the stock once even if
Kafka redelivers the event.

## Verify

```bash
./gradlew clean test
```

## Repository map

```text
contracts/                Shared immutable Kafka event contracts
services/order-service/   Order API and OrderCreated publisher
services/inventory-service/ Inventory API and idempotent reservation consumer
services/payment-service/ Credit authorization and payment event publisher
services/fulfillment-service/ Dispatch creation and tracking
services/api-gateway/      Public routing and Prometheus endpoint
docs/adr/                 Architecture decisions
docs/backlog/             Evidence-based Java roadmap
.github/workflows/        CI checks
compose.yaml              Local PostgreSQL databases and Apache Kafka
```

## GitFlow

- `main`: demonstrable releases.
- `develop`: integration for the next increment.
- `feature/*`: short-lived implementation branches.
- `release/*` and `hotfix/*`: stabilization and production fixes.

Tag `v0.1.0` records the initial order-service baseline. Event-driven increments
are integrated into `develop` through `feature/*` branches before the next
release is cut.
