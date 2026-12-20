package com.lhm.lhmcostestimation.data;

import com.lhm.lhmcostestimation.estimation.CostEstimate;


@FunctionalInterface
public interface EstimatePresenter {
    void present(ContactPractitioner practitioner, CostEstimate estimate);
}
