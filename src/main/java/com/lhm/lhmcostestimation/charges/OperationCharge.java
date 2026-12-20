package com.lhm.lhmcostestimation.charges;

import com.lhm.lhmcostestimation.data.TreatmentItem;
import com.lhm.lhmcostestimation.pricing.ICostCalculator;
import java.math.BigDecimal;

public class OperationCharge extends TreatmentCharge {
    public OperationCharge(ICostCalculator calculator) {
        super("OPERATION", calculator);
    }

    @Override
    public BigDecimal calculateCharge(TreatmentItem item) {
        return calculateUsingPricingRule(item);
    }
}
