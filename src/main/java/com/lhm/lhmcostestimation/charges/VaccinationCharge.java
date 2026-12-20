package com.lhm.lhmcostestimation.charges;

import com.lhm.lhmcostestimation.data.TreatmentItem;
import com.lhm.lhmcostestimation.pricing.ICostCalculator;
import java.math.BigDecimal;

public class VaccinationCharge extends TreatmentCharge {
    public VaccinationCharge(ICostCalculator calculator) {
        super("VACCINATION", calculator);
    }

    @Override
    public BigDecimal calculateCharge(TreatmentItem item) {
        return calculateUsingPricingRule(item);
    }
}
