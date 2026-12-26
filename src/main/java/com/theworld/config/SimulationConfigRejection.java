package com.theworld.config;

import com.theworld.validation.RejectionKind;
import com.theworld.validation.RejectionReason;

public enum SimulationConfigRejection implements RejectionReason {
    MINUTES_PER_TICK_NOT_POSITIVE(RejectionKind.ARGUMENT, "minutesPerTick must be positive"),
    TICKS_PER_SECOND_NOT_POSITIVE(RejectionKind.ARGUMENT, "ticksPerSecond must be positive");

    private final RejectionKind kind;
    private final String message;

    SimulationConfigRejection(RejectionKind kind, String message) {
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
