package com.theworld.validation;

import java.io.Serializable;

public interface RejectionReason extends Serializable {

    String message();

    RejectionKind kind();

    default RuntimeException exception() {
        return this.exception("");
    }

    default RuntimeException exception(String detail) {
        return switch (this.kind()) {
            case ARGUMENT -> new RejectedArgumentException(this, detail);
            case STATE -> new RejectedStateException(this, detail);
        };
    }

}
