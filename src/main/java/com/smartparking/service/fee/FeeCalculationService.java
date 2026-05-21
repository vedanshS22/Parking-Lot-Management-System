package com.smartparking.service.fee;

import com.smartparking.domain.enums.VehicleType;
import com.smartparking.strategy.fee.FeeEngine;
import java.math.BigDecimal;
import java.time.Duration;
import org.springframework.stereotype.Service;

@Service
public class FeeCalculationService {

    private final FeeEngine feeEngine;

    public FeeCalculationService(FeeEngine feeEngine) {
        this.feeEngine = feeEngine;
    }

    public BigDecimal calculateFee(VehicleType vehicleType, Duration duration) {
        return feeEngine.calculateFee(vehicleType, duration);
    }
}
