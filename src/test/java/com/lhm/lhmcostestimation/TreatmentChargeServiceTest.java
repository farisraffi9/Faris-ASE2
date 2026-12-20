package com.lhm.lhmcostestimation;

import com.lhm.lhmcostestimation.charges.ConsultationCharge;
import com.lhm.lhmcostestimation.charges.TreatmentCharge;
import com.lhm.lhmcostestimation.charges.TreatmentChargeService;
import com.lhm.lhmcostestimation.data.TreatmentItem;
import com.lhm.lhmcostestimation.pricing.InsuranceAdjustedCalculator;
import com.lhm.lhmcostestimation.pricing.StandardCostCalculator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TreatmentChargeServiceTest {
    private final TreatmentCharge charge = new ConsultationCharge(new StandardCostCalculator());
    private final TreatmentItem item = new TreatmentItem("T-1", "Consultation", 2,
            new BigDecimal("100"), new BigDecimal("50"), new BigDecimal("25"), charge);

    @Test
    void servicePricingDoesNotOverwriteChargeDefault() {
        TreatmentChargeService insurance = new TreatmentChargeService(new InsuranceAdjustedCalculator());
        assertEquals(new BigDecimal("275.00"), insurance.calculateCharge(item));
        assertEquals(new BigDecimal("250.00"), charge.calculateCharge(item));
    }

    @Test
    void defaultCalculatorIsRestoredEvenWhenSelectedCalculatorFails() {
        TreatmentChargeService failing = new TreatmentChargeService(i -> {
            throw new IllegalArgumentException("Provider not available");
        });
        assertThrows(IllegalArgumentException.class, () -> failing.calculateCharge(item));
        assertEquals(new BigDecimal("250.00"), charge.calculateCharge(item));
    }

    @Test
    void sharedChargeCanServeBothPricingRulesWithoutMixingAmounts() throws Exception {
        TreatmentChargeService standard = new TreatmentChargeService(new StandardCostCalculator());
        TreatmentChargeService insurance = new TreatmentChargeService(new InsuranceAdjustedCalculator());
        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Callable<BigDecimal>> calls = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            calls.add(() -> standard.calculateCharge(item));
            calls.add(() -> insurance.calculateCharge(item));
        }
        try {
            List<Future<BigDecimal>> results = pool.invokeAll(calls);
            for (int i = 0; i < results.size(); i++) {
                assertEquals(new BigDecimal(i % 2 == 0 ? "250.00" : "275.00"), results.get(i).get());
            }
            assertEquals(new BigDecimal("250.00"), charge.calculateCharge(item));
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void serviceRequiresACalculator() {
        assertThrows(NullPointerException.class, () -> new TreatmentChargeService(null));
    }
}
