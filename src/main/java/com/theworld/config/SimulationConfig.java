package com.theworld.config;

public record SimulationConfig(int minutesPerTick, int ticksPerSecond) {

    public SimulationConfig {
        validateSimulationConfig(minutesPerTick, ticksPerSecond);
    }

    private static void validateSimulationConfig(int minutesPerTick, int ticksPerSecond) {
        if (minutesPerTick <= 0) {
            throw SimulationConfigRejection.MINUTES_PER_TICK_NOT_POSITIVE.exception();
        }

        if (ticksPerSecond <= 0) {
            throw SimulationConfigRejection.TICKS_PER_SECOND_NOT_POSITIVE.exception();
        }
    }

}