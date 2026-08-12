# ADR 0002: Idempotent inventory reservations

- Status: accepted
- Date: 2026-08-11

## Context

Kafka can redeliver an `OrderCreated` event after a consumer restart or an
acknowledgement failure. Concurrent orders can also try to reserve the same SKU.
Neither case may oversell stock or reserve the same order twice.

## Decision

`inventory-service` stores each event identifier in `processed_events` in the
same transaction as the reservation and its outgoing event. Stock rows are read
with a pessimistic write lock. A unique constraint on `order_id` provides a
second idempotency boundary.

## Consequences

- Redelivery does not decrement stock twice.
- Competing reservations for one SKU are serialized by PostgreSQL.
- The processed-event table needs a retention policy in a future increment.
- Multi-line reservations are atomic because all stock changes share one local
  database transaction.
