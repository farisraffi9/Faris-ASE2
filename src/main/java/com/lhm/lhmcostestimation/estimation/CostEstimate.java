package com.lhm.lhmcostestimation.estimation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CostEstimate {
    private final String estimateId;
    private final String courseId;
    private final LocalDate createdOn;
    private final boolean insuranceAdjusted;
    private final List<EstimateLine> estimateLines;
    private final BigDecimal totalAmount;
    private EstimateStatus status = EstimateStatus.PENDING;

    public CostEstimate(String estimateId, String courseId,
            boolean insuranceAdjusted, List<EstimateLine> estimateLines) {
        this.estimateId = Objects.requireNonNull(estimateId);
        this.courseId = Objects.requireNonNull(courseId);
        this.insuranceAdjusted = insuranceAdjusted;
        this.createdOn = LocalDate.now();
        if (estimateLines == null || estimateLines.isEmpty()) {
            throw new IllegalArgumentException("An estimate must have at least one line.");
        }
        this.estimateLines = new ArrayList<>();
        for (EstimateLine line : estimateLines) {
            Objects.requireNonNull(line, "Estimate line is required");
            line.getTreatmentItem().requireValidCharges(insuranceAdjusted);
            this.estimateLines.add(line.copy());
        }
        this.totalAmount = calculateTotal();
    }

    public String getEstimateId() { return estimateId; }
    public String getCourseId() { return courseId; }
    public LocalDate getCreatedOn() { return createdOn; }
    public boolean isInsuranceAdjusted() { return insuranceAdjusted; }

    public String getStatus() { return status.name(); }
    public EstimateStatus getEstimateStatus() { return status; }
    public BigDecimal getTotalAmount() { return totalAmount; }


    public List<EstimateLine> getEstimateLines() {
        List<EstimateLine> result = new ArrayList<>();
        for (EstimateLine line : estimateLines) result.add(line.copy());
        return List.copyOf(result);
    }

    public BigDecimal calculateTotal() {
        BigDecimal total = new BigDecimal("0.00");
        for (EstimateLine line : estimateLines) {
            total = total.add(line.getEstimatedAmount());
        }
        return total;
    }

    public void recordDecision(String decision) {
        if (status != EstimateStatus.PENDING) {
            throw new IllegalStateException("Only a pending estimate can be finalised.");
        }
        status = ClientDecision.fromCode(decision).finalStatus();
    }


    public void markSuperseded() {
        if (status != EstimateStatus.PENDING) {
            throw new IllegalStateException("Only a pending estimate can be revised.");
        }
        status = EstimateStatus.SUPERSEDED;
    }
}
