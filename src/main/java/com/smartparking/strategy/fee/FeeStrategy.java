package com.smartparking.strategy.fee;

import com.smartparking.domain.enums.VehicleType;
import java.math.BigDecimal;
import java.time.Duration;

public interface FeeStrategy {

    boolean supports(VehicleType vehicleType);

    BigDecimal calculate(Duration duration);
}
