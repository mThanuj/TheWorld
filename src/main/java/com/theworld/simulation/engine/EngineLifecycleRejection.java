package com.theworld.simulation.engine;

import com.theworld.validation.RejectionKind;
import com.theworld.validation.RejectionReason;

public enum EngineLifecycleRejection implements RejectionReason {
    CANNOT_START(RejectionKind.STATE, "Cannot start from"),
    CANNOT_PAUSE(RejectionKind.STATE, "Cannot pause from"),
    CANNOT_RESUME(RejectionKind.STATE, "Cannot resume from"),
    INVALID_TRANSITION(RejectionKind.STATE, "Cannot transition from"),
    MISSING_TARGET_STATUS(RejectionKind.ARGUMENT, "Target engine status cannot be null");

    private final RejectionKind kind;
    private final String message;

    EngineLifecycleRejection(RejectionKind kind, String message) {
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
