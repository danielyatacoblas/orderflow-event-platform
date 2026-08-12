# Java-only execution roadmap

Flutter repositories remain postponed. Work proceeds in demonstrable vertical
increments rather than creating eight empty platforms.

## J1 — OrderFlow Event Platform

- [x] Order creation and lookup vertical slice.
- [x] Idempotency key and PostgreSQL transactional outbox schema.
- [x] PostgreSQL integration test with Testcontainers.
- [x] Outbox relay, Kafka, schema contract and idempotent consumer.
- [x] Inventory reservation/rejection flow with concurrency-safe stock updates.
- [x] Saga reaction and inventory compensation flow.
- [x] Payment authorization/rejection service.
- [x] Fulfillment service and final tracking event.
- [x] Spring Cloud Gateway MVC and Prometheus metrics.
- [ ] OIDC and production deployment manifests.
- [ ] React micro-frontends (outside the current Java-only scope).
- [ ] Failure-injection tests and release `v1.0.0`.

## J2–J8

1. J2 `payshield-realtime-platform`: ledger invariant, Kafka Streams and risk.
2. J3 `fieldops-service-platform`: PostGIS, dispatch and offline sync contracts.
3. J4 `caseflow-document-platform`: workflow, MinIO, OpenSearch and batch.
4. J5 `legacycore-modernization-service`: Oracle/PostgreSQL migration and Linux.
5. J6 `partner-integration-hub`: SOAP, REST, Camel, CXF and Artemis.
6. J7 `quarkus-rate-engine`: rules, cache and JVM/native benchmark.
7. J8 `lakehouse-control-plane`: Databricks simulator, Jobs API and Azure.

Each repository starts only after the preceding project has an executable MVP,
tests, truthful documentation and a tagged release.
