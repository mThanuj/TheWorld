package com.theworld.simulation.engine;

import com.theworld.config.SimulationConfig;
import com.theworld.simulation.time.SimulationClock;
import com.theworld.simulation.time.SimulationDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.catchThrowable;

class TickExecutorTest {

    private static final String NOT_RUNNING = "Cannot execute tick from";
    private static final String NOT_FROZEN = "System schedule must be frozen";

    static Stream<Arguments> missingDependencies() {
        SimulationClock clock = new SimulationClock(new SimulationConfig(10, 1));
        EngineLifecycle lifecycle = new EngineLifecycle();
        SystemSchedule schedule = new SystemSchedule();

        return Stream.of(
                Arguments.of("missing clock", null, lifecycle, schedule, "Simulation clock must not be null"),
                Arguments.of("missing lifecycle", clock, null, schedule, "Engine lifecycle must not be null"),
                Arguments.of("missing schedule", clock, lifecycle, null, "System schedule must not be null")
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("missingDependencies")
    void rejectsAMissingDependency(String scenario, SimulationClock clock, EngineLifecycle lifecycle,
                                   SystemSchedule schedule, String expectedRule) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new TickExecutor(clock, lifecycle, schedule))
                .withMessageStartingWith(expectedRule);
    }

    @Test
    void constructionNeitherStartsTheLifecycleNorFreezesTheSchedule() {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationClock clock = TickExecutorFixture.clockAt(10, 3);
        EngineLifecycle lifecycle = new EngineLifecycle();
        SystemSchedule schedule = new SystemSchedule();
        schedule.register(environment);

        new TickExecutor(clock, lifecycle, schedule);

        assertThat(lifecycle.status()).isEqualTo(EngineStatus.READY);
        assertThat(schedule.isFrozen()).isFalse();
        assertThat(schedule.systems()).containsExactly(environment);
        assertThat(clock.completedTicks()).isEqualTo(3);
        assertThat(clock.elapsedMinutes()).isEqualTo(30);
        assertThat(environment.receivedContexts()).isEmpty();
    }

    @Test
    void constructionDoesNotRunATick() {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationClock clock = TickExecutorFixture.clockAt(10, 3);
        EngineLifecycle lifecycle = EngineLifecycles.inStatus(EngineStatus.RUNNING);
        SystemSchedule schedule = TickExecutorFixture.frozenScheduleOf(environment);

        new TickExecutor(clock, lifecycle, schedule);

        assertThat(lifecycle.status()).isEqualTo(EngineStatus.RUNNING);
        assertThat(clock.completedTicks()).isEqualTo(3);
        assertThat(clock.elapsedMinutes()).isEqualTo(30);
        assertThat(environment.receivedContexts()).isEmpty();
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(value = EngineStatus.class, names = "RUNNING", mode = EnumSource.Mode.EXCLUDE)
    void rejectsATickUnlessRunningAndChangesNothing(EngineStatus status) {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationClock clock = TickExecutorFixture.clockAt(10, 3);
        EngineLifecycle lifecycle = EngineLifecycles.inStatus(status);
        SystemSchedule schedule = TickExecutorFixture.frozenScheduleOf(environment);
        TickExecutor executor = new TickExecutor(clock, lifecycle, schedule);

        assertThatIllegalStateException()
                .isThrownBy(executor::executeTick)
                .withMessageStartingWith(NOT_RUNNING);

        assertThat(lifecycle.status()).isEqualTo(status);
        assertThat(clock.completedTicks()).isEqualTo(3);
        assertThat(clock.elapsedMinutes()).isEqualTo(30);
        assertThat(environment.receivedContexts()).isEmpty();
        assertThat(schedule.systems()).containsExactly(environment);
        assertThat(schedule.isFrozen()).isTrue();
    }

    @Test
    void rejectsATickWhileTheScheduleIsUnfrozenAndChangesNothing() {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationClock clock = TickExecutorFixture.clockAt(10, 3);
        EngineLifecycle lifecycle = EngineLifecycles.inStatus(EngineStatus.RUNNING);
        SystemSchedule schedule = new SystemSchedule();
        schedule.register(environment);
        TickExecutor executor = new TickExecutor(clock, lifecycle, schedule);

        assertThatIllegalStateException()
                .isThrownBy(executor::executeTick)
                .withMessageStartingWith(NOT_FROZEN);

        assertThat(lifecycle.status()).isEqualTo(EngineStatus.RUNNING);
        assertThat(clock.completedTicks()).isEqualTo(3);
        assertThat(clock.elapsedMinutes()).isEqualTo(30);
        assertThat(environment.receivedContexts()).isEmpty();
        assertThat(schedule.systems()).containsExactly(environment);
        assertThat(schedule.isFrozen()).isFalse();
    }

    @ParameterizedTest(name = "{0} with an unfrozen schedule")
    @EnumSource(value = EngineStatus.class, names = "RUNNING", mode = EnumSource.Mode.EXCLUDE)
    void checksTheLifecycleBeforeTheSchedule(EngineStatus status) {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationClock clock = TickExecutorFixture.clockAt(10, 3);
        EngineLifecycle lifecycle = EngineLifecycles.inStatus(status);
        SystemSchedule schedule = new SystemSchedule();
        schedule.register(environment);
        TickExecutor executor = new TickExecutor(clock, lifecycle, schedule);

        assertThatIllegalStateException()
                .isThrownBy(executor::executeTick)
                .withMessageStartingWith(NOT_RUNNING);

        assertThat(lifecycle.status()).isEqualTo(status);
        assertThat(clock.completedTicks()).isEqualTo(3);
        assertThat(environment.receivedContexts()).isEmpty();
        assertThat(schedule.isFrozen()).isFalse();
    }

    @Test
    void runsASingleSystemOnceWithTheTimeBeforeTheTick() {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        TickExecutorFixture engine = TickExecutorFixture.running(10, 3, environment);

        engine.executor().executeTick();

        assertThat(environment.receivedContexts())
                .containsExactly(new SimulationContext(3, 30, 10, new SimulationDateTime(1, 1, 1, 0, 30)));
        assertThat(engine.clock().completedTicks()).isEqualTo(4);
        assertThat(engine.clock().elapsedMinutes()).isEqualTo(40);
        assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.RUNNING);
        assertThat(engine.schedule().systems()).containsExactly(environment);
        assertThat(engine.schedule().isFrozen()).isTrue();
    }

    @Test
    void runsEverySystemOnceInRegistrationOrder() {
        List<String> executionOrder = new ArrayList<>();
        RecordingSimulationSystem resources = new RecordingSimulationSystem("resource-regeneration",
                context -> executionOrder.add("resource-regeneration"));
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment",
                context -> executionOrder.add("environment"));
        RecordingSimulationSystem needs = new RecordingSimulationSystem("human-needs",
                context -> executionOrder.add("human-needs"));
        TickExecutorFixture engine = TickExecutorFixture.running(10, 0, resources, environment, needs);

        engine.executor().executeTick();

        assertThat(executionOrder).containsExactly("resource-regeneration", "environment", "human-needs");
        assertThat(resources.receivedContexts()).hasSize(1);
        assertThat(environment.receivedContexts()).hasSize(1);
        assertThat(needs.receivedContexts()).hasSize(1);
        assertThat(engine.schedule().systems()).containsExactly(resources, environment, needs);
    }

    @Test
    void givesEverySystemInATickTheSameContextInstance() {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        RecordingSimulationSystem needs = new RecordingSimulationSystem("human-needs");
        RecordingSimulationSystem resources = new RecordingSimulationSystem("resource-regeneration");
        TickExecutorFixture engine = TickExecutorFixture.running(10, 0, environment, needs, resources);

        engine.executor().executeTick();

        SimulationContext shared = environment.receivedContexts().getFirst();
        assertThat(needs.receivedContexts()).singleElement().isSameAs(shared);
        assertThat(resources.receivedContexts()).singleElement().isSameAs(shared);
    }

    @Test
    void advancesTheClockOnlyAfterTheLastSystemHasRun() {
        SimulationClock clock = TickExecutorFixture.clockAt(10, 5);
        List<Long> observedTicks = new ArrayList<>();
        List<Long> observedMinutes = new ArrayList<>();
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment", context -> {
            observedTicks.add(clock.completedTicks());
            observedMinutes.add(clock.elapsedMinutes());
        });
        RecordingSimulationSystem needs = new RecordingSimulationSystem("human-needs", context -> {
            observedTicks.add(clock.completedTicks());
            observedMinutes.add(clock.elapsedMinutes());
        });
        TickExecutorFixture engine = TickExecutorFixture.running(clock, environment, needs);

        engine.executor().executeTick();

        assertThat(observedTicks).containsExactly(5L, 5L);
        assertThat(observedMinutes).containsExactly(50L, 50L);
        assertThat(clock.completedTicks()).isEqualTo(6);
        assertThat(clock.elapsedMinutes()).isEqualTo(60);
    }

    @Test
    void advancesTheClockForAnEmptySchedule() {
        TickExecutorFixture engine = TickExecutorFixture.running(10, 0);

        engine.executor().executeTick();

        assertThat(engine.clock().completedTicks()).isEqualTo(1);
        assertThat(engine.clock().elapsedMinutes()).isEqualTo(10);
        assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.RUNNING);
        assertThat(engine.schedule().systems()).isEmpty();
    }

    static Stream<Arguments> failingPositions() {
        return Stream.of(
                Arguments.of("first system fails", 0, List.of(1, 0, 0)),
                Arguments.of("middle system fails", 1, List.of(1, 1, 0)),
                Arguments.of("last system fails", 2, List.of(1, 1, 1))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("failingPositions")
    void aFailingSystemStopsTheTickFailsTheEngineAndRethrows(String scenario, int failingPosition,
                                                             List<Integer> expectedExecutions) {
        RuntimeException failure = new IllegalStateException("system failure");
        List<RecordingSimulationSystem> systems = new ArrayList<>(List.of(
                new RecordingSimulationSystem("environment"),
                new RecordingSimulationSystem("human-needs"),
                new RecordingSimulationSystem("resource-regeneration")
        ));
        systems.set(failingPosition, new RecordingSimulationSystem(systems.get(failingPosition).id(),
                SystemFailures.throwing(failure)));
        TickExecutorFixture engine = TickExecutorFixture.running(10, 2, systems.toArray(SimulationSystem[]::new));

        Throwable thrown = catchThrowable(engine.executor()::executeTick);

        assertThat(thrown).isSameAs(failure);
        assertThat(systems)
                .extracting(system -> system.receivedContexts().size())
                .containsExactlyElementsOf(expectedExecutions);
        assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.FAILED);
        assertThat(engine.clock().completedTicks()).isEqualTo(2);
        assertThat(engine.clock().elapsedMinutes()).isEqualTo(20);
        assertThat(engine.schedule().systems()).containsExactlyElementsOf(systems);
        assertThat(engine.schedule().isFrozen()).isTrue();
    }

    @Test
    void anErrorFromASystemAlsoFailsTheEngineAndIsRethrown() {
        AssertionError failure = new AssertionError("system error");
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        RecordingSimulationSystem needs = new RecordingSimulationSystem("human-needs",
                SystemFailures.throwing(failure));
        RecordingSimulationSystem resources = new RecordingSimulationSystem("resource-regeneration");
        TickExecutorFixture engine = TickExecutorFixture.running(10, 2, environment, needs, resources);

        Throwable thrown = catchThrowable(engine.executor()::executeTick);

        assertThat(thrown).isSameAs(failure);
        assertThat(environment.receivedContexts()).hasSize(1);
        assertThat(needs.receivedContexts()).hasSize(1);
        assertThat(resources.receivedContexts()).isEmpty();
        assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.FAILED);
        assertThat(engine.clock().completedTicks()).isEqualTo(2);
        assertThat(engine.clock().elapsedMinutes()).isEqualTo(20);
    }

    static Stream<Arguments> clockReadFailures() {
        return Stream.of(
                Arguments.of("runtime exception", new IllegalStateException("clock unavailable")),
                Arguments.of("error", new AssertionError("clock error"))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("clockReadFailures")
    void aFailureWhileReadingTheClockFailsTheEngineBeforeAnySystemRuns(String scenario, Throwable failure) {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        FaultySimulationClock clock = new FaultySimulationClock(10);
        clock.advance();
        clock.advance();
        TickExecutorFixture engine = TickExecutorFixture.running(clock, environment);
        clock.failNextReadWith(failure);

        Throwable thrown = catchThrowable(engine.executor()::executeTick);

        assertThat(thrown).isSameAs(failure);
        assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.FAILED);
        assertThat(environment.receivedContexts()).isEmpty();
        assertThat(clock.completedTicks()).isEqualTo(2);
        assertThat(clock.elapsedMinutes()).isEqualTo(20);
        assertThat(engine.schedule().systems()).containsExactly(environment);
        assertThat(engine.schedule().isFrozen()).isTrue();
    }

    @Test
    void rejectsEveryTickAfterAClockReadFailure() {
        RuntimeException failure = new IllegalStateException("clock unavailable");
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        FaultySimulationClock clock = new FaultySimulationClock(10);
        TickExecutorFixture engine = TickExecutorFixture.running(clock, environment);
        clock.failNextReadWith(failure);
        assertThat(catchThrowable(engine.executor()::executeTick)).isSameAs(failure);

        assertThatIllegalStateException()
                .isThrownBy(engine.executor()::executeTick)
                .withMessageStartingWith(NOT_RUNNING);

        assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.FAILED);
        assertThat(environment.receivedContexts()).isEmpty();
        assertThat(clock.completedTicks()).isZero();
        assertThat(clock.elapsedMinutes()).isZero();
    }

    @Test
    void anInconsistentClockReadingFailsTheEngineThroughContextValidation() {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        FaultySimulationClock clock = new FaultySimulationClock(10, 11);
        clock.advance();
        clock.advance();
        TickExecutorFixture engine = TickExecutorFixture.running(clock, environment);

        Throwable thrown = catchThrowable(engine.executor()::executeTick);

        assertThat(thrown)
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith("elapsedMinutes must equal completedTicks * minutesPerTick");
        assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.FAILED);
        assertThat(environment.receivedContexts()).isEmpty();
        assertThat(clock.completedTicks()).isEqualTo(2);
        assertThat(clock.elapsedMinutes()).isEqualTo(20);
        assertThat(engine.schedule().systems()).containsExactly(environment);
        assertThat(engine.schedule().isFrozen()).isTrue();
    }

}
