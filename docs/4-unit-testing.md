# Engineering Test Guide — Unit, Integration & Verification Strategy

## 1. Testing philosophy

Testing for this system prioritizes **behavior over implementation**:

1. **Unit tests** prove strategies and pure logic without Spring — fast, deterministic.
2. **Integration tests** prove `ParkingService` + JPA + transactions against H2 — catches mapping and query bugs.
3. **Web slice tests** prove HTTP contracts and validation — catches controller wiring regressions.
4. **Full-stack smoke** (Docker) proves Postgres, Redis, Flyway, and real HTTP — catches environment issues.

The pyramid is intentionally heavy at the service layer because that is where business invariants live.

```
                    ┌─────────────────────┐
                    │  Manual smoke (few) │
                    └──────────┬──────────┘
                               │
                    ┌──────────▼──────────┐
                    │ @WebMvcTest (4+)    │
                    └──────────┬──────────┘
                               │
         ┌─────────────────────▼─────────────────────┐
         │ @SpringBootTest integration + edge (7+)    │
         └─────────────────────┬─────────────────────┘
                               │
         ┌─────────────────────▼─────────────────────┐
         │ Plain JUnit unit tests (10+)             │
         └─────────────────────────────────────────┘
```

---

## 2. Tooling and dependencies

| Tool | Version (via BOM) | Role |
|------|-------------------|------|
| JUnit 5 | Spring Boot 3.4 | Test runner |
| AssertJ | transitive | Fluent assertions |
| Mockito | transitive | Redis template mock |
| Spring Boot Test | 3.4 | `@SpringBootTest`, `@WebMvcTest` |
| H2 | test scope | In-memory PostgreSQL mode |
| MockMvc | spring-test | Controller HTTP simulation |

No separate Testcontainers dependency in Phase 2 — Docker Compose covers full-stack validation.

---

## 3. Configuration

### 3.1 Profile: `test`

File: `src/test/resources/application-test.yml`

| Property | Value | Reason |
|----------|-------|--------|
| `spring.datasource.url` | `jdbc:h2:mem:...;MODE=PostgreSQL` | Dialect-compatible with production |
| `spring.jpa.hibernate.ddl-auto` | `create-drop` | Schema from entities each run |
| `spring.flyway.enabled` | `false` | Tests use entity-generated schema |
| `spring.autoconfigure.exclude` | Redis auto-config | No broker required in CI |
| `parking.redis-lock-enabled` | `false` | Deterministic allocation tests |

### 3.2 `MockitoRedisTestConfig`

Provides `@Primary` mock `StringRedisTemplate`:

- `get` → `null` (forces DB read path in cache service)
- `set` / `delete` → no-op

This validates cache **logic** without requiring Redis.

### 3.3 `ParkingTestFixtures`

Spring `@Component` that seeds:

- `seedStandardLot()` — 2 CAR, 1 MOTORCYCLE, 1 BUS (integration tests)
- `seedSingleCarSpot()` — 1 CAR only (lot-full edge case)

Uses `ParkingLotRepository`, `ParkingFloorRepository`, `ParkingSpotRepository`.

---

## 4. Test inventory

### 4.1 Unit tests (no Spring context)

| Class | What it proves |
|-------|----------------|
| `FeeEngineTest` | Hourly rates, minimum charge, bus 3-hour billing, exact hour boundary |
| `AllocationStrategyTest` | First-available ordering, nearest floor, smart/null empty list |
| `VehicleValidatorTest` / `VehicleMapperTest` | Type parsing; plate normalization |
| `DistributedLockManagerTest` | Lock disabled → always true; enabled → Redis `setIfAbsent` |

**Run time:** milliseconds.  
**When to add:** Any new `FeeStrategy` or `ParkingAllocationStrategy` implementation.

### 4.2 Integration tests (`@SpringBootTest`)

| Class | What it proves |
|-------|----------------|
| `ParkingServiceIntegrationTest` | Entry → active ticket → availability decrement → exit → availability restore |
| `ParkingServiceEdgeCaseTest` | Duplicate entry, exit without ticket, invalid type, full lot, re-entry after exit, active ticket 404 |

Annotations:

```java
@SpringBootTest
@ActiveProfiles("test")
@Import({MockitoRedisTestConfig.class, ParkingTestFixtures.class})
@Transactional  // rolls back after each test method
```

**Why `@Transactional` on test class:** Isolates tests; each method gets clean DB via rollback.

### 4.3 Web layer tests (`@WebMvcTest`)

| Class | What it proves |
|-------|----------------|
| `ParkingControllerTest` | 201 entry, 200 exit/availability/active, 400 validation |
| `GlobalExceptionHandlerTest` | 404 not found, 409 conflict mapping |

`@MockBean ParkingService` — controllers tested in isolation.

---

## 5. Running tests

### 5.1 Local (Gradle wrapper — recommended)

```bash
cd ParkingLot
gradlew.bat clean test    # Windows
./gradlew clean test      # Linux / macOS
```

Expected: `BUILD SUCCESSFUL`, 0 failures.

Requires **Java 21** on PATH (or `JAVA_HOME` set).

### 5.2 Full-stack API + DB verification

```bash
docker compose up --build -d
# wait for health, then run smoke curls from docs/3-test-cases-and-edge-cases.md §7
docker compose down
```

---

## 6. What each layer catches (examples)

| Bug introduced in | Caught by |
|-------------------|-----------|
| Wrong fee formula | `FeeEngineTest` |
| Wrong spot picked | `AllocationStrategyTest` |
| Forgot to free spot on exit | `ParkingServiceIntegrationTest` |
| Wrong HTTP status for duplicate entry | `GlobalExceptionHandlerTest` |
| Broken JSON field name | `ParkingControllerTest` |
| Flyway typo | Docker Compose startup failure |
| Redis connection misconfig | Docker Compose + smoke |

---

## 7. Writing new tests — conventions

### 7.1 Naming

```
methodUnderTest_condition_expectedOutcome
```

Example: `duplicateEntryThrowsConflict()`

### 7.2 Assertions

Prefer AssertJ:

```java
assertThatThrownBy(() -> service.processEntry(req))
    .isInstanceOf(VehicleAlreadyParkedException.class);
```

### 7.3 Adding a new API endpoint

1. Request/response DTO with validation annotations.
2. Service method with `@Transactional` boundary.
3. Controller method returning correct `ResponseEntity` status.
4. `ParkingServiceIntegrationTest` happy path.
5. `ParkingControllerTest` MockMvc status + JSON path.
6. `GlobalExceptionHandlerTest` if new exception type.

### 7.4 Adding a new strategy

1. Implement interface in `strategy.*` package.
2. Register in factory (`AllocationStrategyFactory` or `FeeEngine` list injection).
3. Dedicated unit test class with table-driven cases.
4. Optional: property in `application-test.yml` for integration verification.

---

## 8. CI recommendation (GitHub Actions)

```yaml
name: CI
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
      - run: ./gradlew clean test
```

Phase 3 adds `docker compose` job for smoke tests.

---

## 9. Coverage targets (Phase 2 baseline)

| Package | Line coverage goal |
|---------|-------------------|
| `strategy.*` | ≥ 90% |
| `service` | ≥ 85% |
| `controller` | ≥ 80% (via MockMvc) |
| `exception` | All handlers hit |

JaCoCo plugin can be added in Phase 3 (`build.gradle.kts`).

---

## 10. Troubleshooting

| Symptom | Likely cause | Fix |
|---------|--------------|-----|
| Redis connection refused in test | Redis auto-config not excluded | Check `application-test.yml` exclude |
| `Floor` detached / no id | Floor not persisted before spot | Use `ParkingTestFixtures.saveFloor` |
| Tests pass alone, fail in suite | Shared static state | Ensure `@Transactional` rollback |
| `java` not found | JDK 21 not on PATH | Install JDK 21; set `JAVA_HOME` |

---

## 11. Sign-off

Before merging to `main`:

```bash
./gradlew clean test
```

All tests green + Docker smoke (§5.2) = **Phase 2 quality gate satisfied**.

Refer to [3-test-cases-and-edge-cases.md](./3-test-cases-and-edge-cases.md) for the complete scenario catalog.
