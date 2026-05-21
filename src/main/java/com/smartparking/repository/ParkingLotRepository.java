package com.smartparking.repository;

import com.smartparking.domain.entity.ParkingLot;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParkingLotRepository extends JpaRepository<ParkingLot, Long> {

    Optional<ParkingLot> findByName(String name);
}
