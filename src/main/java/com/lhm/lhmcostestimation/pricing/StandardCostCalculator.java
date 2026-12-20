package com.lhm.lhmcostestimation.pricing;

import com.lhm.lhmcostestimation.data.TreatmentItem;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class StandardCostCalculator implements ICostCalculator {
    @Override
    public BigDecimal calculateCost(TreatmentItem item) {
        item.requireValidCharges(false);
        return item.calculateBaseAmount().add(item.getExternalProviderFee())
                .setScale(2, RoundingMode.HALF_UP);
    }
}
