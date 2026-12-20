package com.lhm.lhmcostestimation;

import com.lhm.lhmcostestimation.data.ContactPractitioner;
import com.lhm.lhmcostestimation.data.EstimatePresenter;
import com.lhm.lhmcostestimation.data.TreatmentItem;
import com.lhm.lhmcostestimation.estimation.CostEstimate;
import com.lhm.lhmcostestimation.estimation.EstimateLine;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

public class ConsoleEstimatePresenter implements EstimatePresenter {
    private final PrintStream out;

    public ConsoleEstimatePresenter(PrintStream out) {
        this.out = Objects.requireNonNull(out);
    }

    @Override
    public void present(ContactPractitioner practitioner, CostEstimate estimate) {
        out.println("\nESTIMATE " + estimate.getEstimateId()
                + " | " + estimate.getCreatedOn() + " | " + estimate.getStatus());
        out.println("Presented by: " + practitioner.getName()
                + " (" + practitioner.getPractitionerId() + ")");
        out.println("Pricing: " + (estimate.isInsuranceAdjusted()
                ? "Insurance-adjusted" : "Standard"));
        out.println("All amounts in GBP");
        out.printf("%-24s %5s %10s %10s %10s %10s%n",
                "Treatment", "Qty", "Unit fee", "External", "Insurance", "Amount");
        out.println("---------------------------------------------------------------------------");
        for (EstimateLine line : estimate.getEstimateLines()) {
            TreatmentItem item = line.getTreatmentItem();
            BigDecimal insurance = estimate.isInsuranceAdjusted()
                    ? item.getInsuranceSurcharge() : new BigDecimal("0.00");
            out.printf(Locale.UK, "%-24s %5d %10s %10s %10s %10.2f%n",
                    line.getDescription(), item.getQuantity(), item.getUnitFee().toPlainString(),
                    item.getExternalProviderFee().toPlainString(), insurance.toPlainString(),
                    line.getEstimatedAmount());
        }
        out.println("---------------------------------------------------------------------------");
        out.println("Total estimated cost: GBP " + estimate.getTotalAmount().toPlainString());
    }
}
