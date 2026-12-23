package com.theworld.config;

public record SimulationConfig(int minutesPerTick, int ticksPerSecond) {

    public SimulationConfig {
        validateSimulationConfig(minutesPerTick, ticksPerSecond);
    }

    private void validateSimulationConfig(int minutesPerTick, int ticksPerSecond) {
        if (minutesPerTick <= 0) {
            throw new IllegalArgumentException("Tick duration is negative");
        }

        if (ticksPerSecond <= 0) {
            throw new IllegalArgumentException("Ticks per second is 0");
        }
    }

}