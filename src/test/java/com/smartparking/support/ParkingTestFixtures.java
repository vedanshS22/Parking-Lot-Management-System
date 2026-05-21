package com.smartparking.support;

import com.smartparking.domain.entity.ParkingFloor;
import com.smartparking.domain.entity.ParkingLot;
import com.smartparking.domain.entity.ParkingSpot;
import com.smartparking.domain.enums.SpotType;
import com.smartparking.repository.ParkingFloorRepository;
import com.smartparking.repository.ParkingLotRepository;
import com.smartparking.repository.ParkingSpotRepository;
import org.springframework.stereotype.Component;

@Component
public class ParkingTestFixtures {

    private final ParkingLotRepository parkingLotRepository;
    private final ParkingFloorRepository parkingFloorRepository;
    private final ParkingSpotRepository parkingSpotRepository;

    public ParkingTestFixtures(
            ParkingLotRepository parkingLotRepository,
            ParkingFloorRepository parkingFloorRepository,
            ParkingSpotRepository parkingSpotRepository) {
        this.parkingLotRepository = parkingLotRepository;
        this.parkingFloorRepository = parkingFloorRepository;
        this.parkingSpotRepository = parkingSpotRepository;
    }

    public void seedStandardLot() {
        if (parkingLotRepository.count() > 0) {
            return;
        }

        ParkingLot lot = new ParkingLot();
        lot.setName("Test Lot");
        lot.setAddress("Test Address");
        lot = parkingLotRepository.save(lot);

        ParkingFloor floor = saveFloor(lot, 1);

        for (int i = 1; i <= 2; i++) {
            parkingSpotRepository.save(spot(floor, i, SpotType.CAR));
        }
        parkingSpotRepository.save(spot(floor, 3, SpotType.MOTORCYCLE));
        parkingSpotRepository.save(spot(floor, 4, SpotType.BUS));
    }

    public void seedSingleCarSpot() {
        parkingSpotRepository.deleteAll();
        parkingFloorRepository.deleteAll();
        parkingLotRepository.deleteAll();

        ParkingLot lot = new ParkingLot();
        lot.setName("Single Spot Lot");
        lot.setAddress("Edge Case");
        lot = parkingLotRepository.save(lot);

        ParkingFloor floor = saveFloor(lot, 1);
        parkingSpotRepository.save(spot(floor, 1, SpotType.CAR));
    }

    private ParkingFloor saveFloor(ParkingLot lot, int floorNumber) {
        ParkingFloor floor = new ParkingFloor();
        floor.setParkingLot(lot);
        floor.setFloorNumber(floorNumber);
        return parkingFloorRepository.save(floor);
    }

    private static ParkingSpot spot(ParkingFloor floor, int number, SpotType type) {
        ParkingSpot spot = new ParkingSpot();
        spot.setFloor(floor);
        spot.setSpotNumber(number);
        spot.setSpotType(type);
        spot.setOccupied(false);
        return spot;
    }
}
