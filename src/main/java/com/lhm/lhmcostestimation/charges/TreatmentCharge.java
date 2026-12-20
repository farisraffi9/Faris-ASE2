package com.lhm.lhmcostestimation.charges;

import com.lhm.lhmcostestimation.data.TreatmentItem;
import com.lhm.lhmcostestimation.pricing.ICostCalculator;
import java.math.BigDecimal;
import java.util.Objects;


public abstract class TreatmentCharge implements ITreatmentCharge {
    private final String chargeCode;
    private ICostCalculator calculator;

    protected TreatmentCharge(String chargeCode, ICostCalculator calculator) {
        this.chargeCode = Objects.requireNonNull(chargeCode);
        setCostCalculator(calculator);
    }

    public String getChargeCode() { return chargeCode; }

    public final synchronized void setCostCalculator(ICostCalculator calculator) {
        this.calculator = Objects.requireNonNull(calculator, "Calculator is required");
    }

    protected final synchronized BigDecimal calculateUsingPricingRule(TreatmentItem item) {
        return calculator.calculateCost(item);
    }





    final synchronized BigDecimal calculateWithCalculator(
            TreatmentItem item, ICostCalculator selectedCalculator) {
        ICostCalculator original = calculator;
        setCostCalculator(selectedCalculator);
        try {
            return calculateCharge(item);
        } finally {
            calculator = original;
        }
    }

    @Override
    public abstract BigDecimal calculateCharge(TreatmentItem item);
}
