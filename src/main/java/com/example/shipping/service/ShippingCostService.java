package com.example.shipping.service;

import java.math.BigDecimal;

public class ShippingCostService {

    public BigDecimal baseRate(BigDecimal weightKg) {
        if (weightKg.compareTo(BigDecimal.ONE) < 0) {
            return new BigDecimal("2.99");
        }
        return new BigDecimal("4.99");
    }
}
