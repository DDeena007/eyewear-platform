# Architecture

## 1. System overview

```mermaid
flowchart LR
    U[Browser UI] -->|HTTP :8080| GW[API Gateway]
    GW -->|lb://catalog-service| CAT[Catalog Service :8081]
    GW -->|lb://inventory-service| INV[Inventory Service :8082]
    GW -->|lb://order-service| ORD[Order Service :8083]
    ORD -->|REST via LoadBalancer| CAT
    CAT --> MDB[(MongoDB)]
    INV --> IDB[(H2 inventory_db)]
    ORD --> ODB[(H2 order_db)]
    ORD -- order-placed --> K{{Kafka}}
    K -- order-placed --> INV
    INV -- inventory-result --> K
    K -- inventory-result --> ORD
    CFG[Config Server :8888] -.config.-> GW & CAT & INV & ORD
    EUR[Eureka :8761] -.registry.-> GW & CAT & INV & ORD
```

## 2. Startup order (scripts/start.sh)

```mermaid
flowchart TD
    A[Check Java, Maven, MongoDB, free ports] --> B[Download Kafka if missing]
    B --> C[mvn package]
    C --> D[Start MongoDB] --> E[Format KRaft storage once, start Kafka]
    E --> F[Config Server] --> G[Eureka]
    G --> H[Catalog] --> I[Inventory] --> J[Order] --> K[Gateway]
    K --> L[Wait until all 3 gateway routes respond]
```

Config Server must be first because every other service imports its config from it (`spring.config.import: configserver:`, `fail-fast` with retry).
Each step waits for `/actuator/health` = UP before the next one starts.

## 3. Place-order flow (choreographed saga)

```mermaid
sequenceDiagram
    participant UI
    participant GW as Gateway
    participant ORD as Order Service
    participant CAT as Catalog Service
    participant K as Kafka
    participant INV as Inventory Service

    UI->>GW: POST /api/orders {customer, sku, qty}
    GW->>ORD: route (Eureka lookup)
    ORD->>CAT: GET /api/catalog/products/{sku}
    alt unknown SKU
        CAT-->>ORD: 404
        ORD-->>UI: 422 Unknown product
    else product found
        CAT-->>ORD: name, price
        ORD->>ORD: save order PENDING, total = price x qty
        ORD->>K: publish OrderPlacedEvent (key = orderId)
        ORD-->>UI: 202 Accepted (PENDING)
        K->>INV: OrderPlacedEvent
        alt stock available
            INV->>INV: available -= qty, reserved += qty
            INV->>K: InventoryResultEvent(reserved=true)
        else insufficient / not stocked
            INV->>K: InventoryResultEvent(reserved=false, reason)
        end
        K->>ORD: InventoryResultEvent
        ORD->>ORD: CONFIRMED or REJECTED
        UI->>GW: poll GET /api/orders (every 2s)
    end
```

## 4. Order state machine

```mermaid
stateDiagram-v2
    [*] --> PENDING: order placed
    PENDING --> CONFIRMED: inventory reserved
    PENDING --> REJECTED: insufficient stock / not stocked
    CONFIRMED --> [*]
    REJECTED --> [*]
```

A final state is never overwritten, so a duplicate or late event cannot flip a confirmed order.

## 5. Design decisions

| Decision | Why |
|---|---|
| Database per service | Services own their data and deploy independently; no shared schema |
| MongoDB for catalog | Product attributes vary by category; document model fits |
| Relational (JPA) for orders/stock | Transactions and optimistic locking (`@Version`) on stock |
| Sync REST for price lookup | Order needs the price immediately to compute the total and validate the SKU |
| Async Kafka for reservation | Decouples order from inventory; order API stays fast if inventory is slow or down |
| Message key = orderId | All events for one order land on the same partition, preserving order |
| Shared `common-events` module | One definition of event contracts and topic names |
| Gateway serves the UI | Same origin as the APIs, so no CORS configuration is needed |
| Config Server (native) | All ports, DB URLs and Kafka settings live in `config-repo/`, not inside jars |
| ProblemDetail errors | Standard RFC 7807 error body for every service |

## 6. Configuration

- `config-repo/application.yml`: shared Eureka and actuator settings for all clients.
- `config-repo/<service>.yml`: port, datasource, Kafka serializers per service.
- Overridable via env vars: `CONFIG_SERVER_URL`, `EUREKA_URL`, `MONGODB_URI`, `KAFKA_BOOTSTRAP_SERVERS`, `DATA_DIR`, `CONFIG_REPO`.

## 7. Known limitations / next steps

- No compensation for reserved stock when an order is cancelled (add `order-cancelled` event).
- Event publish and DB write are not atomic; production fix is the **transactional outbox** pattern.
- No auth; next step is OAuth2/JWT at the gateway.
- H2 is for local runs; switch the datasource in `config-repo` to MySQL/PostgreSQL for production.
- Add Resilience4j circuit breaker on the catalog call, and Docker Compose for containerised runs.
