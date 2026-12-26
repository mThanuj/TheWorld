package com.theworld.simulation.time;

import com.theworld.config.SimulationConfig;
import com.theworld.simulation.engine.EngineLifecycle;
import com.theworld.simulation.engine.EngineStatus;
import com.theworld.simulation.engine.SimulationContext;
import com.theworld.simulation.engine.SimulationSystem;
import com.theworld.simulation.engine.SystemSchedule;
import com.theworld.simulation.engine.TickExecutor;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class TickExecutorClockOverflowComponentTest {

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "tick counter at its maximum,      1,  9223372036854775807, 9223372036854775807",
            "elapsed minutes at their maximum, 10, 922337203685477580,  9223372036854775800"
    })
    void anAdvanceThatWouldOverflowFailsTheEngineAfterEverySystemHasRun(String scenario, int minutesPerTick,
                                                                        long completedTicks,
                                                                        long elapsedMinutes) {
        ContextRecordingSystem environment = new ContextRecordingSystem("environment");
        ContextRecordingSystem needs = new ContextRecordingSystem("human-needs");
        SimulationClock clock = new SimulationClock(new SimulationConfig(minutesPerTick, 1), completedTicks);
        EngineLifecycle lifecycle = new EngineLifecycle();
        lifecycle.start();
        SystemSchedule schedule = new SystemSchedule();
        schedule.register(environment);
        schedule.register(needs);
        schedule.freeze();
        TickExecutor executor = new TickExecutor(clock, lifecycle, schedule);

        Throwable thrown = catchThrowable(executor::executeTick);

        assertThat(thrown).isInstanceOf(ArithmeticException.class);
        assertThat(lifecycle.status()).isEqualTo(EngineStatus.FAILED);
        assertThat(clock.completedTicks()).isEqualTo(completedTicks);
        assertThat(clock.elapsedMinutes()).isEqualTo(elapsedMinutes);
        SimulationContext expectedContext = new SimulationContext(completedTicks, elapsedMinutes, minutesPerTick,
                SimulationCalendar.fromElapsedMinutes(elapsedMinutes));
        assertThat(environment.receivedContexts()).containsExactly(expectedContext);
        assertThat(needs.receivedContexts()).containsExactly(expectedContext);
        assertThat(schedule.systems()).containsExactly(environment, needs);
    }

    private static final class ContextRecordingSystem implements SimulationSystem {

        private final String id;
        private final List<SimulationContext> receivedContexts = new ArrayList<>();

        private ContextRecordingSystem(String id) {
            this.id = id;
        }

        @Override
        public String id() {
            return this.id;
        }

        @Override
        public void execute(SimulationContext context) {
            this.receivedContexts.add(context);
        }

        private List<SimulationContext> receivedContexts() {
            return List.copyOf(this.receivedContexts);
        }

    }

}
