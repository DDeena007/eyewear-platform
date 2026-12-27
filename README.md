# Eyewear Order & Inventory Microservices

Author: Deena

An event-driven e-commerce backend for an eyewear store, built with Java 17, Spring Boot 3.4 and Spring Cloud 2024.0.
A customer browses frames, places an order, and the order is confirmed or rejected asynchronously once inventory is reserved through Kafka.

## Tech stack

| Area | Technology |
|---|---|
| Language / framework | Java 17, Spring Boot 3.4.5 |
| Centralised configuration | Spring Cloud Config Server (native, `config-repo/`) |
| Service discovery | Netflix Eureka |
| Edge / routing / UI | Spring Cloud Gateway (serves the web UI) |
| Sync communication | REST via `RestClient` + Spring Cloud LoadBalancer |
| Async communication | Apache Kafka 4.2 (KRaft mode, no ZooKeeper) |
| Catalog database | MongoDB (Spring Data MongoDB) |
| Order / inventory databases | H2 file databases via Spring Data JPA (database per service) |
| Testing | JUnit 5, AssertJ, end-to-end smoke script |

## Services and ports

| Component | Port | Responsibility |
|---|---|---|
| config-server | 8888 | Serves every service's config from `config-repo/` |
| discovery-server | 8761 | Eureka registry, dashboard at http://localhost:8761 |
| api-gateway | 8080 | Single entry point, routes `/api/**`, serves the UI |
| catalog-service | 8081 | Product catalogue (MongoDB) |
| inventory-service | 8082 | Stock levels, reservations, restock |
| order-service | 8083 | Order placement and status |
| MongoDB | 27017 | Catalog store |
| Kafka | 9092 | Event broker (controller on 9093) |

## Prerequisites

- Java 17+ and Maven 3.9+
- MongoDB (`brew install mongodb-community`)
- Internet on first run (Maven dependencies; Kafka is downloaded into `.runtime/` if missing)

## Run

```bash
cd ~/eyewear-platform
./scripts/start.sh        # builds, starts all 8 components in order, waits for health
open http://localhost:8080
./scripts/smoke-test.sh   # end-to-end checks through the gateway
./scripts/stop.sh         # stops everything
```

Unit tests: `mvn test`

Logs: `.runtime/logs/<component>.log`. Data: `.runtime/` (delete it for a clean slate after stopping).

## Using the UI

1. **Catalog** shows products from catalog-service joined with stock from inventory-service.
2. **Place Order**: enter a name, pick a frame, choose quantity 1–10. The order appears as `PENDING`.
3. Within a second it becomes `CONFIRMED` (stock reserved) or `REJECTED` (with the reason).
4. Try `Slim Rectangle` (seeded with 0 stock) to see a rejection, then **Restock +5** and order again.

## API (through the gateway)

| Method | Path | Description |
|---|---|---|
| GET | `/api/catalog/products?category=SUNGLASSES` | List products, optional filter |
| GET | `/api/catalog/products/{sku}` | Single product (404 if missing) |
| GET | `/api/inventory` | All stock |
| GET | `/api/inventory/{sku}` | Stock for one SKU |
| POST | `/api/inventory/{sku}/restock` | Body `{"quantity":5}` |
| POST | `/api/orders` | Body `{"customerName":"Deena","sku":"EYE-AVI-001","quantity":2}` → 202 |
| GET | `/api/orders` / `/api/orders/{id}` | Orders, newest first / one order |

Errors use RFC 7807 `ProblemDetail`: 400 validation, 404 not found, 422 unknown SKU.

## Project layout

```
eyewear-platform/
├── pom.xml                 parent POM (modules + Spring Cloud BOM)
├── common-events/          shared Kafka event records and topic names
├── config-server/          Spring Cloud Config Server
├── discovery-server/       Eureka server
├── api-gateway/            Gateway routes + static UI (index.html, app.js, styles.css)
├── catalog-service/        domain / service / web / bootstrap packages
├── inventory-service/      domain / service / messaging / web / bootstrap
├── order-service/          domain / client / service / messaging / web
├── config-repo/            application.yml + one yml per service
├── config/                 kafka-server.properties (KRaft)
├── scripts/                start.sh, stop.sh, smoke-test.sh
└── docs/                   ARCHITECTURE.md, INTERVIEW_NOTES.md
```

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the flowcharts and design decisions and [docs/INTERVIEW_NOTES.md](docs/INTERVIEW_NOTES.md) for how to explain the project.
