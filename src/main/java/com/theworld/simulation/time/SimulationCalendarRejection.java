package com.theworld.simulation.time;

import com.theworld.validation.RejectionKind;
import com.theworld.validation.RejectionReason;

public enum SimulationCalendarRejection implements RejectionReason {
    NEGATIVE_ELAPSED_MINUTES(RejectionKind.ARGUMENT, "Elapsed minutes must be non-negative");

    private final RejectionKind kind;
    private final String message;

    SimulationCalendarRejection(RejectionKind kind, String message) {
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
