package com.theworld.simulation.pacing;

public final class SystemMonotonicTimeSource implements MonotonicTimeSource {

    @Override
    public long nanoTime() {
        return System.nanoTime();
    }

}
