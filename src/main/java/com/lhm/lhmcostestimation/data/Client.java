package com.lhm.lhmcostestimation.data;

import com.lhm.lhmcostestimation.estimation.CostEstimate;
import com.lhm.lhmcostestimation.estimation.EstimateStatus;
import com.lhm.lhmcostestimation.estimation.ClientDecision;
import java.util.Objects;

public class Client {
    private final String clientId;
    private final String fullName;

    public Client(String clientId, String fullName) {
        this.clientId = Objects.requireNonNull(clientId);
        this.fullName = Objects.requireNonNull(fullName);
    }

    public String getClientId() { return clientId; }
    public String getFullName() { return fullName; }


    public String decideOnEstimate(CostEstimate estimate, String decision) {
        Objects.requireNonNull(estimate, "Estimate is required");
        if (estimate.getEstimateStatus() != EstimateStatus.PENDING) {
            throw new IllegalStateException("Only a pending estimate can be reviewed.");
        }
        return ClientDecision.fromCode(decision).name();
    }
}
