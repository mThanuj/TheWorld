package com.theworld.simulation.pacing;

public class SystemMonotonicTimeSource implements MonotonicTimeSource {

    @Override
    public long nanoTime() {
        return System.nanoTime();
    }

}
