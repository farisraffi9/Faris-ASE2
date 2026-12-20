package com.lhm.lhmcostestimation.data;

import com.lhm.lhmcostestimation.estimation.CostEstimate;
import com.lhm.lhmcostestimation.estimation.EstimateStatus;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class TreatmentCourse {
    private final String courseId;
    private final String status = "PLANNED";
    private final Client client;
    private final ContactPractitioner practitioner;
    private final boolean insuranceAdjusted;
    private List<TreatmentItem> treatmentItems;
    private final List<CostEstimate> estimates = new ArrayList<>();

    public TreatmentCourse(String courseId, Client client, ContactPractitioner practitioner,
            boolean insuranceAdjusted, List<TreatmentItem> items) {
        this.courseId = Objects.requireNonNull(courseId);
        this.client = Objects.requireNonNull(client, "Client is required");
        this.practitioner = Objects.requireNonNull(practitioner, "Practitioner is required");
        this.insuranceAdjusted = insuranceAdjusted;
        this.treatmentItems = checkedItems(items);
    }

    public String getCourseId() { return courseId; }
    public String getStatus() { return status; }
    public Client getClient() { return client; }
    public ContactPractitioner getPractitioner() { return practitioner; }
    public boolean isInsuranceAdjusted() { return insuranceAdjusted; }
    public List<TreatmentItem> listTreatmentItems() { return treatmentItems; }
    public List<CostEstimate> getEstimates() { return List.copyOf(estimates); }

    public CostEstimate getLatestEstimate() {
        return estimates.isEmpty() ? null : estimates.get(estimates.size() - 1);
    }

    public static List<TreatmentItem> checkedItems(List<TreatmentItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("A treatment course requires at least one item.");
        }
        Set<String> ids = new HashSet<>();
        for (TreatmentItem item : items) {
            if (item == null || !ids.add(item.getItemId())) {
                throw new IllegalArgumentException("Treatment items must be present and have unique IDs.");
            }
        }
        return List.copyOf(items);
    }


    public void correctPlannedItems(List<TreatmentItem> items) {
        if (!estimates.isEmpty()) {
            throw new IllegalStateException("Use reviseEstimate after creating an estimate.");
        }
        treatmentItems = checkedItems(items);
    }


    public void saveEstimate(CostEstimate estimate, List<TreatmentItem> items) {
        Objects.requireNonNull(estimate);
        List<TreatmentItem> newItems = checkedItems(items);
        if (!courseId.equals(estimate.getCourseId())
                || insuranceAdjusted != estimate.isInsuranceAdjusted()
                || estimate.getEstimateStatus() != EstimateStatus.PENDING
                || estimates.stream().anyMatch(e -> e.getEstimateId().equals(estimate.getEstimateId()))) {
            throw new IllegalArgumentException("Invalid estimate for this course.");
        }
        if (!newItems.equals(estimate.getEstimateLines().stream()
                .map(line -> line.getTreatmentItem()).toList())) {
            throw new IllegalArgumentException("Estimate lines must match the planned items.");
        }
        CostEstimate previous = getLatestEstimate();
        if (previous != null) previous.markSuperseded();
        treatmentItems = newItems;
        estimates.add(estimate);
    }
}
