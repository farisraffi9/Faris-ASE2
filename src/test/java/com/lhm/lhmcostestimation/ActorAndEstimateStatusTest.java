package com.lhm.lhmcostestimation;

import com.lhm.lhmcostestimation.data.*;
import com.lhm.lhmcostestimation.estimation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ActorAndEstimateStatusTest {
    @Test
    void practitionerDelegatesPresentationThroughInjectedPort() {
        AtomicReference<CostEstimate> presented = new AtomicReference<>();
        AtomicReference<ContactPractitioner> actor = new AtomicReference<>();
        InMemoryTreatmentCourseAccess access = DemoData.createCourses((practitioner, estimate) -> {
            actor.set(practitioner);
            presented.set(estimate);
        });
        ICostEstimation system = DemoData.createSystem(access);
        CostEstimate estimate = system.estimateTreatmentCosts("TC-001");
        ContactPractitioner practitioner = access.getTreatmentCourse("TC-001").getPractitioner();
        practitioner.presentEstimate(estimate);
        assertSame(estimate, presented.get());
        assertSame(practitioner, actor.get());
    }

    @Test
    void reviseIsAnActionAndDoesNotFinaliseEstimate() {
        ICostEstimation system = DemoData.createSystem(DemoData.createCourses());
        CostEstimate estimate = system.estimateTreatmentCosts("TC-001");
        Client client = system.getTreatmentCourse("TC-001").getClient();
        assertEquals("REVISE", client.decideOnEstimate(estimate, "REVISE"));
        assertEquals(EstimateStatus.PENDING, estimate.getEstimateStatus());
        assertThrows(IllegalArgumentException.class, () -> estimate.recordDecision("REVISE"));
        assertEquals(EstimateStatus.PENDING, estimate.getEstimateStatus());
    }

    @Test
    void decisionBoundaryRejectsInvalidStringAndFinalisedEstimate() {
        ICostEstimation system = DemoData.createSystem(DemoData.createCourses());
        CostEstimate estimate = system.estimateTreatmentCosts("TC-001");
        Client client = system.getTreatmentCourse("TC-001").getClient();
        assertThrows(IllegalArgumentException.class, () -> client.decideOnEstimate(estimate, null));
        assertThrows(IllegalArgumentException.class, () -> client.decideOnEstimate(estimate, "UNKNOWN"));
        system.recordClientDecision(estimate.getEstimateId(), "DECLINED");
        assertEquals(EstimateStatus.DECLINED, estimate.getEstimateStatus());
        assertEquals("DECLINED", estimate.getStatus());
        assertThrows(IllegalStateException.class, () -> client.decideOnEstimate(estimate, "AGREED"));
    }

    @Test
    void storedTotalEqualsSumOfIndividuallyRoundedLines() {
        TreatmentItem item = DemoData.createCourses().getTreatmentCourse("TC-001")
                .listTreatmentItems().get(0);
        CostEstimate estimate = new CostEstimate("E", "TC-001", false, List.of(
                new EstimateLine("L1", item, new BigDecimal("10.005")),
                new EstimateLine("L2", item, new BigDecimal("10.005"))));
        assertEquals(new BigDecimal("20.02"), estimate.getTotalAmount());
        assertEquals(estimate.calculateTotal(), estimate.getTotalAmount());
    }
}
