package com.example.shipping.service;

import com.example.shipping.model.WeightTier;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class ShippingCostService {

    private static final BigDecimal MAX_WEIGHT_KG = new BigDecimal("50");
    private static final BigDecimal FIVE_KG = new BigDecimal("5");
    private static final BigDecimal SURCHARGE_THRESHOLD_KG = new BigDecimal("20");
    private static final BigDecimal SURCHARGE_PER_KG = new BigDecimal("0.50");

    public BigDecimal baseRate(BigDecimal weightKg) {
        if (weightKg.signum() <= 0 || weightKg.compareTo(MAX_WEIGHT_KG) > 0) {
            throw new IllegalArgumentException("Parcel weight must be greater than 0kg and at most 50kg");
        }
        return tierFor(weightKg).baseRate()
                .add(surchargeFor(weightKg))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal surchargeFor(BigDecimal weightKg) {
        BigDecimal kgOverThreshold = weightKg.subtract(SURCHARGE_THRESHOLD_KG).max(BigDecimal.ZERO);
        return SURCHARGE_PER_KG.multiply(kgOverThreshold);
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
