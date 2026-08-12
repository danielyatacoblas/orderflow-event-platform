# ADR 0003: Choreographed order saga

- Status: accepted
- Date: 2026-08-11

## Context

Inventory and payment use independent PostgreSQL databases. A distributed ACID
transaction would couple the services and is not available across Kafka and the
three databases.

## Decision

The order aggregate owns the business state machine. Services exchange commands
and facts through Kafka, with a transactional outbox at each producer and a
processed-event table at each consumer. Payment rejection moves the order to
`REJECTED_PAYMENT` and emits `InventoryReleaseRequested`; inventory then returns
the reserved quantities in a local transaction.

All input topics are declared before listeners start. This avoids consumers
temporarily seeing a broker auto-created one-partition topic before the desired
three-partition definition is applied.

## Consequences

- No distributed transaction or synchronous service dependency is required.
- Rejection state and restored stock are eventually consistent for a short
  interval.
- API clients must poll the order or consume a notification instead of assuming
  the workflow finished when order creation returns.
- Operational tooling must monitor outbox age, consumer lag and dead letters.
