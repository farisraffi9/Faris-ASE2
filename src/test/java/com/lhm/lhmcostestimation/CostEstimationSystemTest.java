package com.lhm.lhmcostestimation;

import com.lhm.lhmcostestimation.data.*;
import com.lhm.lhmcostestimation.estimation.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CostEstimationSystemTest {
    private ICostEstimation system;

    @BeforeEach
    void setUp() {
        system = DemoData.createSystem(DemoData.createCourses());
    }

    private BigDecimal money(String value) { return new BigDecimal(value); }

    @Test
    void retrievesExistingCourseWithAssignedActorsAndFourItems() {
        TreatmentCourse course = system.getTreatmentCourse("TC-001");
        assertNotNull(course.getClient());
        assertNotNull(course.getPractitioner());
        assertEquals(4, course.listTreatmentItems().size());
        assertTrue(course.getEstimates().isEmpty());
    }

    @Test
    void createsItemisedStandardEstimateAndRecordsAgreement() {
        assertTrue(system.validateCharges("TC-001"));
        CostEstimate estimate = system.estimateTreatmentCosts("TC-001");
        assertEquals("PENDING", estimate.getStatus());
        assertEquals(List.of(money("150.00"), money("900.00"), money("50.00"), money("75.00")),
                estimate.getEstimateLines().stream().map(EstimateLine::getEstimatedAmount).toList());
        assertEquals(money("1175.00"), estimate.calculateTotal());
        assertEquals(estimate.calculateTotal(), estimate.getTotalAmount());
        assertEquals(estimate, system.getEstimate(estimate.getEstimateId()));
        system.recordClientDecision(estimate.getEstimateId(), "AGREED");
        assertEquals("AGREED", estimate.getStatus());
        assertEquals(List.of(estimate), system.getTreatmentCourse("TC-001").getEstimates());
    }

    @Test
    void insuranceAdjustedCourseUsesInsurancePricing() {
        CostEstimate estimate = system.estimateTreatmentCosts("TC-002");
        assertEquals(List.of(money("160.00"), money("915.00"), money("50.00"), money("75.00")),
                estimate.getEstimateLines().stream().map(EstimateLine::getEstimatedAmount).toList());
        assertEquals(money("1200.00"), estimate.getTotalAmount());
    }

    @Test
    void missingPricePreventsEstimateAndApproval() {
        assertFalse(system.validateCharges("TC-003"));
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> system.estimateTreatmentCosts("TC-003"));
        assertTrue(error.getMessage().contains("missing unit fee"));
        assertTrue(error.getMessage().contains("Operation"));
        assertTrue(system.getTreatmentCourse("TC-003").getEstimates().isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> system.recordClientDecision("EST-001", "AGREED"));
    }

    @Test
    void correctionAllowsFreshEstimateAfterMissingChargeIsChecked() {
        TreatmentCourse course = system.getTreatmentCourse("TC-003");
        List<TreatmentItem> items = new ArrayList<>(course.listTreatmentItems());
        items.set(1, items.get(1).withPricing(1, money("800")));
        course.correctPlannedItems(items);
        assertTrue(system.validateCharges("TC-003"));
        assertEquals(money("1175.00"), system.estimateTreatmentCosts("TC-003").getTotalAmount());
    }

    @Test
    void declineIsRecordedAndEstimateStaysUnapproved() {
        CostEstimate estimate = system.estimateTreatmentCosts("TC-001");
        system.recordClientDecision(estimate.getEstimateId(), "DECLINED");
        assertEquals("DECLINED", system.getEstimate(estimate.getEstimateId()).getStatus());
        assertThrows(IllegalStateException.class,
                () -> system.recordClientDecision(estimate.getEstimateId(), "AGREED"));
    }

    @Test
    void repeatedRevisionsKeepHistoryAndRequireFreshAgreement() {
        TreatmentCourse course = system.getTreatmentCourse("TC-001");
        CostEstimate original = system.estimateTreatmentCosts(course.getCourseId());
        List<TreatmentItem> revisedItems = new ArrayList<>(course.listTreatmentItems());
        revisedItems.set(0, revisedItems.get(0).withPricing(3, money("75")));
        CostEstimate revised = system.reviseEstimate(original.getEstimateId(), revisedItems);
        assertNotEquals(original.getEstimateId(), revised.getEstimateId());
        assertEquals(money("1175.00"), original.getTotalAmount());
        assertEquals(money("1250.00"), revised.getTotalAmount());
        assertEquals("SUPERSEDED", original.getStatus());
        assertEquals("PENDING", revised.getStatus());
        revisedItems.set(0, revisedItems.get(0).withPricing(1, money("75")));
        CostEstimate latest = system.reviseEstimate(revised.getEstimateId(), revisedItems);
        assertEquals(money("1100.00"), latest.getTotalAmount());
        assertEquals("SUPERSEDED", revised.getStatus());
        assertEquals(List.of(original, revised, latest), course.getEstimates());
        assertEquals("PENDING", latest.getStatus());
        system.recordClientDecision(latest.getEstimateId(), "AGREED");
        assertEquals("AGREED", latest.getStatus());
        assertEquals("SUPERSEDED", original.getStatus());
    }

    @Test
    void outdatedVersionCannotBeAcceptedOrRevised() {
        CostEstimate first = system.estimateTreatmentCosts("TC-001");
        List<TreatmentItem> items = system.getTreatmentCourse("TC-001").listTreatmentItems();
        CostEstimate revised = system.reviseEstimate(first.getEstimateId(), items);
        assertThrows(IllegalStateException.class,
                () -> system.recordClientDecision(first.getEstimateId(), "AGREED"));
        assertThrows(IllegalStateException.class,
                () -> system.reviseEstimate(first.getEstimateId(), items));
        assertEquals("PENDING", revised.getStatus());
    }

    @Test
    void missingPriceInRevisionDoesNotChangeOriginalVersionOrPlan() {
        TreatmentCourse course = system.getTreatmentCourse("TC-001");
        CostEstimate first = system.estimateTreatmentCosts(course.getCourseId());
        List<TreatmentItem> originalItems = course.listTreatmentItems();
        List<TreatmentItem> items = new ArrayList<>(originalItems);
        items.set(1, items.get(1).withPricing(1, null));
        assertThrows(IllegalArgumentException.class,
                () -> system.reviseEstimate(first.getEstimateId(), items));
        assertEquals(List.of(first), course.getEstimates());
        assertEquals(originalItems, course.listTreatmentItems());
        assertEquals("PENDING", first.getStatus());
        assertEquals(money("1175.00"), first.getTotalAmount());
    }

    @Test
    void emptyRevisionAndDuplicateItemIdsAreRejected() {
        CostEstimate first = system.estimateTreatmentCosts("TC-001");
        TreatmentItem item = system.getTreatmentCourse("TC-001").listTreatmentItems().get(0);
        assertThrows(IllegalArgumentException.class,
                () -> system.reviseEstimate(first.getEstimateId(), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> system.reviseEstimate(first.getEstimateId(), List.of(item, item)));
    }

    @Test
    void finalisedEstimateCannotBeRevisedOrReopened() {
        CostEstimate first = system.estimateTreatmentCosts("TC-001");
        system.recordClientDecision(first.getEstimateId(), "AGREED");
        assertThrows(IllegalStateException.class,
                () -> system.reviseEstimate(first.getEstimateId(),
                        system.getTreatmentCourse("TC-001").listTreatmentItems()));
        assertThrows(IllegalStateException.class,
                () -> system.recordClientDecision(first.getEstimateId(), "DECLINED"));
        assertThrows(IllegalStateException.class, () -> system.estimateTreatmentCosts("TC-001"));
    }

    @Test
    void invalidClientDecisionIsRejected() {
        CostEstimate first = system.estimateTreatmentCosts("TC-001");
        assertThrows(IllegalArgumentException.class,
                () -> system.recordClientDecision(first.getEstimateId(), "REVISE"));
        assertThrows(IllegalArgumentException.class,
                () -> system.recordClientDecision(first.getEstimateId(), null));
        assertEquals("PENDING", first.getStatus());
    }

    @Test
    void unknownIdsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> system.getTreatmentCourse("NO-COURSE"));
        assertThrows(IllegalArgumentException.class, () -> system.getEstimate("NO-ESTIMATE"));
    }

    @Test
    void separateCoursesKeepIndependentEstimateHistory() {
        CostEstimate standard = system.estimateTreatmentCosts("TC-001");
        CostEstimate insured = system.estimateTreatmentCosts("TC-002");
        assertNotEquals(standard.getEstimateId(), insured.getEstimateId());
        assertEquals("TC-001", standard.getCourseId());
        assertEquals("TC-002", insured.getCourseId());
        system.recordClientDecision(standard.getEstimateId(), "AGREED");
        assertEquals("PENDING", insured.getStatus());
    }

    @Test
    void estimateLinesAndCourseCollectionsDoNotExposeStoredAmounts() {
        TreatmentCourse course = system.getTreatmentCourse("TC-001");
        CostEstimate estimate = system.estimateTreatmentCosts(course.getCourseId());
        estimate.getEstimateLines().get(0).updateAmount(money("1.00"));
        assertEquals(money("1175.00"), estimate.calculateTotal());
        assertEquals(money("150.00"), estimate.getEstimateLines().get(0).getEstimatedAmount());
        assertThrows(UnsupportedOperationException.class, () -> course.getEstimates().clear());
        assertThrows(UnsupportedOperationException.class, () -> course.listTreatmentItems().clear());
        assertThrows(UnsupportedOperationException.class, () -> estimate.getEstimateLines().clear());
    }

    @Test
    void courseRequiresOneOrMoreItemsAndBothActors() {
        TreatmentCourse existing = system.getTreatmentCourse("TC-001");
        assertThrows(IllegalArgumentException.class, () -> new TreatmentCourse("X",
                existing.getClient(), existing.getPractitioner(), false, List.of()));
        assertThrows(NullPointerException.class, () -> new TreatmentCourse("X",
                null, existing.getPractitioner(), false, existing.listTreatmentItems()));
        assertThrows(NullPointerException.class, () -> new TreatmentCourse("X",
                existing.getClient(), null, false, existing.listTreatmentItems()));
    }

    @Test
    void estimateRequiresAtLeastOneLineAndNonnegativeLineAmount() {
        TreatmentItem item = system.getTreatmentCourse("TC-001").listTreatmentItems().get(0);
        assertThrows(IllegalArgumentException.class,
                () -> new CostEstimate("E", "TC-001", false, List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new EstimateLine("L", item, money("-1")));
    }

    @Test
    void estimateCannotBeConstructedUsingAnIncompleteCharge() {
        TreatmentItem item = system.getTreatmentCourse("TC-003").listTreatmentItems().get(1);
        EstimateLine line = new EstimateLine("L", item, money("100.00"));
        assertThrows(IllegalArgumentException.class,
                () -> new CostEstimate("E", "TC-003", false, List.of(line)));
    }
}
