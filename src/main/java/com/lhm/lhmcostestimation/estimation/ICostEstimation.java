package com.lhm.lhmcostestimation.estimation;

import com.lhm.lhmcostestimation.data.TreatmentCourse;
import com.lhm.lhmcostestimation.data.TreatmentItem;
import java.util.List;


public interface ICostEstimation {
    TreatmentCourse getTreatmentCourse(String courseId);
    boolean validateCharges(String courseId);
    CostEstimate estimateTreatmentCosts(String courseId);
    CostEstimate getEstimate(String estimateId);
    CostEstimate reviseEstimate(String estimateId, List<TreatmentItem> updatedItems);
    void recordClientDecision(String estimateId, String decision);
}
