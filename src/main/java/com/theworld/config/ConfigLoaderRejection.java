package com.theworld.config;

import com.theworld.validation.RejectionKind;
import com.theworld.validation.RejectionReason;

public enum ConfigLoaderRejection implements RejectionReason {
    RESOURCE_NOT_FOUND(RejectionKind.ARGUMENT, "Configuration resource not found"),
    NO_CONFIGURATION_OBJECT(RejectionKind.ARGUMENT, "Configuration resource contains no configuration object");

    private final RejectionKind kind;
    private final String message;

    ConfigLoaderRejection(RejectionKind kind, String message) {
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
