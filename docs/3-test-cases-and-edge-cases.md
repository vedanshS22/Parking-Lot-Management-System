# Test Cases & Edge Cases — Smart Parking Lot

> **Verification mode:** Gradle + H2 in-memory database + mocked Redis. **No Docker required** for automated sign-off.

---

## 1. How to run all tests (no Docker)

```bash
gradlew.bat clean test    # Windows
./gradlew clean test      # Linux / macOS
```

Report: `build/reports/tests/test/index.html`

---

## 2. Test layers (what each layer proves)

| Layer | Test classes | Proves |
|-------|--------------|--------|
| **API (HTTP)** | `ParkingApiIntegrationTest`, `ParkingControllerTest`, `GlobalExceptionHandlerTest` | Endpoints return correct status codes and JSON; validation works |
| **Database (JPA/H2)** | `DatabasePersistenceTest`, `ParkingServiceIntegrationTest` | Rows written to `vehicles`, `parking_spots`, `parking_tickets`; occupancy and fees correct |
| **Service / business** | `ParkingServiceIntegrationTest`, `ParkingServiceEdgeCaseTest` | Orchestration, transactions, invariants |
| **Allocation strategy** | `AllocationStrategyTest`, `AllocationStrategyFactoryTest` | Algorithm selection; factory wiring |
| **Fee strategy** | `FeeEngineTest` | Tariff math per vehicle type |
| **Infrastructure** | `VehicleSpotMapperTest`, `DistributedLockManagerTest` | Mapping, optional Redis lock |

---

## 3. API test cases

| ID | Endpoint | Scenario | Expected HTTP | Automated test |
|----|----------|----------|---------------|----------------|
| API-01 | `POST /parking/entry` | Valid CAR check-in | 201 | `ParkingApiIntegrationTest.apiEntryExitPersistsToDatabase` |
| API-02 | `POST /parking/entry` | Valid BUS check-in | 201, `spotType=BUS` | `ParkingApiIntegrationTest.busEntryAllocatesBusSpotInDatabase` |
| API-03 | `POST /parking/exit` | Valid checkout | 200, `status=COMPLETED`, `amount` present | `ParkingApiIntegrationTest.apiEntryExitPersistsToDatabase` |
| API-04 | `GET /parking/ticket/active` | Vehicle parked | 200, `status=ACTIVE` | `ParkingApiIntegrationTest.apiEntryExitPersistsToDatabase` |
| API-05 | `GET /parking/availability` | Baseline + after entry | 200, count decreases by 1 | `ParkingApiIntegrationTest.availabilityReflectsOccupancy` |
| API-06 | `POST /parking/entry` | Duplicate plate | 409 | `ParkingApiIntegrationTest.duplicateEntryReturns409` |
| API-07 | `POST /parking/entry` | Invalid type `TRUCK` | 400 | `ParkingApiIntegrationTest.invalidVehicleTypeReturns400` |
| API-08 | `POST /parking/exit` | No active ticket | 404 | `ParkingApiIntegrationTest.exitWithoutActiveTicketReturns404` |
| API-09 | `GET /parking/ticket/active` | Not parked | 404 | `ParkingApiIntegrationTest.activeTicketNotFoundReturns404` |
| API-10 | `POST /parking/entry` | Blank plate (validation) | 400 | `ParkingControllerTest.entryValidationFailsForBlankPlate` |
| API-11 | Controller contract | Entry 201 / exit 200 / availability 200 | — | `ParkingControllerTest` |
| API-12 | Error envelope | 404 / 409 body has `timestamp`, `message`, `status` | — | `GlobalExceptionHandlerTest` |

### API sample payloads

**Entry**
```json
POST /parking/entry
{ "vehicleNumber": "ABC-1234", "vehicleType": "CAR" }
```

**Exit**
```json
POST /parking/exit
{ "vehicleNumber": "ABC-1234" }
```

**Success entry response (201)**
```json
{
  "ticketId": 1,
  "vehicleNumber": "ABC-1234",
  "vehicleType": "CAR",
  "floorNumber": 1,
  "spotNumber": 11,
  "spotType": "CAR",
  "entryTime": "2026-05-21T10:00:00Z"
}
```

---

## 4. Database test cases (persistence)

| ID | Scenario | Tables touched | Expected state | Automated test |
|----|----------|----------------|----------------|----------------|
| DB-01 | After entry | `vehicles`, `parking_spots`, `parking_tickets` | 1 vehicle (uppercase plate); 1 spot `occupied=true`; 1 ticket `ACTIVE`, `exit_time` null | `DatabasePersistenceTest.entryStoresVehicleSpotAndActiveTicket` |
| DB-02 | Plate normalization | `vehicles` | `" db-001 "` → stored as `DB-001` | `DatabasePersistenceTest.entryStoresVehicleSpotAndActiveTicket` |
| DB-03 | After exit | `parking_tickets`, `parking_spots` | Ticket `COMPLETED`, `amount` set, `exit_time` set; spot `occupied=false` | `DatabasePersistenceTest.exitPersistsCompletedTicketWithFeeAndFreesSpot` |
| DB-04 | BUS fee minimum | `parking_tickets` | `amount >= 8.00` (1 h bus rate) | `DatabasePersistenceTest.exitPersistsCompletedTicketWithFeeAndFreesSpot` |
| DB-05 | Single occupancy | `parking_spots` | Free count decreases by exactly 1 | `DatabasePersistenceTest.onlyOneSpotOccupiedPerEntry` |
| DB-06 | API vs DB availability | `parking_spots` | `GET /availability` total = DB `COUNT(occupied=false)` | `DatabasePersistenceTest.availabilityCountMatchesDatabaseGroundTruth` |
| DB-07 | Full lifecycle | All session tables | Entry → active → exit → spot free | `ParkingServiceIntegrationTest.fullParkingLifecycle` |

### SQL to verify manually (PostgreSQL / H2 console)

```sql
SELECT v.vehicle_number, t.status, t.amount, s.spot_type, s.occupied
FROM parking_tickets t
JOIN vehicles v ON v.id = t.vehicle_id
JOIN parking_spots s ON s.id = t.spot_id;

SELECT spot_type, COUNT(*) AS free_spots
FROM parking_spots WHERE occupied = false
GROUP BY spot_type;
```

---

## 5. Edge cases

| ID | Category | Scenario | Expected | Automated test |
|----|----------|----------|----------|----------------|
| EC-01 | Business | Duplicate entry same plate | 409 / `VehicleAlreadyParkedException` | `ParkingServiceEdgeCaseTest`, `ParkingApiIntegrationTest` |
| EC-02 | Business | Exit with no ticket | 404 / `ActiveTicketNotFoundException` | `ParkingServiceEdgeCaseTest`, `ParkingApiIntegrationTest` |
| EC-03 | Business | Active lookup when not parked | 404 | `ParkingServiceEdgeCaseTest`, `ParkingApiIntegrationTest` |
| EC-04 | Business | Lot full (no CAR spot) | 400 / `ParkingSpotUnavailableException` | `ParkingServiceEdgeCaseTest.lotFullThrowsUnavailable` |
| EC-05 | Business | Re-entry after exit | 201 new ticket | `ParkingServiceEdgeCaseTest.reEntryAllowedAfterExit` |
| EC-06 | Validation | Invalid vehicle type | 400 | `ParkingServiceEdgeCaseTest`, API test |
| EC-07 | Validation | Blank `vehicleNumber` | 400 | `ParkingControllerTest` |
| EC-08 | Strategy | Empty candidate list | `null` → unavailable | `AllocationStrategyTest` |
| EC-09 | Fee | Stay &lt; 1 hour | Minimum 1-hour charge | `FeeEngineTest.minimumOneHourCharge` |
| EC-10 | Fee | 90 min CAR stay | $7.00 (2 × $3.50) | `FeeEngineTest.calculatesCarFeeForTwoHours` |
| EC-11 | Lock | Redis lock disabled | `tryLock` always succeeds | `DistributedLockManagerTest` |

---

## 6. Strategy test cases

| ID | Strategy | Input | Expected selection | Test |
|----|----------|-------|-------------------|------|
| ST-01 | `FIRST_AVAILABLE` | Ordered list | First element | `AllocationStrategyTest.firstAvailableReturnsFirstElement` |
| ST-02 | `NEAREST_SPOT` | Floor 3 vs Floor 1 | Floor 1 | `AllocationStrategyTest.nearestSpotPrefersLowerFloor` |
| ST-03 | `SMART` | Empty list | `null` | `AllocationStrategyTest.smartStrategyReturnsNullForEmptyList` |
| ST-04 | Factory | `FIRST_AVAILABLE` config | `FirstAvailableStrategy` instance | `AllocationStrategyFactoryTest` |
| ST-05 | Factory | `NEAREST_SPOT` config | `NearestSpotStrategy` instance | `AllocationStrategyFactoryTest` |
| ST-06 | Factory | `SMART` config | `SmartAllocationStrategy` instance | `AllocationStrategyFactoryTest` |
| ST-07 | Fee CAR | 1 hour | $3.50 | `FeeEngineTest.exactHourBoundaryChargesSingleHour` |
| ST-08 | Fee BUS | 150 min | $24.00 | `FeeEngineTest.calculatesBusFeeForThreeHours` |

---

## 7. Traceability matrix (requirement → test)

| Requirement | Verified by |
|-------------|-------------|
| REST API works | `ParkingApiIntegrationTest` (8 tests) |
| Data stored in database | `DatabasePersistenceTest` (4 tests) |
| Fees calculated correctly | `FeeEngineTest` + `DatabasePersistenceTest` |
| Allocation strategies work | `AllocationStrategyTest` + `AllocationStrategyFactoryTest` |
| Edge cases handled | `ParkingServiceEdgeCaseTest` + API tests |
| HTTP errors consistent | `GlobalExceptionHandlerTest` |

---

## 8. Last automated run (no Docker)

| Metric | Value |
|--------|-------|
| Command | `gradlew.bat clean test` |
| Environment | Java 21, H2, Redis mocked |
| **Status** | See `docs/TEST-RUN-RESULTS.md` (updated after each CI/local run) |

---

## 9. Sign-off checklist (no Docker)

- [ ] `./gradlew clean test` → BUILD SUCCESSFUL
- [ ] All API-* cases pass (MockMvc + full context)
- [ ] All DB-* cases pass (repositories assert row state)
- [ ] All EC-* edge cases pass
- [ ] All ST-* strategy cases pass
- [ ] No `ACTIVE` ticket with `occupied=false` spot (invariant enforced by tests)

Optional (Docker): `docker compose up` for Postgres + Redis smoke — not required for unit/integration sign-off.
