package com.smartparking.repository;

import com.smartparking.domain.entity.ParkingSpot;
import com.smartparking.domain.enums.SpotType;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            """
            SELECT s FROM ParkingSpot s
            JOIN FETCH s.floor f
            WHERE s.occupied = false AND s.spotType = :spotType
            ORDER BY f.floorNumber ASC, s.spotNumber ASC
            """)
    List<ParkingSpot> findAvailableForUpdate(@Param("spotType") SpotType spotType);

    @Query(
            """
            SELECT COUNT(s) FROM ParkingSpot s
            WHERE s.occupied = false AND s.spotType = :spotType
            """)
    long countAvailableByType(@Param("spotType") SpotType spotType);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ParkingSpot s WHERE s.id = :id")
    Optional<ParkingSpot> findByIdForUpdate(@Param("id") Long id);
}
