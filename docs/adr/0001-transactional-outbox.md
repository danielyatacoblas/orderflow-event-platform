# ADR 0001: Transactional Outbox for order events

- Status: accepted
- Date: 2026-08-11

## Context

Creating an order and publishing `OrderCreated` cannot rely on a distributed
transaction between PostgreSQL and Kafka. Publishing directly after a database
commit can lose an event; publishing before the commit can expose an order that
does not exist.

## Decision

`order-service` writes the order and an outbox row in the same PostgreSQL
transaction. A scheduled relay publishes pending rows to Kafka, waits for the
broker acknowledgement and only then marks them as published. Consumers remain
idempotent because delivery is at least once.

## Consequences

- Order state and intent to publish are atomic.
- Publication is eventually consistent.
- A relay, retry policy, metrics and retention process are required.
- Duplicate delivery remains possible and is tested explicitly.
