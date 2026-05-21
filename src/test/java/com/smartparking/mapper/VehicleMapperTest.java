package com.smartparking.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.smartparking.domain.enums.SpotType;
import com.smartparking.domain.enums.VehicleType;
import org.junit.jupiter.api.Test;

class VehicleMapperTest {

    private final VehicleMapper vehicleMapper = new VehicleMapper();

    @Test
    void normalizesPlate() {
        assertThat(vehicleMapper.normalizePlate(" ab-99 ")).isEqualTo("AB-99");
    }

    @Test
    void mapsVehicleTypeToSpotType() {
        assertThat(vehicleMapper.toSpotType(VehicleType.CAR)).isEqualTo(SpotType.CAR);
        assertThat(vehicleMapper.toSpotType(VehicleType.BUS)).isEqualTo(SpotType.BUS);
    }
}
