package com.theworld.validation;

import java.io.Serial;
import java.util.Objects;

public final class RejectedArgumentException extends IllegalArgumentException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final RejectionReason reason;

    RejectedArgumentException(RejectionReason reason, String detail) {
        super(Objects.requireNonNull(reason, "reason").message() + Objects.requireNonNull(detail, "detail"));
        this.reason = reason;
    }

    public RejectionReason reason() {
        return this.reason;
    }

}
