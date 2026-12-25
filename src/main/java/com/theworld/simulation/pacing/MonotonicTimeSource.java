package com.theworld.simulation.pacing;

@FunctionalInterface
public interface MonotonicTimeSource {

    long nanoTime();

}
