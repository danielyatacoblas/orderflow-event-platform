<p align="center">
  <img src="docs/screenshots/dashboard-desktop.png" alt="Consola de operaciones de OrderFlow" width="820">
</p>

<h1 align="center">OrderFlow Event Platform</h1>

<p align="center"><i>Pedidos omnicanal coordinados mediante microservicios,
eventos Kafka, una saga distribuida y una consola operativa en tiempo real.</i></p>

<p align="center">
  <a href="https://github.com/danielyatacoblas/orderflow-event-platform/actions/workflows/ci.yml"><img src="https://github.com/danielyatacoblas/orderflow-event-platform/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI"></a>
  <img src="https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring_Boot-4.1-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 4.1">
  <img src="https://img.shields.io/badge/Apache_Kafka-eventos-231F20?logo=apachekafka&logoColor=white" alt="Apache Kafka">
  <img src="https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black" alt="React 19">
  <img src="https://img.shields.io/badge/pruebas-10_aprobadas-2EAD33" alt="10 pruebas">
  <a href="LICENSE"><img src="https://img.shields.io/badge/licencia-MIT-blue" alt="MIT"></a>
</p>

---

## Qué es

Una tienda que recibe pedidos por web, aplicación móvil y atención presencial
no puede descontar stock, cobrar y despachar como si todo viviera en una única
transacción. Si el pago falla después de reservar inventario, alguien debe
liberarlo; si Kafka entrega un mensaje dos veces, el pedido no puede cobrarse
dos veces.

**OrderFlow modela ese problema completo.** Cinco aplicaciones Java separan
gateway, pedidos, inventario, pagos y fulfillment. Cada servicio conserva sus
datos, publica cambios mediante transactional outbox y participa en una saga
coreografiada con operaciones idempotentes y compensación.

---

## Probar la consola sin credenciales

No hace falta iniciar Java, PostgreSQL ni Kafka para revisar la experiencia
visual. La consola identifica que la API está desconectada y conserva un
conjunto de datos sintéticos para explorar métricas, estados y el recorrido de
la saga.

```bash
git clone https://github.com/danielyatacoblas/orderflow-event-platform.git
cd orderflow-event-platform/frontend
npm ci
npm run dev
```

Abrir `http://localhost:5173`. El botón principal intenta crear un pedido
real; si el gateway no está levantado, la interfaz permanece en modo
demostración y lo informa explícitamente.

---

## Funcionalidades

1. **Creación idempotente de pedidos** mediante `Idempotency-Key`.
2. **Reserva de inventario** con bloqueo pesimista y consumidor Kafka
   idempotente.
3. **Autorización de crédito** en una base independiente del servicio de pagos.
4. **Saga coreografiada** desde `OrderCreated` hasta fulfillment.
5. **Compensación automática** que devuelve stock cuando el pago es rechazado.
6. **Transactional outbox** para no separar el commit de negocio de la
   publicación del evento.
7. **Gateway público** con routing estable y métricas Prometheus.
8. **Consola React responsiva** con salud de API, KPIs, actividad y operaciones.
9. **Contratos de eventos versionados** compartidos sin compartir el dominio.

---

## Capturas

Cada opción del menú abre una vista funcional distinta. Las diez capturas salen
del mismo build de React usando `?view=<0..4>&theme=<light|dark>` y datos
sintéticos; no contienen clientes, tarjetas ni operaciones reales.

| Pantalla | Claro | Oscuro |
|---|---|---|
| Centro de control | ![Centro de control claro](docs/screenshots/01-centro-control-light.png) | ![Centro de control oscuro](docs/screenshots/01-centro-control-dark.png) |
| Pedidos | ![Pedidos claro](docs/screenshots/02-pedidos-light.png) | ![Pedidos oscuro](docs/screenshots/02-pedidos-dark.png) |
| Inventario | ![Inventario claro](docs/screenshots/03-inventario-light.png) | ![Inventario oscuro](docs/screenshots/03-inventario-dark.png) |
| Pagos | ![Pagos claro](docs/screenshots/04-pagos-light.png) | ![Pagos oscuro](docs/screenshots/04-pagos-dark.png) |
| Fulfillment | ![Fulfillment claro](docs/screenshots/05-fulfillment-light.png) | ![Fulfillment oscuro](docs/screenshots/05-fulfillment-dark.png) |

<p align="center"><img src="docs/screenshots/dashboard-mobile.png" alt="Centro de control móvil" width="230"></p>

---

## Arquitectura

<p align="center">
  <img src="diagrams/rendered/architecture.svg" alt="Arquitectura de OrderFlow" width="850">
</p>

Cada servicio tiene límites hexagonales entre dominio, casos de uso y
adaptadores. PostgreSQL y Kafka no forman parte del núcleo de negocio; son
detalles reemplazables detrás de puertos.

### Recorrido de un pedido

<p align="center">
  <img src="diagrams/rendered/flow.svg" alt="Saga de un pedido" width="850">
</p>

Las fuentes Mermaid están en [`diagrams/`](diagrams) y se regeneran con:

```powershell
pwsh scripts/render-diagrams.ps1
```

---

## Decisiones de diseño

- **Outbox por servicio.** El evento solo existe si el cambio de negocio quedó
  confirmado; el relay puede reintentarlo sin inventar estados.
- **Consumidores idempotentes.** Cada evento procesado se registra antes de
  producir un nuevo efecto, porque Kafka ofrece redelivery por diseño.
- **Consistencia eventual visible.** El pedido expresa estados intermedios en
  vez de fingir una transacción distribuida.
- **Compensación explícita.** Un pago rechazado publica un hecho y el inventario
  libera la reserva; no hay rollback mágico entre bases.
- **Base por servicio.** Inventario, pagos y fulfillment pueden evolucionar sin
  consultar tablas ajenas.
- **Gateway sin lógica de dominio.** Expone rutas y observabilidad, pero no toma
  decisiones de pedidos.

El razonamiento completo vive en los [ADR](docs/README.md).

---

## Ejecución completa

### Requisitos

- Java 21; el wrapper puede descargar el toolchain.
- Docker Desktop con Compose.
- Node.js 24 para la consola.

### Infraestructura y backend

```bash
docker compose up -d postgres inventory-postgres payment-postgres +  fulfillment-postgres kafka
./gradlew :services:order-service:bootRun
./gradlew :services:inventory-service:bootRun
./gradlew :services:payment-service:bootRun
./gradlew :services:fulfillment-service:bootRun
./gradlew :services:api-gateway:bootRun
```

En Windows usar `gradlew.bat`. Los puertos son:

| Componente | Puerto |
|---|---:|
| API Gateway | `8080` |
| Order Service | `8081` |
| Inventory Service | `8082` |
| Payment Service | `8083` |
| Fulfillment Service | `8084` |
| Kafka | `9092` |

### Preparar una operación

```bash
curl -X PUT http://localhost:8082/api/v1/inventory/SKU-PORTFOLIO +  -H "Content-Type: application/json" -d '{"available":10}'

curl -X PUT http://localhost:8083/api/v1/payments/accounts/a8058f91-bdeb-4bd7-b054-3c069d6e7d16 +  -H "Content-Type: application/json" -d '{"availableCredit":100.00}'

curl -X POST http://localhost:8080/api/v1/orders +  -H "Content-Type: application/json" +  -H "Idempotency-Key: demo-order-001" +  -d '{"customerId":"a8058f91-bdeb-4bd7-b054-3c069d6e7d16","lines":[{"sku":"SKU-PORTFOLIO","quantity":2,"unitPrice":19.90}]}'
```

Repetir la última llamada devuelve el mismo pedido: no duplica orden, outbox,
reserva ni cobro.

---

## Pruebas

```bash
./gradlew clean test                 # 8 pruebas Java
cd frontend
npm ci
npm test                             # prueba de componente y modo degradado
npm run build                        # TypeScript + build de producción
```

O ejecutar toda la verificación desde PowerShell:

```powershell
pwsh scripts/verify.ps1
```

La misma secuencia se ejecuta en GitHub Actions sobre `main` y `develop`.

---

## Comandos

| Comando | Qué verifica o inicia |
|---|---|
| `docker compose up -d` | PostgreSQL independientes y Kafka |
| `./gradlew clean test` | Suite Java completa |
| `npm run dev` | Consola con proxy al gateway |
| `npm test` | Render, contenido y fallback sin API |
| `npm run build` | Build React/TypeScript de producción |
| `pwsh scripts/verify.ps1` | Backend, frontend y build en una pasada |
| `pwsh scripts/render-diagrams.ps1` | SVG y PNG desde Mermaid |

---

## Stack

| Capa | Tecnología |
|---|---|
| Backend | Java 21, Spring Boot 4.1 |
| Entrada | Spring Cloud Gateway Server Web MVC |
| Mensajería | Apache Kafka, transactional outbox |
| Persistencia | PostgreSQL, Flyway, JPA |
| Arquitectura | Microservicios, hexagonal, saga coreografiada |
| Observabilidad | Actuator, Prometheus |
| Interfaz | React 19, TypeScript 7, Vite 8 |
| Pruebas | JUnit, Spring Boot Test, Testcontainers, Vitest |
| Entorno | Docker Compose, Gradle Wrapper, GitHub Actions |

---

## Flujo de trabajo con Git

El historial aplica GitFlow real: cada cambio nace desde `develop`, se integra
con `merge --no-ff`, pasa por una rama `release/*`, llega a `main` con tag y
regresa a `develop`. Los hotfix urgentes nacen de `main` y también se reintegran.

Este es el historial real del repositorio hasta `v0.4.0`, no un ejemplo de
cuatro cajas:

<p align="center">
  <img src="diagrams/rendered/gitflow.svg" alt="GitFlow de OrderFlow" width="760">
</p>

| Rama | Responsabilidad | Ejemplos del repositorio |
|---|---|---|
| `main` | Versiones demostrables | `v0.1.0` a `v0.4.0` |
| `develop` | Integración y CI | recibe todos los merges de retorno |
| `feature/*` | Capacidad aislada | sagas, observabilidad, consola multivista |
| `docs/*` | Evidencia verificable | capturas completas y GitFlow |
| `fix/*` / `hotfix/*` | Corrección normal o urgente | metadata y CI Linux |
| `release/*` | Estabilización, tag y merge back | `release/0.4.0` |

Los mensajes usan Conventional Commits: `feat:`, `fix:`, `test:`,
`docs:` y `chore:`.

---

## Estructura

```text
orderflow-event-platform/
├── contracts/                    # Contratos Kafka versionados
├── services/
│   ├── api-gateway/              # Entrada pública y métricas
│   ├── order-service/            # Pedido y outbox OrderCreated
│   ├── inventory-service/        # Stock, reserva y compensación
│   ├── payment-service/          # Crédito y autorización
│   └── fulfillment-service/      # Despacho y tracking
├── frontend/                     # Consola React y prueba Vitest
├── docs/
│   ├── adr/                      # Decisiones de arquitectura
│   ├── backlog/                  # Roadmap técnico
│   └── screenshots/              # Evidencia desktop/móvil
├── diagrams/                     # Mermaid más SVG/PNG
├── scripts/                      # Verificación y render reproducible
├── compose.yaml                  # Kafka y bases locales
└── .github/workflows/ci.yml      # CI backend + frontend
```

---

## Autor

[Daniel Yataco Blas](https://github.com/danielyatacoblas) — diseño,
implementación, pruebas, documentación y evolución del proyecto.

---

## Licencia

[MIT](LICENSE) · Daniel Yataco Blas
