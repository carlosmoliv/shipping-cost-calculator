package com.example.shipping.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ShippingCostServiceTest {

    private final ShippingCostService service = new ShippingCostService();

    @ParameterizedTest(name = "The one where a {0}kg parcel has a base rate of £{1}")
    @CsvSource({
            "0.75, 2.99",
            "1,    4.99",
            "5,    8.99",
    })
    void baseRateComesFromWeightTier(BigDecimal weightKg, BigDecimal expectedBaseRate) {
        assertThat(service.baseRate(weightKg)).isEqualByComparingTo(expectedBaseRate);
    }

    @ParameterizedTest(name = "The one where a {0}kg parcel pays the surcharge, for a base rate of £{1}")
    @CsvSource({
            "25, 11.49",
            "25.33, 11.66",
    })
    void surchargeAddedPerKgOver20(BigDecimal weightKg, BigDecimal expectedBaseRate) {
        assertThat(service.baseRate(weightKg)).isEqualByComparingTo(expectedBaseRate);
    }

    @ParameterizedTest(name = "The one where a {0}kg parcel is rejected as invalid")
    @CsvSource({
            "0",
            "50.01",
    })
    void weightOutsideRangeIsRejected(BigDecimal weightKg) {
        assertThatExceptionOfType(InvalidWeightException.class).isThrownBy(() -> service.baseRate(weightKg));
    }
}
