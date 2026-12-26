package com.theworld.simulation.pacing;

import com.theworld.validation.RejectionKind;
import com.theworld.validation.RejectionReason;

public enum TickPacerRejection implements RejectionReason {
    TICKS_PER_SECOND_NOT_POSITIVE(RejectionKind.ARGUMENT, "Ticks per second must be positive"),
    MISSING_TIME_SOURCE(RejectionKind.ARGUMENT, "Monotonic time source must not be null"),
    TICK_IN_PROGRESS(RejectionKind.STATE, "Tick already in progress"),
    TICK_NOT_DUE(RejectionKind.STATE, "Next tick is not due"),
    NO_TICK_IN_PROGRESS(RejectionKind.STATE, "No tick in progress");

    private final RejectionKind kind;
    private final String message;

    TickPacerRejection(RejectionKind kind, String message) {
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
