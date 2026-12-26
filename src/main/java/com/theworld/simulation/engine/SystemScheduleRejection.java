package com.theworld.simulation.engine;

import com.theworld.validation.RejectionKind;
import com.theworld.validation.RejectionReason;

public enum SystemScheduleRejection implements RejectionReason {
    FROZEN(RejectionKind.STATE, "System schedule is frozen"),
    MISSING_SYSTEM(RejectionKind.ARGUMENT, "System must not be null"),
    MISSING_IDENTIFIER(RejectionKind.ARGUMENT, "System identifier must not be null"),
    BLANK_IDENTIFIER(RejectionKind.ARGUMENT, "System identifier must not be blank"),
    INVALID_IDENTIFIER(RejectionKind.ARGUMENT, "Invalid system identifier"),
    DUPLICATE_IDENTIFIER(RejectionKind.ARGUMENT, "Duplicate system identifier");

    private final RejectionKind kind;
    private final String message;

    SystemScheduleRejection(RejectionKind kind, String message) {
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
