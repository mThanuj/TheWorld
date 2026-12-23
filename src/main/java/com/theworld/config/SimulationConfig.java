package com.theworld.config;

public record SimulationConfig(int minutesPerTick, int ticksPerSecond) {

    public SimulationConfig {
        validateSimulationConfig(minutesPerTick, ticksPerSecond);
    }

    private static void validateSimulationConfig(int minutesPerTick, int ticksPerSecond) {
        if (minutesPerTick <= 0) {
            throw new IllegalArgumentException("minutesPerTick must be positive");
        }

        if (ticksPerSecond <= 0) {
            throw new IllegalArgumentException("ticksPerSecond must be positive");
        }
    }

}