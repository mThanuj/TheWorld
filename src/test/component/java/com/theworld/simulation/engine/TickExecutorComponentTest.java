package com.theworld.simulation.engine;

import com.theworld.simulation.time.SimulationDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.catchThrowable;

class TickExecutorComponentTest {

    static Stream<Arguments> calendarBoundaries() {
        return Stream.of(
                Arguments.of("epoch", 10, 0L,
                        new SimulationDateTime(1, 1, 1, 0, 0), new SimulationDateTime(1, 1, 1, 0, 10)),
                Arguments.of("day rollover", 10, 143L,
                        new SimulationDateTime(1, 1, 1, 23, 50), new SimulationDateTime(1, 1, 2, 0, 0)),
                Arguments.of("month rollover", 10, 4_319L,
                        new SimulationDateTime(1, 1, 30, 23, 50), new SimulationDateTime(1, 2, 1, 0, 0)),
                Arguments.of("year rollover", 10, 51_839L,
                        new SimulationDateTime(1, 12, 30, 23, 50), new SimulationDateTime(2, 1, 1, 0, 0)),
                Arguments.of("year rollover with day-long ticks", 1_440, 359L,
                        new SimulationDateTime(1, 12, 30, 0, 0), new SimulationDateTime(2, 1, 1, 0, 0))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("calendarBoundaries")
    void eachTickAtACalendarBoundarySeesTheTimeBeforeItsAdvance(String scenario, int minutesPerTick,
                                                                long completedTicks,
                                                                SimulationDateTime beforeAdvance,
                                                                SimulationDateTime afterAdvance) {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        TickExecutorFixture engine = TickExecutorFixture.running(minutesPerTick, completedTicks, environment);

        engine.executor().executeTick();
        engine.executor().executeTick();

        assertThat(environment.receivedContexts()).containsExactly(
                new SimulationContext(completedTicks, completedTicks * minutesPerTick, minutesPerTick, beforeAdvance),
                new SimulationContext(completedTicks + 1, (completedTicks + 1) * minutesPerTick, minutesPerTick,
                        afterAdvance)
        );
        assertThat(engine.clock().completedTicks()).isEqualTo(completedTicks + 2);
        assertThat(engine.clock().elapsedMinutes()).isEqualTo((completedTicks + 2) * minutesPerTick);
    }

    @Test
    void consecutiveTicksGiveEverySystemItsOwnContextAndLeaveEarlierContextsUnchanged() {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        RecordingSimulationSystem needs = new RecordingSimulationSystem("human-needs");
        TickExecutorFixture engine = TickExecutorFixture.running(10, 0, environment, needs);
        engine.executor().executeTick();
        SimulationContext firstContext = environment.receivedContexts().getFirst();

        engine.executor().executeTick();
        engine.executor().executeTick();

        assertThat(environment.receivedContexts()).containsExactly(
                new SimulationContext(0, 0, 10, new SimulationDateTime(1, 1, 1, 0, 0)),
                new SimulationContext(1, 10, 10, new SimulationDateTime(1, 1, 1, 0, 10)),
                new SimulationContext(2, 20, 10, new SimulationDateTime(1, 1, 1, 0, 20))
        );
        assertThat(needs.receivedContexts()).containsExactlyElementsOf(environment.receivedContexts());
        assertThat(environment.receivedContexts().getFirst()).isSameAs(firstContext);
        assertThat(firstContext).isEqualTo(new SimulationContext(0, 0, 10, new SimulationDateTime(1, 1, 1, 0, 0)));
        assertThat(engine.clock().completedTicks()).isEqualTo(3);
        assertThat(engine.clock().elapsedMinutes()).isEqualTo(30);
        assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.RUNNING);
    }

    @Test
    void aFailedTickKeepsTheTicksCompletedBeforeIt() {
        RuntimeException failure = new IllegalStateException("system failure");
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        RecordingSimulationSystem needs = new RecordingSimulationSystem("human-needs",
                SystemFailures.throwingAfter(3, failure));
        RecordingSimulationSystem resources = new RecordingSimulationSystem("resource-regeneration");
        TickExecutorFixture engine = TickExecutorFixture.running(10, 0, environment, needs, resources);
        engine.executor().executeTick();
        engine.executor().executeTick();
        engine.executor().executeTick();

        Throwable thrown = catchThrowable(engine.executor()::executeTick);

        assertThat(thrown).isSameAs(failure);
        assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.FAILED);
        assertThat(engine.clock().completedTicks()).isEqualTo(3);
        assertThat(engine.clock().elapsedMinutes()).isEqualTo(30);
        assertThat(environment.receivedContexts()).hasSize(4);
        assertThat(needs.receivedContexts()).hasSize(4);
        assertThat(resources.receivedContexts()).hasSize(3);
        assertThat(engine.schedule().systems()).containsExactly(environment, needs, resources);
    }

    @Test
    void noTickRunsAfterAFailedTick() {
        RuntimeException failure = new IllegalStateException("system failure");
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        RecordingSimulationSystem needs = new RecordingSimulationSystem("human-needs",
                SystemFailures.throwingAfter(2, failure));
        TickExecutorFixture engine = TickExecutorFixture.running(10, 0, environment, needs);
        engine.executor().executeTick();
        engine.executor().executeTick();
        assertThat(catchThrowable(engine.executor()::executeTick)).isSameAs(failure);

        assertThatIllegalStateException()
                .isThrownBy(engine.executor()::executeTick)
                .withMessageStartingWith("Cannot execute tick from");

        assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.FAILED);
        assertThat(engine.clock().completedTicks()).isEqualTo(2);
        assertThat(engine.clock().elapsedMinutes()).isEqualTo(20);
        assertThat(environment.receivedContexts()).hasSize(3);
        assertThat(needs.receivedContexts()).hasSize(3);
    }

    @Test
    void separateExecutorsAdvanceOnlyTheirOwnDependencies() {
        RecordingSimulationSystem tenMinuteEnvironment = new RecordingSimulationSystem("environment");
        RecordingSimulationSystem hourlyEnvironment = new RecordingSimulationSystem("environment");
        TickExecutorFixture tenMinute = TickExecutorFixture.running(10, 0, tenMinuteEnvironment);
        TickExecutorFixture hourly = TickExecutorFixture.running(60, 0, hourlyEnvironment);

        tenMinute.executor().executeTick();
        tenMinute.executor().executeTick();
        hourly.executor().executeTick();

        assertThat(tenMinute.clock().completedTicks()).isEqualTo(2);
        assertThat(tenMinute.clock().elapsedMinutes()).isEqualTo(20);
        assertThat(hourly.clock().completedTicks()).isEqualTo(1);
        assertThat(hourly.clock().elapsedMinutes()).isEqualTo(60);
        assertThat(tenMinuteEnvironment.receivedContexts()).hasSize(2);
        assertThat(hourlyEnvironment.receivedContexts())
                .containsExactly(new SimulationContext(0, 0, 60, new SimulationDateTime(1, 1, 1, 0, 0)));
    }

}
