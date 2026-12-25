package com.theworld.simulation.engine;

import com.theworld.config.SimulationConfig;
import com.theworld.simulation.time.SimulationClock;

import static org.assertj.core.api.Assertions.assertThat;

record TickExecutorFixture(SimulationClock clock, EngineLifecycle lifecycle, SystemSchedule schedule,
                           TickExecutor executor) {

    static TickExecutorFixture running(int minutesPerTick, long completedTicks, SimulationSystem... systems) {
        return running(clockAt(minutesPerTick, completedTicks), systems);
    }

    static TickExecutorFixture running(SimulationClock clock, SimulationSystem... systems) {
        EngineLifecycle lifecycle = EngineLifecycles.inStatus(EngineStatus.RUNNING);
        SystemSchedule schedule = frozenScheduleOf(systems);

        return new TickExecutorFixture(clock, lifecycle, schedule, new TickExecutor(clock, lifecycle, schedule));
    }

    static SimulationClock clockAt(int minutesPerTick, long completedTicks) {
        return clockAt(minutesPerTick, 1, completedTicks);
    }

    static SimulationClock clockAt(int minutesPerTick, int ticksPerSecond, long completedTicks) {
        SimulationClock clock = new SimulationClock(new SimulationConfig(minutesPerTick, ticksPerSecond));

        for (long tick = 0; tick < completedTicks; tick++) {
            clock.advance();
        }

        assertThat(clock.completedTicks()).as("setup did not reach %s ticks", completedTicks).isEqualTo(completedTicks);

        return clock;
    }

    static SystemSchedule frozenScheduleOf(SimulationSystem... systems) {
        SystemSchedule schedule = new SystemSchedule();

        for (SimulationSystem system : systems) {
            schedule.register(system);
        }

        schedule.freeze();

        assertThat(schedule.isFrozen()).as("setup did not freeze the schedule").isTrue();
        assertThat(schedule.systems()).as("setup did not register every system").containsExactly(systems);

        return schedule;
    }

}
