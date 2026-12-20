package com.lhm.lhmcostestimation.estimation;

import com.lhm.lhmcostestimation.charges.ITreatmentCharge;
import com.lhm.lhmcostestimation.data.ITreatmentCourseAccess;
import com.lhm.lhmcostestimation.data.TreatmentCourse;
import com.lhm.lhmcostestimation.data.TreatmentItem;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CostEstimationSystem implements ICostEstimation {
    private final ITreatmentCourseAccess courseAccess;
    private final ITreatmentCharge standardCharges;
    private final ITreatmentCharge insuranceCharges;
    private final Map<String, TreatmentCourse> estimateOwners = new LinkedHashMap<>();
    private int nextEstimateNumber = 1;

    public CostEstimationSystem(ITreatmentCourseAccess courseAccess,
            ITreatmentCharge standardCharges, ITreatmentCharge insuranceCharges) {
        this.courseAccess = Objects.requireNonNull(courseAccess);
        this.standardCharges = Objects.requireNonNull(standardCharges);
        this.insuranceCharges = Objects.requireNonNull(insuranceCharges);
    }

    @Override
    public TreatmentCourse getTreatmentCourse(String courseId) {
        return courseAccess.getTreatmentCourse(courseId);
    }

    @Override
    public boolean validateCharges(String courseId) {
        TreatmentCourse course = getTreatmentCourse(courseId);
        return chargeErrors(course, course.listTreatmentItems()).isEmpty();
    }

    private List<String> chargeErrors(TreatmentCourse course, List<TreatmentItem> items) {
        List<String> errors = new ArrayList<>();
        for (TreatmentItem item : items) errors.addAll(item.chargeErrors(course.isInsuranceAdjusted()));
        return errors;
    }

    private void requireValidCharges(TreatmentCourse course, List<TreatmentItem> items) {
        List<String> errors = chargeErrors(course, items);
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Estimate unapproved: " + String.join("; ", errors));
        }
    }

    @Override
    public CostEstimate estimateTreatmentCosts(String courseId) {
        TreatmentCourse course = getTreatmentCourse(courseId);
        if (course.getLatestEstimate() != null) {
            throw new IllegalStateException("An estimate already exists. Review or revise the latest version.");
        }
        return createEstimate(course, course.listTreatmentItems());
    }

    private CostEstimate createEstimate(TreatmentCourse course, List<TreatmentItem> items) {
        List<TreatmentItem> checked = TreatmentCourse.checkedItems(items);
        requireValidCharges(course, checked);
        ITreatmentCharge chargeService = course.isInsuranceAdjusted()
                ? insuranceCharges : standardCharges;

        String id = String.format(java.util.Locale.ROOT, "EST-%03d", nextEstimateNumber);
        List<EstimateLine> lines = new ArrayList<>();
        int lineNumber = 1;

        for (TreatmentItem item : checked) {
            BigDecimal amount = chargeService.calculateCharge(item);
            lines.add(new EstimateLine(id + "-L" + lineNumber++, item, amount));
        }
        CostEstimate estimate = new CostEstimate(id, course.getCourseId(),
                course.isInsuranceAdjusted(), lines);
        course.saveEstimate(estimate, checked);
        estimateOwners.put(id, course);
        nextEstimateNumber++;
        return estimate;
    }

    private TreatmentCourse ownerOf(String estimateId) {
        TreatmentCourse course = estimateOwners.get(estimateId);
        if (course == null) throw new IllegalArgumentException("Estimate not found: " + estimateId);
        return course;
    }

    @Override
    public CostEstimate getEstimate(String estimateId) {
        return ownerOf(estimateId).getEstimates().stream()
                .filter(estimate -> estimate.getEstimateId().equals(estimateId))
                .findFirst().orElseThrow();
    }

    private void requireCurrentPending(TreatmentCourse course, CostEstimate estimate) {
        if (course.getLatestEstimate() != estimate || estimate.getEstimateStatus() != EstimateStatus.PENDING) {
            throw new IllegalStateException("Only the latest pending estimate can be changed.");
        }
    }

    @Override
    public CostEstimate reviseEstimate(String estimateId, List<TreatmentItem> updatedItems) {
        TreatmentCourse course = ownerOf(estimateId);
        CostEstimate current = getEstimate(estimateId);
        requireCurrentPending(course, current);

        return createEstimate(course, updatedItems);
    }

    @Override
    public void recordClientDecision(String estimateId, String decision) {
        TreatmentCourse course = ownerOf(estimateId);
        CostEstimate estimate = getEstimate(estimateId);
        requireCurrentPending(course, estimate);
        ClientDecision choice = ClientDecision.fromCode(decision);
        EstimateStatus result = choice.finalStatus();
        if (result == EstimateStatus.AGREED) {
            requireValidCharges(course, course.listTreatmentItems());
        }
        estimate.recordDecision(choice.name());
    }
}
