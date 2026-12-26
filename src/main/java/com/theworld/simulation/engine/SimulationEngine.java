package com.theworld.simulation.engine;

import com.theworld.config.SimulationConfig;
import com.theworld.simulation.pacing.MonotonicTimeSource;
import com.theworld.simulation.pacing.TickPacer;
import com.theworld.simulation.time.SimulationClock;

public class SimulationEngine {

    private final SimulationConfig simulationConfig;
    private final MonotonicTimeSource monotonicTimeSource;
    private final EngineLifecycle engineLifecycle;
    private final SimulationClock simulationClock;
    private final SystemSchedule systemSchedule;
    private final TickExecutor tickExecutor;
    private final TickPacer tickPacer;

    public SimulationEngine(
            SimulationConfig simulationConfig,
            MonotonicTimeSource monotonicTimeSource
    ) {
        validateSimulationConfig(simulationConfig);
        this.simulationConfig = simulationConfig;

        validateMonotonicTimeSource(monotonicTimeSource);
        this.monotonicTimeSource = monotonicTimeSource;

        this.engineLifecycle = new EngineLifecycle();
        this.simulationClock = new SimulationClock(this.simulationConfig);
        this.systemSchedule = new SystemSchedule();
        this.tickExecutor = new TickExecutor(this.simulationClock, this.engineLifecycle, this.systemSchedule);
        this.tickPacer = new TickPacer(this.simulationConfig.ticksPerSecond(), this.monotonicTimeSource);
    }

    public EngineStatus status() {
        return this.engineLifecycle.status();
    }

    public void registerSystem(SimulationSystem system) {
        this.systemSchedule.register(system);
    }

    private static void validateSimulationConfig(SimulationConfig simulationConfig) {
        if (simulationConfig == null) {
            throw new IllegalArgumentException("Simulation config must not be null");
        }
    }

    private static void validateMonotonicTimeSource(MonotonicTimeSource monotonicTimeSource) {
        if (monotonicTimeSource == null) {
            throw new IllegalArgumentException("Monotonic time source must not be null");
        }
    }

}
