package com.lhm.lhmcostestimation.estimation;


public enum ClientDecision {
    AGREED, DECLINED, REVISE;

    public static ClientDecision fromCode(String decision) {
        if (decision != null) {
            for (ClientDecision value : values()) {
                if (value.name().equals(decision)) return value;
            }
        }
        throw new IllegalArgumentException("Choose AGREED, DECLINED or REVISE.");
    }

    public EstimateStatus finalStatus() {
        return switch (this) {
            case AGREED -> EstimateStatus.AGREED;
            case DECLINED -> EstimateStatus.DECLINED;
            case REVISE -> throw new IllegalArgumentException(
                    "A revision must use reviseEstimate, not recordClientDecision.");
        };
    }
}
