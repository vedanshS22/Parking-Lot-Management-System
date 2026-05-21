INSERT INTO parking_lots (name, address)
VALUES ('Downtown Smart Lot', '100 Main Street');

INSERT INTO parking_floors (parking_lot_id, floor_number)
SELECT id, 1 FROM parking_lots WHERE name = 'Downtown Smart Lot';

INSERT INTO parking_floors (parking_lot_id, floor_number)
SELECT id, 2 FROM parking_lots WHERE name = 'Downtown Smart Lot';

-- Floor 1: 10 motorcycle, 20 car, 2 bus spots
INSERT INTO parking_spots (floor_id, spot_number, spot_type, occupied)
SELECT f.id, gs.n, 'MOTORCYCLE', FALSE
FROM parking_floors f
JOIN parking_lots l ON l.id = f.parking_lot_id
CROSS JOIN generate_series(1, 10) AS gs(n)
WHERE l.name = 'Downtown Smart Lot' AND f.floor_number = 1;

INSERT INTO parking_spots (floor_id, spot_number, spot_type, occupied)
SELECT f.id, 10 + gs.n, 'CAR', FALSE
FROM parking_floors f
JOIN parking_lots l ON l.id = f.parking_lot_id
CROSS JOIN generate_series(1, 20) AS gs(n)
WHERE l.name = 'Downtown Smart Lot' AND f.floor_number = 1;

INSERT INTO parking_spots (floor_id, spot_number, spot_type, occupied)
SELECT f.id, 30 + gs.n, 'BUS', FALSE
FROM parking_floors f
JOIN parking_lots l ON l.id = f.parking_lot_id
CROSS JOIN generate_series(1, 2) AS gs(n)
WHERE l.name = 'Downtown Smart Lot' AND f.floor_number = 1;

-- Floor 2: same layout
INSERT INTO parking_spots (floor_id, spot_number, spot_type, occupied)
SELECT f.id, gs.n, 'MOTORCYCLE', FALSE
FROM parking_floors f
JOIN parking_lots l ON l.id = f.parking_lot_id
CROSS JOIN generate_series(1, 10) AS gs(n)
WHERE l.name = 'Downtown Smart Lot' AND f.floor_number = 2;

INSERT INTO parking_spots (floor_id, spot_number, spot_type, occupied)
SELECT f.id, 10 + gs.n, 'CAR', FALSE
FROM parking_floors f
JOIN parking_lots l ON l.id = f.parking_lot_id
CROSS JOIN generate_series(1, 20) AS gs(n)
WHERE l.name = 'Downtown Smart Lot' AND f.floor_number = 2;

INSERT INTO parking_spots (floor_id, spot_number, spot_type, occupied)
SELECT f.id, 30 + gs.n, 'BUS', FALSE
FROM parking_floors f
JOIN parking_lots l ON l.id = f.parking_lot_id
CROSS JOIN generate_series(1, 2) AS gs(n)
WHERE l.name = 'Downtown Smart Lot' AND f.floor_number = 2;
