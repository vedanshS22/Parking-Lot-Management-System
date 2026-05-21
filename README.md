# Smart Parking Lot Management System

Production-style Spring Boot backend for multi-floor parking: vehicle check-in/out, concurrency-safe spot allocation, fee calculation, and real-time availability.

## Documentation (architecture & engineering)

| Document | Contents |
|----------|----------|
| [docs/1-architecture.md](docs/1-architecture.md) | Layered monolith, domain model, use-case flows, concurrency, deployment |
| [docs/2-phases.md](docs/2-phases.md) | Phased roadmap (Phases 1–4), deliverables, exit criteria |
| [docs/3-test-cases-and-edge-cases.md](docs/3-test-cases-and-edge-cases.md) | API contracts, functional & edge-case matrix, SQL verification |
| [docs/4-unit-testing.md](docs/4-unit-testing.md) | Test pyramid, inventory, CI, conventions |

## Architecture

| Layer | Responsibility |
|-------|----------------|
| **Controller** | REST APIs, DTO validation |
| **Service** | Orchestration, transactions |
| **Allocation engine** | Strategy-based spot selection |
| **Fee engine** | Strategy-based pricing by vehicle type |
| **Lock manager** | Optional Redis distributed locks |
| **Repository** | JPA persistence with pessimistic/optimistic locking |
| **Cache** | Redis availability counts |

## Tech stack

- Java 21, Spring Boot 3.4, **Gradle 8.10**
- PostgreSQL + Flyway migrations
- Redis cache (optional distributed locks)
- Swagger UI, Actuator + Prometheus

## Quick start

### With Docker (recommended)

```bash
docker compose up --build
```

- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

### Local development

Start dependencies:

```bash
docker compose up postgres redis -d
```

Run the app:

```bash
# Windows
gradlew.bat bootRun

# Linux / macOS
./gradlew bootRun
```

## API

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/parking/entry` | Allocate spot and create ticket |
| `POST` | `/parking/exit` | Close ticket, free spot, calculate fee |
| `GET` | `/parking/availability` | Available spots by type |
| `GET` | `/parking/ticket/active?vehicleNumber=` | Active ticket lookup (Phase 2) |

### Entry

```json
POST /parking/entry
{
  "vehicleNumber": "ABC-1234",
  "vehicleType": "CAR"
}
```

### Exit

```json
POST /parking/exit
{
  "vehicleNumber": "ABC-1234"
}
```

### Availability response

```json
GET /parking/availability
{
  "bySpotType": [
    { "spotType": "MOTORCYCLE", "availableCount": 20 },
    { "spotType": "CAR", "availableCount": 40 },
    { "spotType": "BUS", "availableCount": 4 }
  ],
  "totalAvailable": 64
}
```

## Configuration

`application.yml`:

| Property | Default | Description |
|----------|---------|-------------|
| `parking.allocation-strategy` | `FIRST_AVAILABLE` | `FIRST_AVAILABLE`, `NEAREST_SPOT`, `SMART` |
| `parking.redis-lock-enabled` | `false` | Enable Redis locks for horizontal scale |

## Concurrency

- **Pessimistic locking**: `SELECT FOR UPDATE` when loading candidate spots
- **Optimistic locking**: `@Version` on `parking_spots` for concurrent updates
- **Transactions**: `@Transactional` on entry/exit flows
- **Optional Redis lock**: per spot-type allocation key

## Demo data

Flyway seeds **Downtown Smart Lot** with 2 floors:

- 10 motorcycle, 20 car, 2 bus spots per floor (64 total spots)

## Tests

```bash
gradlew.bat test        # Windows
./gradlew test          # Linux / macOS
```
