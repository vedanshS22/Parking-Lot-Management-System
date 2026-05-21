package com.smartparking.validator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.smartparking.domain.enums.TicketStatus;
import com.smartparking.domain.enums.VehicleType;
import com.smartparking.exception.UnsupportedVehicleTypeException;
import com.smartparking.repository.ParkingTicketRepository;
import java.util.Optional;
import org.mockito.ArgumentMatchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VehicleValidatorTest {

    @Mock
    private ParkingTicketRepository parkingTicketRepository;

    @InjectMocks
    private VehicleValidator vehicleValidator;

    @Test
    void parsesCaseInsensitiveVehicleType() {
        assertThat(vehicleValidator.parseVehicleType("motorcycle")).isEqualTo(VehicleType.MOTORCYCLE);
    }

    @Test
    void rejectsInvalidVehicleType() {
        assertThatThrownBy(() -> vehicleValidator.parseVehicleType("TRUCK"))
                .isInstanceOf(UnsupportedVehicleTypeException.class);
    }

    @Test
    void ensureNotAlreadyParkedPassesWhenNoTicket() {
        when(parkingTicketRepository.findByVehicleNumberAndStatus(
                        ArgumentMatchers.anyString(), ArgumentMatchers.eq(TicketStatus.ACTIVE)))
                .thenReturn(Optional.empty());
        vehicleValidator.ensureNotAlreadyParked("ABC-1");
    }
}
