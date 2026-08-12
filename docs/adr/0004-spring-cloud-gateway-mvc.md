# ADR 0004: Spring Cloud Gateway Server Web MVC

- Status: accepted
- Date: 2026-08-11

## Context

Clients need one public address while the order, inventory, payment and
fulfillment services keep independent ports and deployment lifecycles.

## Decision

Use Spring Cloud Gateway Server Web MVC with the Spring Cloud `2025.1.2` release
train, which supports Spring Boot 4.1. Routes preserve `/api/v1/**` paths and
forward them to environment-configurable service URLs. The gateway and all
services expose Prometheus metrics through Actuator.

## Consequences

- Clients use port `8080` and no longer need the internal service map.
- Routing and cross-cutting filters have a dedicated deployment unit.
- Production must add TLS, OIDC, rate limiting and trusted proxy headers.
