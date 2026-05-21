# Implementation Roadmap — Phased Delivery

## Purpose of this document

Phases decompose delivery into **verifiable increments**. Each phase ends with runnable software, automated tests, and deployable artifacts. Dependencies are strict: later phases assume earlier invariants (schema, APIs, concurrency model) are stable.

---

## Phase overview

| Phase | Theme | Status | Primary outcome |
|-------|-------|--------|-----------------|
| **1** | Core parking lifecycle | ✅ Complete | Entry, exit, availability, persistence, strategies |
| **2** | Inquiry + quality gate | ✅ Complete | Active ticket API, full test suite, documentation |
| **3** | Operations & observability | 🔲 Planned | Admin APIs, production telemetry |
| **4** | Product platform | 🔲 Planned | Security, payments, reservations, analytics |

```
Phase 1 ──▶ Phase 2 ──▶ Phase 3 ──▶ Phase 4
 (domain)    (quality)    (ops)      (product)
```

---

## Phase 1 — Core parking lifecycle ✅

### Objectives

Establish the minimum viable backend: a vehicle can enter, receive a spot, exit, pay a fee, and the system reflects occupancy in real time.

### Delivered capabilities

| # | Capability | Technical realization |
|---|------------|----------------------|
| 1.1 | Structural model | `ParkingLot` → `ParkingFloor` → `ParkingSpot` hierarchy |
| 1.2 | Session model | `Vehicle` + `ParkingTicket` with `ACTIVE` / `COMPLETED` |
| 1.3 | Schema governance | Flyway `V1__init_schema.sql`, `V2__seed_demo_lot.sql` |
| 1.4 | Entry API | `POST /parking/entry` — allocate + ticket |
| 1.5 | Exit API | `POST /parking/exit` — fee + free spot |
| 1.6 | Availability API | `GET /parking/availability` |
| 1.7 | Allocation strategies | First-available, nearest, smart |
| 1.8 | Fee strategies | Motorcycle / car / bus hourly rates |
| 1.9 | Concurrency | Pessimistic + optimistic locking |
| 1.10 | Cache layer | Redis-backed availability counts |
| 1.11 | API contracts | `dto.request` / `dto.response` separation |
| 1.12 | Error model | `GlobalExceptionHandler` + `ErrorResponse` |
| 1.13 | Containerization | `Dockerfile`, `docker-compose.yml` |

### Exit criteria (met)

- [x] Demo lot seeded (2 floors × 32 spots = 64 total)
- [x] Docker Compose brings up Postgres + Redis + app
- [x] Swagger documents all Phase 1 endpoints
- [x] No business logic in controllers

### Demo data specification

**Downtown Smart Lot** — per floor:

- 10 × `MOTORCYCLE`
- 20 × `CAR`
- 2 × `BUS`

---

## Phase 2 — Ticket inquiry & engineering quality gate ✅

### Objectives

Add operational read APIs and prove correctness through automated tests before scaling features.

### Delivered capabilities

| # | Capability | Technical realization |
|---|------------|----------------------|
| 2.1 | Active ticket API | `GET /parking/ticket/active?vehicleNumber=` |
| 2.2 | HTTP semantics fix | `404` for missing ticket; `409` only for duplicate entry |
| 2.3 | Integration tests | `ParkingServiceIntegrationTest` — full lifecycle on H2 |
| 2.4 | Edge-case tests | `ParkingServiceEdgeCaseTest` — 6 business edge scenarios |
| 2.5 | Controller tests | `ParkingControllerTest` — MockMvc contract tests |
| 2.6 | Exception tests | `GlobalExceptionHandlerTest` |
| 2.7 | Unit tests | Fee engine, allocation, mapper, lock manager |
| 2.8 | Test infrastructure | `application-test.yml`, `MockitoRedisTestConfig`, `ParkingTestFixtures` |
| 2.9 | Documentation set | `docs/1` through `docs/4` |

### Exit criteria (met)

- [x] `./gradlew test` passes (unit + integration + edge + controller)
- [x] Active ticket returns spot location for parked vehicle
- [x] Duplicate entry and full-lot scenarios covered by tests

---

## Phase 3 — Operations & observability 🔲 Planned

### Objectives

Make the system operable by facility managers and SREs without database access.

### Planned deliverables

| # | Deliverable | Description |
|---|-------------|-------------|
| 3.1 | Lot administration API | CRUD floors/spots; configure lot metadata |
| 3.2 | Strategy management API | Switch allocation strategy at runtime (config service) |
| 3.3 | Request correlation | `X-Request-Id` / MDC propagation in logs |
| 3.4 | Custom metrics | Allocation latency histogram, occupancy gauge |
| 3.5 | Grafana dashboards | API p95, DB pool, Redis hit rate |
| 3.6 | Production Redis profile | Enable distributed locks in multi-replica deploy |
| 3.7 | CI pipeline | GitHub Actions: build, test, optional Sonar |

### Entry criteria

- Phase 2 test suite green on `main`
- Docker Compose smoke test documented

### Exit criteria

- Admin can add a floor without SQL
- Dashboards show live occupancy and error rate

---

## Phase 4 — Product platform extensions 🔲 Planned

### Objectives

Transform the parking backend into a customer-facing product with revenue and access control.

### Planned deliverables

| # | Deliverable | Description |
|---|-------------|-------------|
| 4.1 | JWT authentication | Operator vs customer roles |
| 4.2 | RBAC | `@PreAuthorize` on admin endpoints |
| 4.3 | Reservation engine | Hold spot; expire holds via scheduler |
| 4.4 | Payment integration | Stripe/Razorpay on ticket completion |
| 4.5 | Notification service | Entry/exit webhooks or SMS |
| 4.6 | Analytics module | Daily revenue, peak occupancy |
| 4.7 | Event bus (optional) | Kafka publish on `TicketCompleted` |

### Architectural constraint

Extensions **must** reuse existing aggregates and strategies; no parallel ticket model.

---

## Risk register by phase

| Phase | Risk | Mitigation |
|-------|------|------------|
| 1 | Race on last spot | DB pessimistic lock + version column |
| 2 | Test flakiness | `@Transactional` rollback; mocked Redis |
| 3 | Config drift | Flyway-only schema changes |
| 4 | Payment double-charge | Idempotent payment keys on ticket ID |

---

## Current repository state

**Phases 1 and 2 are production-ready for demo and pilot deployment.**

Recommended next action: begin Phase 3 with `ParkingLotAdminController` and Flyway `V3` for admin-only metadata, while keeping allocation/fee paths unchanged.

---

## Verification commands per phase

| Phase | Verification |
|-------|----------------|
| 1–2 | `./gradlew test` |
| 1–2 | `docker compose up --build` + Swagger smoke |
| 3+ | Load test on `/parking/entry` with k6 (planned) |

See [4-unit-testing.md](./4-unit-testing.md) for the complete test execution guide.
