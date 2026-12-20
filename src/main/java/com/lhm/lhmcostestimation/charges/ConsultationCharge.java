package com.lhm.lhmcostestimation.charges;

import com.lhm.lhmcostestimation.data.TreatmentItem;
import com.lhm.lhmcostestimation.pricing.ICostCalculator;
import java.math.BigDecimal;

public class ConsultationCharge extends TreatmentCharge {
    public ConsultationCharge(ICostCalculator calculator) {
        super("CONSULTATION", calculator);
    }

    @Override
    public BigDecimal calculateCharge(TreatmentItem item) {
        return calculateUsingPricingRule(item);
    }
}
