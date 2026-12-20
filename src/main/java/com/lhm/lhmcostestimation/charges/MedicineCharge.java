package com.lhm.lhmcostestimation.charges;

import com.lhm.lhmcostestimation.data.TreatmentItem;
import com.lhm.lhmcostestimation.pricing.ICostCalculator;
import java.math.BigDecimal;

public class MedicineCharge extends TreatmentCharge {
    public MedicineCharge(ICostCalculator calculator) {
        super("MEDICINE", calculator);
    }

    @Override
    public BigDecimal calculateCharge(TreatmentItem item) {
        return calculateUsingPricingRule(item);
    }
}
