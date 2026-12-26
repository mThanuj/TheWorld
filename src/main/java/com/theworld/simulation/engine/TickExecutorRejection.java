package com.theworld.simulation.engine;

import com.theworld.validation.RejectionKind;
import com.theworld.validation.RejectionReason;

public enum TickExecutorRejection implements RejectionReason {
    NOT_RUNNING(RejectionKind.STATE, "Cannot execute tick from"),
    SCHEDULE_NOT_FROZEN(RejectionKind.STATE, "System schedule must be frozen"),
    MISSING_CLOCK(RejectionKind.ARGUMENT, "Simulation clock must not be null"),
    MISSING_LIFECYCLE(RejectionKind.ARGUMENT, "Engine lifecycle must not be null"),
    MISSING_SCHEDULE(RejectionKind.ARGUMENT, "System schedule must not be null");

    private final RejectionKind kind;
    private final String message;

    TickExecutorRejection(RejectionKind kind, String message) {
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
