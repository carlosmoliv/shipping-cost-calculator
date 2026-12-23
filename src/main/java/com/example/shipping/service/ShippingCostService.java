package com.example.shipping.service;

import com.example.shipping.model.WeightTier;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class ShippingCostService {

    private static final BigDecimal FIVE_KG = new BigDecimal("5");

    public BigDecimal baseRate(BigDecimal weightKg) {
        return tierFor(weightKg).baseRate();
    }

    private WeightTier tierFor(BigDecimal weightKg) {
        if (weightKg.compareTo(BigDecimal.ONE) < 0) {
            return WeightTier.UNDER_1KG;
        }
        if (weightKg.compareTo(FIVE_KG) < 0) {
            return WeightTier.FROM_1KG_TO_5KG;
        }
        return WeightTier.FROM_5KG_TO_20KG;
    }
}
