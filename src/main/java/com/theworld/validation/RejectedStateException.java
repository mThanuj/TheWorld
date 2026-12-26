package com.theworld.validation;

import java.io.Serial;
import java.util.Objects;

public final class RejectedStateException extends IllegalStateException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final RejectionReason reason;

    RejectedStateException(RejectionReason reason, String detail) {
        super(Objects.requireNonNull(reason, "reason").message() + Objects.requireNonNull(detail, "detail"));
        this.reason = reason;
    }

    public RejectionReason reason() {
        return this.reason;
    }

}
