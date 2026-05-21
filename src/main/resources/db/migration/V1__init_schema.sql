CREATE TABLE parking_lots (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(128) NOT NULL UNIQUE,
    address     VARCHAR(256) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE parking_floors (
    id              BIGSERIAL PRIMARY KEY,
    parking_lot_id  BIGINT NOT NULL REFERENCES parking_lots (id),
    floor_number    INT NOT NULL,
    UNIQUE (parking_lot_id, floor_number)
);

CREATE TABLE parking_spots (
    id           BIGSERIAL PRIMARY KEY,
    floor_id     BIGINT NOT NULL REFERENCES parking_floors (id),
    spot_number  INT NOT NULL,
    spot_type    VARCHAR(32) NOT NULL,
    occupied     BOOLEAN NOT NULL DEFAULT FALSE,
    version      BIGINT NOT NULL DEFAULT 0,
    UNIQUE (floor_id, spot_number)
);

CREATE INDEX idx_spots_occupied_type ON parking_spots (occupied, spot_type);

CREATE TABLE vehicles (
    id              BIGSERIAL PRIMARY KEY,
    vehicle_number  VARCHAR(32) NOT NULL UNIQUE,
    vehicle_type    VARCHAR(32) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_vehicles_number ON vehicles (vehicle_number);

CREATE TABLE parking_tickets (
    id          BIGSERIAL PRIMARY KEY,
    vehicle_id  BIGINT NOT NULL REFERENCES vehicles (id),
    spot_id     BIGINT NOT NULL REFERENCES parking_spots (id),
    entry_time  TIMESTAMPTZ NOT NULL,
    exit_time   TIMESTAMPTZ,
    amount      NUMERIC(12, 2),
    status      VARCHAR(32) NOT NULL
);

CREATE INDEX idx_tickets_status ON parking_tickets (status);
CREATE INDEX idx_tickets_vehicle_active ON parking_tickets (vehicle_id, status);
