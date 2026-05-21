package com.smartparking.strategy.fee;

import static org.assertj.core.api.Assertions.assertThat;

import com.smartparking.domain.enums.VehicleType;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FeeEngineTest {

    private FeeEngine feeEngine;

    @BeforeEach
    void setUp() {
        feeEngine = new FeeEngine(List.of(new BikeFeeStrategy(), new CarFeeStrategy(), new BusFeeStrategy()));
    }

    @Test
    void calculatesCarFeeForTwoHours() {
        BigDecimal fee = feeEngine.calculateFee(VehicleType.CAR, Duration.ofMinutes(90));
        assertThat(fee).isEqualByComparingTo("7.00");
    }

    @Test
    void minimumOneHourCharge() {
        BigDecimal fee = feeEngine.calculateFee(VehicleType.MOTORCYCLE, Duration.ofMinutes(5));
        assertThat(fee).isEqualByComparingTo("1.00");
    }

    @Test
    void calculatesBusFeeForThreeHours() {
        BigDecimal fee = feeEngine.calculateFee(VehicleType.BUS, Duration.ofMinutes(150));
        assertThat(fee).isEqualByComparingTo("24.00");
    }

    @Test
    void exactHourBoundaryChargesSingleHour() {
        BigDecimal fee = feeEngine.calculateFee(VehicleType.CAR, Duration.ofHours(1));
        assertThat(fee).isEqualByComparingTo("3.50");
    }
}
