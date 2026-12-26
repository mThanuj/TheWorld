package com.theworld.simulation.engine;

import com.theworld.validation.RejectionKind;
import com.theworld.validation.RejectionReason;

public enum SimulationContextRejection implements RejectionReason {
    NEGATIVE_COMPLETED_TICKS(RejectionKind.ARGUMENT, "completedTicks must not be negative"),
    NEGATIVE_ELAPSED_MINUTES(RejectionKind.ARGUMENT, "elapsedMinutes must not be negative"),
    MINUTES_PER_TICK_NOT_POSITIVE(RejectionKind.ARGUMENT, "minutesPerTick must be positive"),
    MISSING_DATE_TIME(RejectionKind.ARGUMENT, "simulationDateTime must not be null"),
    ELAPSED_MINUTES_MISMATCH(RejectionKind.ARGUMENT, "elapsedMinutes must equal completedTicks * minutesPerTick"),
    DATE_TIME_MISMATCH(RejectionKind.ARGUMENT, "simulationDateTime must be");

    private final RejectionKind kind;
    private final String message;

    SimulationContextRejection(RejectionKind kind, String message) {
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
