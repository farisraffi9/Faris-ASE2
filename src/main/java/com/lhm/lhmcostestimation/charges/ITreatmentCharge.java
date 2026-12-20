package com.lhm.lhmcostestimation.charges;

import com.lhm.lhmcostestimation.data.TreatmentItem;
import java.math.BigDecimal;


public interface ITreatmentCharge {
    BigDecimal calculateCharge(TreatmentItem item);
}
