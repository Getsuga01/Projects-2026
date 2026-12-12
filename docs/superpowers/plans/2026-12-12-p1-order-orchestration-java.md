# Order Orchestration (Java Spring Boot) — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build a modular-monolith order-to-payment backend in Java Spring Boot that proves distributed-consistency decisions: Saga orchestration, Outbox pattern, idempotency, circuit breaking, and distributed tracing.

**Architecture:** Modular monolith with clear bounded contexts (orders, payments, inventory, notifications). Kafka for inter-context events via Spring Cloud Stream. Outbox table in PostgreSQL for reliable event publishing. Resilience4j for circuit breaker/rate limiting. Micrometer + OpenTelemetry for traces/metrics. Tests with Testcontainers + ArchUnit.

**Tech Stack:** Java 21, Spring Boot 3.4+, Spring Cloud Stream, Kafka, PostgreSQL, Resilience4j, Micrometer, OpenTelemetry Java agent, ArchUnit, JUnit 5, Testcontainers, Maven, Docker Compose, GitHub Actions.

**Spec:** docs/superpowers/specs/2026-12-12-portfolio-senior-design.md (section P1)

## Global Constraints
- Java 21 minimum; Spring Boot 3.4+.
- PostgreSQL as single source of truth; Kafka only for events, not state.
- No frontend; API-first with OpenAPI docs via SpringDoc.
- Docker Compose must bring up app + Kafka + PostgreSQL + Zipkin with one command.
- No secrets in git; `.env.example` only.
- One ADR per significant decision; ADR-001 covers Saga vs distributed transaction.
- CI pipeline: lint (checkstyle/spotless), build, unit tests, integration tests with Testcontainers, dependency scan, image build.

## Review Focus
1. Duplicate order submission with same idempotency key must not create two orders.
2. Payment failure after order created must trigger compensation (cancel order / release inventory).
3. Kafka consumer must be idempotent and handle poison-pill messages without crashing.
4. OpenTelemetry trace ID must propagate across order → payment → inventory service calls.
5. Circuit breaker must open after N payment failures and fall back gracefully.

---

### Task 1: Scaffold project, Docker Compose, and CI

**Files:**
- Create: `order-orchestration/pom.xml`
- Create: `order-orchestration/src/main/java/com/portfolio/order/OrderApplication.java`
- Create: `order-orchestration/docker-compose.yml`
- Create: `order-orchestration/.github/workflows/ci.yml`
- Create: `order-orchestration/.env.example`
- Create: `order-orchestration/README.md`

**Interfaces:**
- Consumes: nothing (project root).
- Produces: runnable Spring Boot app exposing `/actuator/health`; `docker compose up` starts app, PostgreSQL, Kafka, Zipkin.

- [ ] **Step 1: Write failing test** — none (scaffolding task).
- [ ] **Step 2: Create Maven project** with `spring-boot-starter-web`, `spring-boot-starter-actuator`, `spring-boot-starter-data-jpa`, `postgresql`, `spring-cloud-stream`, `spring-kafka`, `micrometer-tracing`, `opentelemetry`, `resilience4j-spring-boot3`, `testcontainers`, `junit5`, `archunit`, `springdoc-openapi`.
- [ ] **Step 3: Create `docker-compose.yml`** with services: app, postgres (15), kafka (KRaft), zipkin. App waits for postgres/kafka.
- [ ] **Step 4: Create CI workflow** on push/PR: `mvn -B verify` and `docker compose up --abort-on-container-exit`.
- [ ] **Step 5: Verify `docker compose up`** starts and `/actuator/health` returns UP.
- [ ] **Step 6: Commit** `feat: scaffold Java Spring Boot order orchestration project`

---

### Task 2: Order domain, idempotent create-order API, and Outbox

**Files:**
- Create: `order-orchestration/src/main/java/com/portfolio/order/domain/Order.java`
- Create: `order-orchestration/src/main/java/com/portfolio/order/domain/OrderRepository.java`
- Create: `order-orchestration/src/main/java/com/portfolio/order/domain/OutboxEvent.java`
- Create: `order-orchestration/src/main/java/com/portfolio/order/api/OrderController.java`
- Create: `order-orchestration/src/main/java/com/portfolio/order/api/OrderRequest.java`
- Create: `order-orchestration/src/main/java/com/portfolio/order/api/OrderResponse.java`
- Create: `order-orchestration/src/test/java/com/portfolio/order/api/OrderControllerTest.java`
- Create: `order-orchestration/src/test/java/com/portfolio/order/domain/OrderRepositoryTest.java`

**Interfaces:**
- Consumes: PostgreSQL connection from Task 1.
- Produces: `POST /orders` with `idempotency-key` header; returns `201 Created` with order ID; idempotent replays return same order.

- [ ] **Step 1: Write failing test** — `OrderControllerTest` posts same idempotency key twice, expects exactly one order row and same ID.

```java
@Test
void createOrder_isIdempotentByKey(TestContainersExtension postgres) {
    String key = "key-1";
    var first = postOrder(key);
    var second = postOrder(key);
    assertEquals(first.getId(), second.getId());
    assertEquals(1, orderRepository.count());
}
```

- [ ] **Step 2: Run test to verify it fails** — `mvn -B test -Dtest=OrderControllerTest` → compilation/test failure.
- [ ] **Step 3: Implement `Order` entity** with id, status (CREATED, PAID, CANCELLED, FAILED), idempotency key (unique), total, createdAt.
- [ ] **Step 4: Implement `OrderRepository`** JPA repository.
- [ ] **Step 5: Implement `OrderController.createOrder`** — check idempotency key, save order in same transaction as outbox event, publish via transactional outbox.
- [ ] **Step 6: Implement `OutboxEvent` table** and transactional outbox relay (polling or Kafka transaction).
- [ ] **Step 7: Run tests to verify they pass.**
- [ ] **Step 8: Commit** `feat: idempotent create-order with outbox pattern`

---

### Task 3: Payment context with Saga compensation and circuit breaker

**Files:**
- Create: `order-orchestration/src/main/java/com/portfolio/payment/domain/Payment.java`
- Create: `order-orchestration/src/main/java/com/portfolio/payment/domain/PaymentRepository.java`
- Create: `order-orchestration/src/main/java/com/portfolio/payment/api/PaymentController.java`
- Create: `order-orchestration/src/main/java/com/portfolio/payment/service/PaymentService.java`
- Create: `order-orchestration/src/main/java/com/portfolio/payment/service/OrderSaga.java`
- Create: `order-orchestration/src/test/java/com/portfolio/payment/service/PaymentServiceTest.java`
- Create: `order-orchestration/src/test/java/com/portfolio/payment/service/OrderSagaTest.java`

**Interfaces:**
- Consumes: `OrderCreated` event from outbox (Task 2).
- Produces: `POST /payments` with payment attempt; on failure publishes `PaymentFailed` and triggers order compensation.

- [ ] **Step 1: Write failing test** — `OrderSagaTest` simulates payment failure, expects order status transitions to CANCELLED and inventory released.

```java
@Test
void saga_compensatesOrderOnPaymentFailure() {
    var order = orderRepository.save(new Order(...));
    saga.handle(new PaymentFailed(order.getId(), "insufficient_funds"));
    assertEquals(Order.Status.CANCELLED, orderRepository.findById(order.getId()).get().getStatus());
}
```

- [ ] **Step 2: Run test to verify it fails.**
- [ ] **Step 3: Implement `Payment` entity** and `PaymentRepository`.
- [ ] **Step 4: Implement `PaymentService.charge`** with Resilience4j circuit breaker on external payment gateway simulation; record success/failure metrics.
- [ ] **Step 5: Implement `OrderSaga`** — consumes `OrderCreated`, calls `PaymentService`, on success publishes `PaymentCompleted`, on failure publishes `PaymentFailed` and marks order cancelled.
- [ ] **Step 6: Implement `PaymentController`** for manual payment creation and idempotency.
- [ ] **Step 7: Run tests to verify they pass.**
- [ ] **Step 8: Commit** `feat: payment saga with compensation and circuit breaker`

---

### Task 4: Inventory context and event consumers

**Files:**
- Create: `order-orchestration/src/main/java/com/portfolio/inventory/domain/Inventory.java`
- Create: `order-orchestration/src/main/java/com/portfolio/inventory/domain/InventoryRepository.java`
- Create: `order-orchestration/src/main/java/com/portfolio/inventory/service/InventoryService.java`
- Create: `order-orchestration/src/main/java/com/portfolio/inventory/consumer/OrderEventConsumer.java`
- Create: `order-orchestration/src/test/java/com/portfolio/inventory/consumer/OrderEventConsumerTest.java`

**Interfaces:**
- Consumes: `OrderCreated` / `OrderCancelled` events from Kafka.
- Produces: inventory reservation/release; `GET /inventory/{sku}` availability.

- [ ] **Step 1: Write failing test** — consumer receives `OrderCreated`, reserves SKU; receives `OrderCancelled`, releases SKU; duplicate event is idempotent.

```java
@Test
void consumer_reservesAndReleasesInventory_idempotently() {
    consumer.on(new OrderCreated(orderId, sku, qty));
    assertEquals(qty, inventoryRepository.reservedFor(sku));
    consumer.on(new OrderCreated(orderId, sku, qty)); // duplicate
    assertEquals(qty, inventoryRepository.reservedFor(sku));
    consumer.on(new OrderCancelled(orderId));
    assertEquals(0, inventoryRepository.reservedFor(sku));
}
```

- [ ] **Step 2: Run test to verify it fails.**
- [ ] **Step 3: Implement `Inventory` entity** with sku, available, reserved.
- [ ] **Step 4: Implement `InventoryService.reserve` / `release`.**
- [ ] **Step 5: Implement `OrderEventConsumer`** Kafka listener with manual ack, idempotency by event ID, dead-letter handling for poison pills.
- [ ] **Step 6: Run tests to verify they pass.**
- [ ] **Step 7: Commit** `feat: inventory context with idempotent event consumers`

---

### Task 5: Notifications context and observability

**Files:**
- Create: `order-orchestration/src/main/java/com/portfolio/notification/domain/Notification.java`
- Create: `order-orchestration/src/main/java/com/portfolio/notification/service/NotificationService.java`
- Create: `order-orchestration/src/main/java/com/portfolio/notification/consumer/NotificationEventConsumer.java`
- Create: `order-orchestration/src/main/java/com/portfolio/observability/TraceConfig.java`
- Create: `order-orchestration/src/test/java/com/portfolio/observability/DistributedTracingTest.java`
- Create: `order-orchestration/docs/adr/ADR-001-saga-vs-distributed-transaction.md`
- Modify: `order-orchestration/README.md` — add run/test/observe instructions.

**Interfaces:**
- Consumes: `PaymentCompleted`, `PaymentFailed`, `OrderCancelled` events.
- Produces: email/sms simulation logs; OpenTelemetry traces exported to Zipkin.

- [ ] **Step 1: Write failing test** — `DistributedTracingTest` creates order via Testcontainers and asserts a trace ID appears in logs and spans exist in Zipkin for order→payment→inventory.

```java
@Test
void createOrder_producesDistributedTrace() {
    var response = postOrder();
    assertNotNull(response.getTraceId());
    // assert zipkin has spans for order, payment, inventory services
    assertTrue(zipkin.hasTrace(response.getTraceId()));
}
```

- [ ] **Step 2: Run test to verify it fails.**
- [ ] **Step 3: Implement `NotificationService`** — simulates sending notification, logs with trace ID.
- [ ] **Step 4: Implement `NotificationEventConsumer`** — Kafka listener for payment/order events.
- [ ] **Step 5: Configure OpenTelemetry** in `TraceConfig` — service name `order-orchestration`, exporter to Zipkin, trace propagation (W3C).
- [ ] **Step 6: Write ADR-001** documenting Saga (choreography/orchestration) vs two-phase commit trade-off; chosen: choreographed Saga with outbox.
- [ ] **Step 7: Run tests to verify they pass.**
- [ ] **Step 8: Commit** `feat: notifications, observability, and ADR-001`

---

### Task 6: Contract tests, ArchUnit rules, and README completion

**Files:**
- Create: `order-orchestration/src/test/java/com/portfolio/arch/ArchitectureTest.java`
- Create: `order-orchestration/src/test/java/com/portfolio/contract/OrderApiContractTest.java`
- Modify: `order-orchestration/README.md`

**Interfaces:**
- Consumes: all previous tasks.
- Produces: enforced layering (controllers → services → repositories), no direct controller-to-repository calls, API contract snapshot.

- [ ] **Step 1: Write ArchUnit test** — controllers depend only on services; services depend only on repositories; no cyclic dependencies.
- [ ] **Step 2: Write contract test** — POST /orders schema and status codes; GET /orders/{id}; idempotency header behavior.
- [ ] **Step 3: Run ArchUnit and contract tests.**
- [ ] **Step 4: Complete README** — problem, stack, decisions, run commands, observability (Zipkin URL), security notes, limitations, roadmap.
- [ ] **Step 5: Commit** `test: add ArchUnit rules and API contract tests`
