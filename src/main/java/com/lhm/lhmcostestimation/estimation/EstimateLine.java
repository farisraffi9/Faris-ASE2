package com.lhm.lhmcostestimation.estimation;

import com.lhm.lhmcostestimation.data.TreatmentItem;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class EstimateLine {
    private final String lineId;
    private final String description;
    private final TreatmentItem treatmentItem;
    private BigDecimal estimatedAmount;

    public EstimateLine(String lineId, TreatmentItem treatmentItem, BigDecimal amount) {
        this.lineId = Objects.requireNonNull(lineId);
        this.treatmentItem = Objects.requireNonNull(treatmentItem);
        this.description = treatmentItem.getDescription();
        updateAmount(amount);
    }

    public String getLineId() { return lineId; }
    public String getDescription() { return description; }
    public TreatmentItem getTreatmentItem() { return treatmentItem; }
    public BigDecimal getEstimatedAmount() { return estimatedAmount; }

    public void updateAmount(BigDecimal value) {
        if (value == null || value.signum() < 0) {
            throw new IllegalArgumentException("Estimated amount must be non-negative.");
        }
        estimatedAmount = value.setScale(2, RoundingMode.HALF_UP);
    }

    EstimateLine copy() {
        return new EstimateLine(lineId, treatmentItem, estimatedAmount);
    }
}
