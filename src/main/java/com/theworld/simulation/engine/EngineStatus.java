package com.theworld.simulation.engine;

import java.util.EnumSet;

public enum EngineStatus {
    READY,
    RUNNING,
    PAUSED,
    STOPPED,
    FAILED;

    private static final EnumSet<EngineStatus> TERMINAL_STATES = EnumSet.of(STOPPED, FAILED);

    public boolean isTerminal() {
        return TERMINAL_STATES.contains(this);
    }

}
