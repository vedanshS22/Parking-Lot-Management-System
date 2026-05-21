package com.smartparking.service.vehicle;

import com.smartparking.domain.entity.Vehicle;
import com.smartparking.domain.enums.VehicleType;
import com.smartparking.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public Vehicle registerOrUpdate(String normalizedVehicleNumber, VehicleType vehicleType) {
        Vehicle vehicle = vehicleRepository
                .findByVehicleNumber(normalizedVehicleNumber)
                .orElseGet(() -> vehicleRepository.save(new Vehicle(normalizedVehicleNumber, vehicleType)));

        if (vehicle.getVehicleType() != vehicleType) {
            vehicle.setVehicleType(vehicleType);
            vehicle = vehicleRepository.save(vehicle);
        }
        return vehicle;
    }
}
