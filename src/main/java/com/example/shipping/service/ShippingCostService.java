package com.example.shipping.service;

import java.math.BigDecimal;

public class ShippingCostService {

    public BigDecimal baseRate(BigDecimal weightKg) {
        return new BigDecimal("2.99");
    }
}
