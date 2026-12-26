package com.theworld.simulation.time;

import com.theworld.validation.RejectionKind;
import com.theworld.validation.RejectionReason;

public enum SimulationClockRejection implements RejectionReason {
    MISSING_CONFIG(RejectionKind.ARGUMENT, "Simulation config must not be null"),
    NEGATIVE_COMPLETED_TICKS(RejectionKind.ARGUMENT, "completedTicks must not be negative");

    private final RejectionKind kind;
    private final String message;

    SimulationClockRejection(RejectionKind kind, String message) {
        this.kind = kind;
        this.message = message;
    }

    @Override
    public String message() {
        return this.message;
    }

    @Override
    public RejectionKind kind() {
        return this.kind;
    }

}
