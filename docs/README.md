# Documentación de OrderFlow

| Recurso | Contenido |
|---|---|
| [ADR 0001](adr/0001-transactional-outbox.md) | Publicación atómica mediante transactional outbox |
| [ADR 0002](adr/0002-idempotent-inventory-consumer.md) | Consumo Kafka idempotente y bloqueo de stock |
| [ADR 0003](adr/0003-choreographed-order-saga.md) | Saga coreografiada y compensación |
| [ADR 0004](adr/0004-spring-cloud-gateway-mvc.md) | Gateway público y decisiones de routing |
| [Roadmap](backlog/java-roadmap.md) | Evolución planificada de la plataforma |
| [Capturas](screenshots) | Cinco vistas en temas claro/oscuro y evidencia móvil |
| [Diagramas](../diagrams) | Fuentes Mermaid y renders reproducibles |

Los ADR explican decisiones ya implementadas. Los diagramas se regeneran con
`pwsh scripts/render-diagrams.ps1`.
