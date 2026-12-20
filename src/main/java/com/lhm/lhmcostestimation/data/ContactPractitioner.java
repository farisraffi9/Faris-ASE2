package com.lhm.lhmcostestimation.data;

import com.lhm.lhmcostestimation.estimation.CostEstimate;
import java.util.Objects;

public class ContactPractitioner {
    private final String practitionerId;
    private final String name;
    private final EstimatePresenter presenter;

    public ContactPractitioner(String practitionerId, String name, EstimatePresenter presenter) {
        this.practitionerId = Objects.requireNonNull(practitionerId);
        this.name = Objects.requireNonNull(name);
        this.presenter = Objects.requireNonNull(presenter, "Estimate presenter is required");
    }

    public String getPractitionerId() { return practitionerId; }
    public String getName() { return name; }

    public void presentEstimate(CostEstimate estimate) {
        presenter.present(this, Objects.requireNonNull(estimate));
    }
}
