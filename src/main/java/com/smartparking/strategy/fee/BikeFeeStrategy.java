package com.smartparking.strategy.fee;

import com.smartparking.domain.enums.VehicleType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import org.springframework.stereotype.Component;

@Component
public class BikeFeeStrategy implements FeeStrategy {

    private static final BigDecimal HOURLY_RATE = new BigDecimal("1.00");

    @Override
    public boolean supports(VehicleType vehicleType) {
        return vehicleType == VehicleType.MOTORCYCLE;
    }

    @Override
    public BigDecimal calculate(Duration duration) {
        long hours = Math.max(1, duration.toHours() + (duration.toMinutesPart() > 0 ? 1 : 0));
        return HOURLY_RATE.multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);
    }
}
