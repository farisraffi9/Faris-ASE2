package com.lhm.lhmcostestimation.pricing;

import com.lhm.lhmcostestimation.data.TreatmentItem;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class InsuranceAdjustedCalculator implements ICostCalculator {
    @Override
    public BigDecimal calculateCost(TreatmentItem item) {
        item.requireValidCharges(true);
        return item.calculateBaseAmount().add(item.getExternalProviderFee())
                .add(item.getInsuranceSurcharge()).setScale(2, RoundingMode.HALF_UP);
    }
}
