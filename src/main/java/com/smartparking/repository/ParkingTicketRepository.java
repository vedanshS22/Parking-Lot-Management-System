package com.smartparking.repository;

import com.smartparking.domain.entity.ParkingTicket;
import com.smartparking.domain.enums.TicketStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ParkingTicketRepository extends JpaRepository<ParkingTicket, Long> {

    @Query(
            """
            SELECT t FROM ParkingTicket t
            JOIN FETCH t.vehicle v
            JOIN FETCH t.spot s
            JOIN FETCH s.floor
            WHERE v.vehicleNumber = :vehicleNumber AND t.status = :status
            """)
    Optional<ParkingTicket> findByVehicleNumberAndStatus(
            @Param("vehicleNumber") String vehicleNumber, @Param("status") TicketStatus status);

    Optional<ParkingTicket> findByIdAndStatus(Long id, TicketStatus status);
}
