# System Architecture — Smart Parking Lot Management System

## 1. Executive summary

This backend is the **authoritative state machine** for a multi-floor parking facility. It owns vehicle identity, spot occupancy, ticket lifecycle, and fee settlement. Clients interact only through REST; all invariants (no double booking, atomic check-in/out, consistent availability) are enforced server-side inside a **layered modular monolith** built on Spring Boot 3 and Java 21.

The design optimizes for:

- **Correctness under concurrency** — allocation is a contested resource; locking is explicit.
- **Evolving business rules** — pricing and allocation algorithms are strategy-pluggable (Open/Closed Principle).
- **Operational clarity** — PostgreSQL is the source of truth; Redis is an acceleration layer, not a second database of record.

---

## 2. Architectural style and boundaries

### 2.1 Layered modular monolith

```
┌─────────────────────────────────────────────────────────────────┐
│                        HTTP / JSON (REST)                        │
└───────────────────────────────┬─────────────────────────────────┘
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│  Presentation   com.smartparking.controller                      │
│                 com.smartparking.dto.{request,response}          │
│  • Validation, OpenAPI metadata, HTTP semantics only             │
└───────────────────────────────┬─────────────────────────────────┘
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│  Application    com.smartparking.service                         │
│  • ParkingService orchestrates use cases                         │
│  • @Transactional boundaries                                     │
└───────┬─────────────────┬─────────────────┬─────────────────────┘
        ▼                 ▼                 ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────────────────┐
│ Allocation   │  │ Fee engine   │  │ Infrastructure helpers   │
│ strategies   │  │ strategies   │  │ cache, distributed lock  │
└──────┬───────┘  └──────┬───────┘  └────────────┬─────────────┘
       │                 │                       │
       └─────────────────┼───────────────────────┘
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│  Persistence    com.smartparking.repository (Spring Data JPA)    │
│  Domain         com.smartparking.domain.{entity,enums}           │
└───────────────────────────────┬─────────────────────────────────┘
                                ▼
                    PostgreSQL (ACID)     Redis (cache / optional lock)
```

**Inbound dependencies flow downward only.** Controllers never touch repositories; strategies never start transactions.

### 2.2 Package map (production layout)

```
com.smartparking
├── controller          REST adapters
├── domain.entity / enums
├── dto.request / response
├── service             ParkingService (facade interface)
│   ├── impl            ParkingServiceImpl (orchestration only)
│   ├── allocation      ParkingAllocationService
│   ├── ticket          TicketService
│   ├── vehicle         VehicleService
│   ├── fee             FeeCalculationService
│   └── spot            ParkingSpotService
├── strategy.allocation / fee
├── repository
├── mapper              Entity ↔ DTO transforms
├── validator           Reusable business rules
├── cache / lock
├── event               Domain events (+ ParkingEventPublisher)
├── scheduler           Scheduled maintenance jobs
├── config / exception
```

| Package | Role | Must not contain |
|---------|------|------------------|
| `controller` | REST adapters | Business rules, SQL |
| `dto.request` / `dto.response` | API contracts | JPA annotations |
| `service.impl` | Use-case orchestration | Allocation algorithms, fee math |
| `service.*` (subpackages) | Focused application services | HTTP types |
| `mapper` | Entity ↔ DTO mapping | Validation, persistence |
| `validator` | Business rule checks | HTTP, transactions |
| `strategy.*` | Algorithms | Persistence calls |
| `repository` | Persistence ports | Business branching |
| `event` | Domain events for async/Kafka later | Side effects |
| `scheduler` | Time-based housekeeping | Core request path logic |
| `exception` | Error taxonomy + `@RestControllerAdvice` | — |

---

## 3. Domain model and persistence

### 3.1 Entity-relationship view

```
ParkingLot (1) ──< ParkingFloor (N) ──< ParkingSpot (N)
                                              │
Vehicle (1) ──< ParkingTicket (N) >──────────┘
                     (spot_id, vehicle_id, entry/exit, amount, status)
```

### 3.2 Aggregate responsibilities

| Entity | Aggregate root? | Invariants |
|--------|-----------------|------------|
| `ParkingLot` | Yes (structural) | Unique name; owns floors |
| `ParkingFloor` | Part of lot | Unique `(lot_id, floor_number)` |
| `ParkingSpot` | Part of lot | Unique `(floor_id, spot_number)`; `occupied` reflects reality; `@Version` for optimistic concurrency |
| `Vehicle` | Yes (identity) | Unique `vehicle_number`; type drives spot compatibility |
| `ParkingTicket` | Yes (session) | At most one `ACTIVE` ticket per vehicle; completed tickets are immutable |

### 3.3 Schema highlights (Flyway `V1`, `V2`)

| Table | Critical columns | Index rationale |
|-------|------------------|-----------------|
| `vehicles` | `vehicle_number` UNIQUE | O(1) lookup on entry/exit |
| `parking_spots` | `occupied`, `spot_type`, `version` | Composite index `(occupied, spot_type)` for allocation queries |
| `parking_tickets` | `status`, FKs | `status` + `(vehicle_id, status)` for active ticket resolution |

**PostgreSQL** provides ACID transactions so ticket creation and spot occupation commit or roll back together.

### 3.4 Vehicle ↔ spot type compatibility

| `VehicleType` | Required `SpotType` |
|---------------|---------------------|
| `MOTORCYCLE` | `MOTORCYCLE` |
| `CAR` | `CAR` |
| `BUS` | `BUS` |

Mapped in `VehicleSpotMapper`; enforced before allocation query runs.

---

## 4. Core use cases (application flows)

### 4.1 Vehicle entry (`POST /parking/entry`)

```
Client → ParkingController → ParkingServiceImpl → [specialized services]
  1. Normalize plate (trim, uppercase)
  2. Reject if ACTIVE ticket exists → 409
  3. Optional Redis lock: allocate:{SPOT_TYPE}
  4. BEGIN TRANSACTION
  5. findAvailableForUpdate(spotType)  -- pessimistic row lock
  6. AllocationStrategy.selectSpot(candidates)
  7. If null → 400 ParkingSpotUnavailable
  8. spot.occupied = true; save spot
  9. upsert Vehicle; create ParkingTicket ACTIVE
 10. COMMIT; invalidate availability cache
 11. Release Redis lock
```

**Consistency guarantee:** Steps 8–9 share one transaction. A failure after ticket insert but before spot save cannot occur without full rollback.

### 4.2 Vehicle exit (`POST /parking/exit`)

```
  1. Load ACTIVE ticket by vehicle_number (404 if missing)
  2. FeeEngine.calculateFee(type, duration)  -- strategy by vehicle type
  3. ticket → COMPLETED, set exit_time, amount
  4. spot.occupied = false
  5. Invalidate cache for spot type
```

Duration uses wall-clock `Instant`; billing rounds partial hours up with a **minimum one-hour charge**.

### 4.3 Availability (`GET /parking/availability`)

Read path: Redis cache per `SpotType` (TTL 2 minutes) → on miss, `COUNT` from DB → populate cache.

Write path (entry/exit): explicit **cache invalidation** for affected type — avoids stale reads without write-through complexity.

### 4.4 Active ticket inquiry (`GET /parking/ticket/active`) — Phase 2

Read-only transactional lookup for operations dashboards and customer “where am I parked?” queries. Returns floor/spot/timestamps; **404** when no `ACTIVE` ticket.

---

## 5. Strategy engines

### 5.1 Allocation (`ParkingAllocationStrategy`)

| Implementation | Selection policy | When to use |
|----------------|------------------|-------------|
| `FirstAvailableStrategy` | First row from ordered query (floor ↑, spot ↑) | Default; predictable, fast |
| `NearestSpotStrategy` | Min floor, then min spot number | Minimize vertical travel |
| `SmartAllocationStrategy` | Lowest spot on busiest floor of same type | Fragmentation reduction (heuristic) |

Resolved at runtime by `AllocationStrategyFactory` from `parking.allocation-strategy` (`FIRST_AVAILABLE` | `NEAREST_SPOT` | `SMART`).

**Design note:** Strategies receive **already-locked candidate rows**; they only decide *which* row, not *whether* locking occurred.

### 5.2 Fee calculation (`FeeStrategy` + `FeeEngine`)

| Strategy | Hourly rate (USD) | Supports |
|----------|-------------------|----------|
| `BikeFeeStrategy` | 1.00 | `MOTORCYCLE` |
| `CarFeeStrategy` | 3.50 | `CAR` |
| `BusFeeStrategy` | 8.00 | `BUS` |

`FeeEngine` selects the first supporting strategy (extensible to chained/priority rules later).

Billing formula:

```
billableHours = max(1, wholeHours + (remainingMinutes > 0 ? 1 : 0))
fee = rate × billableHours
```

---

## 6. Concurrency and reliability

### 6.1 Threat model

| Scenario | Risk | Mitigation |
|----------|------|------------|
| Two cars, one remaining spot | Double allocation | `PESSIMISTIC_WRITE` on candidate spots |
| Concurrent spot update | Lost update | `@Version` optimistic lock → 409 retry message |
| Multi-instance allocation | Race across JVMs | Optional Redis `SET NX` lock per spot type |
| Partial failure mid check-in | Orphan ticket / ghost occupancy | Single `@Transactional` service method |

### 6.2 Locking stack (recommended production order)

1. **Database transaction** (mandatory)
2. **Pessimistic row locks** on allocation query (mandatory)
3. **Optimistic version** on spot entity (mandatory)
4. **Redis distributed lock** (optional, `parking.redis-lock-enabled=true`)

### 6.3 Failure semantics (HTTP)

| Condition | Status | Body |
|-----------|--------|------|
| Validation error | 400 | `ErrorResponse` |
| No compatible spot | 400 | — |
| Duplicate entry | 409 | — |
| No active ticket | 404 | — |
| Optimistic conflict | 409 | Retry guidance |
| Lock not acquired | 503 | — |

Centralized in `GlobalExceptionHandler` — controllers stay free of try/catch.

---

## 7. Cross-cutting concerns

| Concern | Implementation |
|---------|----------------|
| API documentation | SpringDoc OpenAPI 3 (`/swagger-ui.html`) |
| Health | Actuator `/actuator/health` |
| Metrics | Prometheus scrape via Micrometer |
| Migrations | Flyway versioned SQL |
| Logging | SLF4J + Logback; structured messages on allocation/exit |
| Configuration | `application.yml` + `ParkingProperties` (`@ConfigurationProperties`) |
| Build | **Gradle 8.10** (`build.gradle.kts`, wrapper) — no Maven |

---

## 8. Deployment topology

```
┌──────────────┐     ┌─────────────────────────────┐
│   Client     │────▶│  Spring Boot container :8080 │
└──────────────┘     └───────────┬─────────────────┘
                                 │
              ┌──────────────────┼──────────────────┐
              ▼                  ▼                  ▼
      ┌──────────────┐   ┌──────────────┐   ┌─────────────┐
      │ PostgreSQL   │   │    Redis     │   │ Prometheus  │
      │   :5432      │   │    :6379     │   │  (optional) │
      └──────────────┘   └──────────────┘   └─────────────┘
```

`docker-compose.yml` wires all three for local and demo environments.

---

## 9. Evolution path (without re-architecture)

New capabilities attach at clear seams:

| Feature | Extension point |
|---------|-----------------|
| Dynamic pricing | New `FeeStrategy` + config |
| VIP / EV priority | New `ParkingAllocationStrategy` |
| Reservations | Pre-entry `ParkingTicket` state + scheduler |
| Payments | Post-exit listener on `COMPLETED` tickets |
| AuthN/Z | Spring Security filter chain above controllers |
| Eventing | Domain events from `ParkingService` after commit |

The monolith can later be split at **service package boundaries** if traffic warrants microservices.

---

## 10. Architecture quality attributes

| Attribute | Mechanism |
|-----------|-----------|
| **Scalability** | Stateless API; horizontal pod scaling + Redis lock |
| **Maintainability** | Layered packages; strategy isolation |
| **Extensibility** | Strategy + factory patterns |
| **Performance** | Indexed allocation query; Redis read cache |
| **Reliability** | ACID Postgres; transactional service layer |
| **Observability** | Actuator, Prometheus, structured logs |
| **Testability** | H2 integration tests; pure unit tests on strategies |

This architecture is suitable for production parking operations, technical interviews, and incremental product expansion through Phase 4.
