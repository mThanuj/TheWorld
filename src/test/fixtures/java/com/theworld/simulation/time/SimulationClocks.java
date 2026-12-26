package com.theworld.simulation.time;

import com.theworld.config.SimulationConfig;

final class SimulationClocks {

    private SimulationClocks() {
    }

    static SimulationClock advancedBy(int minutesPerTick, int ticksPerSecond, long ticks) {
        SimulationClock clock = new SimulationClock(new SimulationConfig(minutesPerTick, ticksPerSecond));

        for (long tick = 0; tick < ticks; tick++) {
            clock.advance();
        }

        return clock;
    }

}
