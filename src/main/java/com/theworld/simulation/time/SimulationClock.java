package com.theworld.simulation.time;

import com.theworld.config.SimulationConfig;

import java.util.Objects;

public class SimulationClock {

    private long completedTicks;
    private final int minutesPerTick;

    public SimulationClock(SimulationConfig simulationConfig) {
        this(simulationConfig, 0L);
    }

    SimulationClock(SimulationConfig simulationConfig, long completedTicks) {
        this.minutesPerTick = Objects.requireNonNull(simulationConfig, "simulationConfig").minutesPerTick();

        if (completedTicks < 0) {
            throw new IllegalArgumentException("completedTicks must not be negative but was " + completedTicks);
        }

        Math.multiplyExact(completedTicks, this.minutesPerTick);
        this.completedTicks = completedTicks;
    }

    public void advance() {
        long nextTick = Math.incrementExact(this.completedTicks);
        Math.multiplyExact(nextTick, this.minutesPerTick);

        this.completedTicks = nextTick;
    }

    public long elapsedMinutes() {
        return Math.multiplyExact(this.completedTicks, this.minutesPerTick);
    }

    public long completedTicks() {
        return this.completedTicks;
    }

    public int minutesPerTick() {
        return this.minutesPerTick;
    }

}
