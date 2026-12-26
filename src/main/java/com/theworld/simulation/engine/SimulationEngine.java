package com.theworld.simulation.engine;

import com.theworld.config.SimulationConfig;
import com.theworld.simulation.pacing.MonotonicTimeSource;
import com.theworld.simulation.pacing.TickPacer;
import com.theworld.simulation.time.SimulationClock;

import java.util.concurrent.locks.ReentrantLock;

public class SimulationEngine {

    private final SimulationConfig simulationConfig;
    private final MonotonicTimeSource monotonicTimeSource;
    private final EngineLifecycle engineLifecycle;
    private final SimulationClock simulationClock;
    private final SystemSchedule systemSchedule;
    private final TickExecutor tickExecutor;
    private final TickPacer tickPacer;
    private final ReentrantLock reentrantLock;

    public SimulationEngine(
            SimulationConfig simulationConfig,
            MonotonicTimeSource monotonicTimeSource
    ) {
        this.simulationConfig = simulationConfig;
        this.monotonicTimeSource = monotonicTimeSource;

        this.engineLifecycle = new EngineLifecycle();
        this.simulationClock = new SimulationClock(this.simulationConfig);
        this.systemSchedule = new SystemSchedule();
        this.tickExecutor = new TickExecutor(this.simulationClock, this.engineLifecycle, this.systemSchedule);
        this.tickPacer = new TickPacer(this.simulationConfig.ticksPerSecond(), this.monotonicTimeSource);
        this.reentrantLock = new ReentrantLock();
    }

    public void start() {
        this.reentrantLock.lock();

        try {
            this.engineLifecycle.start();
            this.systemSchedule.freeze();
        } finally {
            this.reentrantLock.unlock();
        }
    }

    public EngineStatus status() {
        this.reentrantLock.lock();

        try {
            return this.engineLifecycle.status();
        } finally {
            this.reentrantLock.unlock();
        }
    }

    public void registerSystem(SimulationSystem system) {
        if (this.systemSchedule.isFrozen()) {
            throw SystemScheduleRejection.FROZEN.exception();
        }

        this.reentrantLock.lock();

        try {
            this.systemSchedule.register(system);
        } finally {
            this.reentrantLock.unlock();
        }
    }

}
