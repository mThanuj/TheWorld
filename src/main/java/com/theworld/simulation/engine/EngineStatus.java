package com.theworld.simulation.engine;

public enum EngineStatus {
    READY,
    RUNNING,
    PAUSED,
    STOPPED,
    FAILED;

    public boolean isTerminal() {
        return this == STOPPED || this == FAILED;
    }

    public boolean canTransitionTo(EngineStatus targetStatus) {
        if (targetStatus == null) {
            throw new IllegalArgumentException("Target engine status cannot be null");
        }

        return switch (this) {
            case READY, PAUSED -> targetStatus == RUNNING || targetStatus == STOPPED || targetStatus == FAILED;
            case RUNNING -> targetStatus == PAUSED || targetStatus == STOPPED || targetStatus == FAILED;

            case STOPPED, FAILED -> false;
        };
    }

}
