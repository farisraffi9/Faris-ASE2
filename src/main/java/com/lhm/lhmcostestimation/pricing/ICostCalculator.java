package com.lhm.lhmcostestimation.pricing;

import com.lhm.lhmcostestimation.data.TreatmentItem;
import java.math.BigDecimal;


public interface ICostCalculator {
    BigDecimal calculateCost(TreatmentItem item);
}
