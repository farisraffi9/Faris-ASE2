package com.lhm.lhmcostestimation;

import com.lhm.lhmcostestimation.charges.*;
import com.lhm.lhmcostestimation.data.TreatmentItem;
import com.lhm.lhmcostestimation.pricing.*;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CostCalculatorTest {
    private final ICostCalculator standard = new StandardCostCalculator();
    private final ICostCalculator insurance = new InsuranceAdjustedCalculator();

    private TreatmentItem item(int quantity, String unit, String external, String surcharge) {
        return new TreatmentItem("T-01", "Consultation", quantity, amount(unit),
                amount(external), amount(surcharge), new ConsultationCharge(standard));
    }

    private BigDecimal amount(String value) {
        return value == null ? null : new BigDecimal(value);
    }

    @Test
    void standardIncludesProviderFeeButNotInsuranceSurcharge() {
        assertEquals(amount("250.00"), standard.calculateCost(item(2, "100", "50", "25")));
    }

    @Test
    void insuranceIncludesBothApplicableAdditionalCharges() {
        assertEquals(amount("275.00"), insurance.calculateCost(item(2, "100", "50", "25")));
    }

    @Test
    void zeroFeesAreValidAndDistinctFromMissingPrices() {
        assertEquals(amount("0.00"), standard.calculateCost(item(1, "0", "0", null)));
        assertEquals(amount("0.00"), insurance.calculateCost(item(1, "0", "0", "0")));
    }

    @Test
    void baseAmountUsesQuantityTimesUnitFee() {
        assertEquals(amount("37.50"), item(3, "12.50", "0", "0").calculateBaseAmount());
    }

    @Test
    void moneyIsRoundedHalfUpToTwoDecimalPlaces() {
        assertEquals(amount("10.01"), standard.calculateCost(item(1, "10.005", "0", "0")));
    }

    @Test
    void zeroAndNegativeQuantityAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> standard.calculateCost(item(0, "20", "0", "0")));
        assertThrows(IllegalArgumentException.class,
                () -> standard.calculateCost(item(-1, "20", "0", "0")));
    }

    @Test
    void missingUnitFeeAndProviderFeeAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> standard.calculateCost(item(1, null, "0", "0")));
        assertThrows(IllegalArgumentException.class,
                () -> standard.calculateCost(item(1, "20", null, "0")));
    }

    @Test
    void insuranceRequiresKnownSurchargeButStandardDoesNot() {
        TreatmentItem missingSurcharge = item(1, "20", "0", null);
        assertEquals(amount("20.00"), standard.calculateCost(missingSurcharge));
        assertThrows(IllegalArgumentException.class,
                () -> insurance.calculateCost(missingSurcharge));
    }

    @Test
    void negativeChargesAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> standard.calculateCost(item(1, "-1", "0", "0")));
        assertThrows(IllegalArgumentException.class,
                () -> standard.calculateCost(item(1, "20", "-1", "0")));
        assertThrows(IllegalArgumentException.class,
                () -> insurance.calculateCost(item(1, "20", "0", "-1")));
    }

    @Test
    void allFourBridgeAbstractionsCanSwitchCalculator() {
        List<TreatmentCharge> charges = List.of(new ConsultationCharge(standard),
                new OperationCharge(standard), new VaccinationCharge(standard),
                new MedicineCharge(standard));
        for (TreatmentCharge charge : charges) {
            TreatmentItem item = new TreatmentItem("T", "Treatment", 2, amount("100"),
                    amount("50"), amount("25"), charge);
            assertEquals(amount("250.00"), charge.calculateCharge(item), charge.getChargeCode());
            charge.setCostCalculator(insurance);
            assertEquals(amount("275.00"), charge.calculateCharge(item), charge.getChargeCode());
        }
    }

    @Test
    void bridgeDelegatesToAnInjectedImplementation() {
        TreatmentCharge charge = new OperationCharge(i -> amount("42.00"));
        assertEquals(amount("42.00"), charge.calculateCharge(item(1, "20", "0", "0")));
    }
}
