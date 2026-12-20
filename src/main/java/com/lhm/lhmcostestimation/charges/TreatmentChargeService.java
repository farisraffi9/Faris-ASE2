package com.lhm.lhmcostestimation.charges;

import com.lhm.lhmcostestimation.data.TreatmentItem;
import com.lhm.lhmcostestimation.pricing.ICostCalculator;
import java.math.BigDecimal;
import java.util.Objects;


public class TreatmentChargeService implements ITreatmentCharge {
    private final ICostCalculator calculator;

    public TreatmentChargeService(ICostCalculator calculator) {
        this.calculator = Objects.requireNonNull(calculator);
    }

    @Override
    public BigDecimal calculateCharge(TreatmentItem item) {
        TreatmentCharge charge = item.getTreatmentCharge();
        return charge.calculateWithCalculator(item, calculator);
    }
}
