package com.lhm.lhmcostestimation.data;

import com.lhm.lhmcostestimation.charges.TreatmentCharge;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class TreatmentItem {
    private final String itemId;
    private final String description;
    private final int quantity;
    private final BigDecimal unitFee;
    private final BigDecimal externalProviderFee;
    private final BigDecimal insuranceSurcharge;
    private final TreatmentCharge treatmentCharge;

    public TreatmentItem(String itemId, String description, int quantity,
            BigDecimal unitFee, BigDecimal externalProviderFee,
            BigDecimal insuranceSurcharge, TreatmentCharge treatmentCharge) {
        this.itemId = Objects.requireNonNull(itemId);
        this.description = Objects.requireNonNull(description);
        this.quantity = quantity;
        this.unitFee = unitFee;
        this.externalProviderFee = externalProviderFee;
        this.insuranceSurcharge = insuranceSurcharge;
        this.treatmentCharge = Objects.requireNonNull(treatmentCharge, "Charge type required");
    }

    public String getItemId() { return itemId; }
    public String getDescription() { return description; }
    public int getQuantity() { return quantity; }
    public BigDecimal getUnitFee() { return unitFee; }
    public BigDecimal getExternalProviderFee() { return externalProviderFee; }
    public BigDecimal getInsuranceSurcharge() { return insuranceSurcharge; }
    public TreatmentCharge getTreatmentCharge() { return treatmentCharge; }

    public BigDecimal calculateBaseAmount() {
        if (quantity <= 0 || unitFee == null || unitFee.signum() < 0) {
            throw new IllegalArgumentException(itemId + ": invalid quantity or unit fee.");
        }
        return unitFee.multiply(BigDecimal.valueOf(quantity));
    }


    public List<String> chargeErrors(boolean insuranceAdjusted) {
        List<String> errors = new ArrayList<>();
        if (quantity <= 0) errors.add(itemId + ": quantity must be positive");
        checkPrice(errors, "unit fee", unitFee, true);
        checkPrice(errors, "external provider fee", externalProviderFee, true);
        checkPrice(errors, "insurance surcharge", insuranceSurcharge, insuranceAdjusted);
        return List.copyOf(errors);
    }

    private void checkPrice(List<String> errors, String label, BigDecimal price, boolean required) {
        if (price == null && required) {
            errors.add(itemId + " (" + description + "): missing " + label);
        } else if (price != null && price.signum() < 0) {
            errors.add(itemId + " (" + description + "): negative " + label);
        }
    }

    public void requireValidCharges(boolean insuranceAdjusted) {
        List<String> errors = chargeErrors(insuranceAdjusted);
        if (!errors.isEmpty()) throw new IllegalArgumentException(String.join("; ", errors));
    }


    public TreatmentItem withPricing(int newQuantity, BigDecimal newUnitFee) {
        return new TreatmentItem(itemId, description, newQuantity, newUnitFee,
                externalProviderFee, insuranceSurcharge, treatmentCharge);
    }
}
