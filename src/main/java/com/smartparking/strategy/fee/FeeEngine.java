package com.smartparking.strategy.fee;

import com.smartparking.domain.enums.VehicleType;
import com.smartparking.exception.UnsupportedVehicleTypeException;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FeeEngine {

    private final List<FeeStrategy> strategies;

    public FeeEngine(List<FeeStrategy> strategies) {
        this.strategies = strategies;
    }

    public BigDecimal calculateFee(VehicleType vehicleType, Duration duration) {
        return strategies.stream()
                .filter(s -> s.supports(vehicleType))
                .findFirst()
                .map(s -> s.calculate(duration))
                .orElseThrow(() -> new UnsupportedVehicleTypeException(vehicleType));
    }
}
