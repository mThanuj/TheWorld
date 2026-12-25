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

}
