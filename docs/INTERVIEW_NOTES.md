# Interview Notes: Eyewear Order & Inventory Microservices

## 30-second pitch
"I built an event-driven order and inventory platform for an eyewear store with six Spring Boot services: Config Server, Eureka, Gateway, and Catalog, Inventory and Order services. The order service validates the product and price over REST, saves the order as PENDING and publishes an event to Kafka. Inventory reserves stock and replies with an event, and the order moves to CONFIRMED or REJECTED. Each service owns its database: MongoDB for the catalog and relational stores for orders and stock."

## Likely questions

**Why Kafka and not a REST call to inventory?**
Decoupling and resilience: the order API returns 202 even if inventory is slow; events are buffered and replayed. Keying by orderId keeps per-order ordering.

**How do you avoid overselling?**
Reservation runs in a transaction on the stock row with optimistic locking (`@Version`). Concurrent updates fail instead of silently double-reserving.

**What if the event publish fails after the order is saved?**
Today the order would stay PENDING. Fix: transactional outbox, or Kafka transactions, plus a job that re-publishes stale PENDING orders.

**Duplicate events?**
The order state machine ignores transitions out of a final state (`PurchaseOrder.transition`). Inventory could store processed orderIds for full idempotency.

**Saga type?**
Choreography: services react to events; there is no central orchestrator. For more steps (payment, shipping) I would consider orchestration.

**How does the gateway find services?**
Routes use `lb://service-name`; Spring Cloud LoadBalancer resolves instances from Eureka. Order service uses a `@LoadBalanced RestClient.Builder` the same way.

**Where is config?**
Config Server in native mode reading `config-repo/`. Services only know the config server URL; everything else is external.

**How did you test?**
Unit tests for domain rules (`StockItemTest`, `PurchaseOrderTest`) and `scripts/smoke-test.sh`, which checks confirm, reject, stock decrement, 400 and 422 end to end through the gateway.

## Code to point at
- `order-service/.../service/OrderService.java`: placeOrder and applyInventoryResult
- `inventory-service/.../service/InventoryService.java`: reserve logic
- `inventory-service/.../domain/StockItem.java`: invariants and `@Version`
- `config-repo/api-gateway.yml`: routes
