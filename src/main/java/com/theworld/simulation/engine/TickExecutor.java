package com.theworld.simulation.engine;

import com.theworld.simulation.time.SimulationCalendar;
import com.theworld.simulation.time.SimulationClock;
import com.theworld.simulation.time.SimulationDateTime;

public class TickExecutor {

    private final SimulationClock simulationClock;
    private final EngineLifecycle engineLifecycle;
    private final SystemSchedule systemSchedule;

    public TickExecutor(
            SimulationClock simulationClock,
            EngineLifecycle engineLifecycle,
            SystemSchedule systemSchedule
    ) {
        validateSimulationClock(simulationClock);
        this.simulationClock = simulationClock;

        validateEngineLifecycle(engineLifecycle);
        this.engineLifecycle = engineLifecycle;

        validateSystemSchedule(systemSchedule);
        this.systemSchedule = systemSchedule;
    }

    public void executeTick() {
        this.validateEngineStatus(this.engineLifecycle.status());


        try {
            SimulationContext simulationContext = this.createSimulationContext();

            for (SimulationSystem system : this.systemSchedule.systems()) {
                system.execute(simulationContext);
            }

            this.simulationClock.advance();
        } catch (RuntimeException | Error failure) {
            this.engineLifecycle.fail();
            throw failure;
        }
    }

    private SimulationContext createSimulationContext() {
        long currentCompletedTicks = this.simulationClock.completedTicks();
        long elapsedMinutes = this.simulationClock.elapsedMinutes();
        int minutesPerTick = this.simulationClock.minutesPerTick();

        SimulationDateTime simulationDateTime = SimulationCalendar.fromElapsedMinutes(elapsedMinutes);
        return new SimulationContext(currentCompletedTicks, elapsedMinutes, minutesPerTick, simulationDateTime);
    }

    private void validateEngineStatus(EngineStatus engineStatus) {
        if (engineStatus != EngineStatus.RUNNING) {
            throw TickExecutorRejection.NOT_RUNNING.exception(" " + engineStatus);
        }

        if (!this.systemSchedule.isFrozen()) {
            throw TickExecutorRejection.SCHEDULE_NOT_FROZEN.exception();
        }
    }

    private static void validateSimulationClock(SimulationClock simulationClock) {
        if (simulationClock == null) {
            throw TickExecutorRejection.MISSING_CLOCK.exception();
        }
    }

    private static void validateEngineLifecycle(EngineLifecycle engineLifecycle) {
        if (engineLifecycle == null) {
            throw TickExecutorRejection.MISSING_LIFECYCLE.exception();
        }
    }

    private static void validateSystemSchedule(SystemSchedule systemSchedule) {
        if (systemSchedule == null) {
            throw TickExecutorRejection.MISSING_SCHEDULE.exception();
        }
    }

}
