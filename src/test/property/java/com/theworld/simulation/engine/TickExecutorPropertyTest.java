package com.theworld.simulation.engine;

import com.theworld.simulation.time.SimulationCalendar;
import com.theworld.simulation.time.SimulationClock;
import com.theworld.testing.PropertyCheck;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import static com.theworld.testing.PropertyCheck.forAll;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class TickExecutorPropertyTest {

    private static final List<String> IDENTIFIERS = List.of(
            "weather", "environment", "resource-regeneration", "human-needs",
            "settlement-growth", "disease-2", "trade", "migration"
    );
    private static final List<Step> STEPS = List.of(
            Step.START, Step.PAUSE, Step.RESUME, Step.STOP, Step.FAIL, Step.TICK, Step.TICK, Step.TICK
    );
    private static final String NOT_RUNNING = "Cannot execute tick from";

    @Test
    void everyTickRunsEachSystemOnceInRegistrationOrderAndAdvancesTheClockOnce() {
        forAll(samples -> new Run(minutesPerTick(samples), samples.longBetween(0, 500),
                samples.intBetween(0, IDENTIFIERS.size()), samples.intBetween(0, 25)), run -> {
            List<String> executionOrder = new ArrayList<>();
            List<RecordingSimulationSystem> systems = new ArrayList<>();
            for (String identifier : IDENTIFIERS.subList(0, run.systemCount())) {
                systems.add(new RecordingSimulationSystem(identifier, context -> executionOrder.add(identifier)));
            }
            TickExecutorFixture engine = TickExecutorFixture.running(run.minutesPerTick(), run.startTicks(),
                    systems.toArray(SimulationSystem[]::new));

            executeTicks(engine, run.ticks());

            assertThat(executionOrder)
                    .containsExactlyElementsOf(repeated(IDENTIFIERS.subList(0, run.systemCount()), run.ticks()));
            assertThat(systems).allSatisfy(system -> assertThat(system.receivedContexts()).hasSize(run.ticks()));
            assertThat(engine.clock().completedTicks()).isEqualTo(run.startTicks() + run.ticks());
            assertThat(engine.clock().elapsedMinutes())
                    .isEqualTo((run.startTicks() + run.ticks()) * run.minutesPerTick());
            assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.RUNNING);
        });
    }

    @Test
    void everySystemSeesTheTimeBeforeEachAdvance() {
        forAll(samples -> new Run(minutesPerTick(samples), samples.longBetween(0, 500),
                samples.intBetween(1, IDENTIFIERS.size()), samples.intBetween(0, 25)), run -> {
            SimulationClock clock = TickExecutorFixture.clockAt(run.minutesPerTick(), run.startTicks());
            List<Long> observedTicks = new ArrayList<>();
            List<RecordingSimulationSystem> systems = new ArrayList<>();
            for (String identifier : IDENTIFIERS.subList(0, run.systemCount())) {
                systems.add(new RecordingSimulationSystem(identifier,
                        context -> observedTicks.add(clock.completedTicks())));
            }
            TickExecutorFixture engine = TickExecutorFixture.running(clock, systems.toArray(SimulationSystem[]::new));

            executeTicks(engine, run.ticks());

            List<SimulationContext> expectedContexts = expectedContexts(run.minutesPerTick(), run.startTicks(),
                    run.ticks());
            assertThat(systems).allSatisfy(system ->
                    assertThat(system.receivedContexts()).containsExactlyElementsOf(expectedContexts));
            List<Long> expectedObservedTicks = new ArrayList<>();
            for (int tick = 0; tick < run.ticks(); tick++) {
                for (int system = 0; system < run.systemCount(); system++) {
                    expectedObservedTicks.add(run.startTicks() + tick);
                }
            }
            assertThat(observedTicks).containsExactlyElementsOf(expectedObservedTicks);
        });
    }

    @Test
    void everySystemInATickReceivesTheSameContextInstance() {
        forAll(samples -> new Run(minutesPerTick(samples), samples.longBetween(0, 500),
                samples.intBetween(1, IDENTIFIERS.size()), samples.intBetween(1, 25)), run -> {
            List<RecordingSimulationSystem> systems = recordingSystems(IDENTIFIERS.subList(0, run.systemCount()));
            TickExecutorFixture engine = TickExecutorFixture.running(run.minutesPerTick(), run.startTicks(),
                    systems.toArray(SimulationSystem[]::new));

            executeTicks(engine, run.ticks());

            for (int tick = 0; tick < run.ticks(); tick++) {
                SimulationContext shared = systems.getFirst().receivedContexts().get(tick);
                for (RecordingSimulationSystem system : systems) {
                    assertThat(system.receivedContexts().get(tick)).isSameAs(shared);
                }
            }
        });
    }

    @Test
    void aFailingSystemStopsTheTickAtItsPositionWithoutAdvancingTheClock() {
        forAll(TickExecutorPropertyTest::failingRun, run -> {
            List<String> identifiers = IDENTIFIERS.subList(0, run.systemCount());
            List<RecordingSimulationSystem> before = recordingSystems(identifiers.subList(0, run.failingPosition()));
            RecordingSimulationSystem failing = new RecordingSimulationSystem(identifiers.get(run.failingPosition()),
                    SystemFailures.throwing(run.failure()));
            List<RecordingSimulationSystem> after = recordingSystems(
                    identifiers.subList(run.failingPosition() + 1, run.systemCount()));
            List<SimulationSystem> systems = concatenated(before, failing, after);
            TickExecutorFixture engine = TickExecutorFixture.running(run.minutesPerTick(), run.startTicks(),
                    systems.toArray(SimulationSystem[]::new));

            Throwable thrown = catchThrowable(engine.executor()::executeTick);

            SimulationContext expectedContext = expectedContexts(run.minutesPerTick(), run.startTicks(), 1)
                    .getFirst();
            assertThat(thrown).isSameAs(run.failure());
            assertThat(before).allSatisfy(system ->
                    assertThat(system.receivedContexts()).containsExactly(expectedContext));
            assertThat(failing.receivedContexts()).containsExactly(expectedContext);
            assertThat(after).allSatisfy(system -> assertThat(system.receivedContexts()).isEmpty());
            assertThat(engine.clock().completedTicks()).isEqualTo(run.startTicks());
            assertThat(engine.clock().elapsedMinutes()).isEqualTo(run.startTicks() * run.minutesPerTick());
            assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.FAILED);
            assertThat(engine.schedule().systems()).containsExactlyElementsOf(systems);
        });
    }

    @Test
    void aFailedTickKeepsExactlyTheSuccessfulTicksBeforeIt() {
        forAll(samples -> new FailureAfterTicks(samples.intBetween(0, 20), failingRun(samples)), run -> {
            FailingRun failingRun = run.failingRun();
            List<String> identifiers = IDENTIFIERS.subList(0, failingRun.systemCount());
            List<RecordingSimulationSystem> before = recordingSystems(
                    identifiers.subList(0, failingRun.failingPosition()));
            RecordingSimulationSystem failing = new RecordingSimulationSystem(
                    identifiers.get(failingRun.failingPosition()),
                    SystemFailures.throwingAfter(run.successfulTicks(), failingRun.failure()));
            List<RecordingSimulationSystem> after = recordingSystems(
                    identifiers.subList(failingRun.failingPosition() + 1, failingRun.systemCount()));
            TickExecutorFixture engine = TickExecutorFixture.running(failingRun.minutesPerTick(),
                    failingRun.startTicks(), concatenated(before, failing, after).toArray(SimulationSystem[]::new));
            executeTicks(engine, run.successfulTicks());

            Throwable failedTick = catchThrowable(engine.executor()::executeTick);
            Throwable laterTick = catchThrowable(engine.executor()::executeTick);

            long completedTicks = failingRun.startTicks() + run.successfulTicks();
            assertThat(failedTick).isSameAs(failingRun.failure());
            assertThat(laterTick).isInstanceOf(IllegalStateException.class).hasMessageStartingWith(NOT_RUNNING);
            assertThat(engine.clock().completedTicks()).isEqualTo(completedTicks);
            assertThat(engine.clock().elapsedMinutes()).isEqualTo(completedTicks * failingRun.minutesPerTick());
            assertThat(engine.lifecycle().status()).isEqualTo(EngineStatus.FAILED);
            assertThat(before).allSatisfy(system ->
                    assertThat(system.receivedContexts()).hasSize(run.successfulTicks() + 1));
            assertThat(failing.receivedContexts()).hasSize(run.successfulTicks() + 1);
            assertThat(after).allSatisfy(system ->
                    assertThat(system.receivedContexts()).hasSize(run.successfulTicks()));
        });
    }

    @Test
    void ticksPerSecondDoesNotChangeTheExecutionHistory() {
        forAll(samples -> new PacedRuns(
                new Run(minutesPerTick(samples), samples.longBetween(0, 500),
                        samples.intBetween(1, IDENTIFIERS.size()), samples.intBetween(0, 25)),
                samples.intBetween(1, Integer.MAX_VALUE),
                samples.intBetween(1, Integer.MAX_VALUE)
        ), runs -> {
            Run run = runs.run();
            List<RecordingSimulationSystem> firstSystems = recordingSystems(IDENTIFIERS.subList(0, run.systemCount()));
            List<RecordingSimulationSystem> secondSystems = recordingSystems(
                    IDENTIFIERS.subList(0, run.systemCount()));
            TickExecutorFixture first = TickExecutorFixture.running(
                    TickExecutorFixture.clockAt(run.minutesPerTick(), runs.firstTicksPerSecond(), run.startTicks()),
                    firstSystems.toArray(SimulationSystem[]::new));
            TickExecutorFixture second = TickExecutorFixture.running(
                    TickExecutorFixture.clockAt(run.minutesPerTick(), runs.secondTicksPerSecond(), run.startTicks()),
                    secondSystems.toArray(SimulationSystem[]::new));

            executeTicks(first, run.ticks());
            executeTicks(second, run.ticks());

            for (int index = 0; index < run.systemCount(); index++) {
                assertThat(secondSystems.get(index).receivedContexts())
                        .containsExactlyElementsOf(firstSystems.get(index).receivedContexts());
            }
            assertThat(second.clock().completedTicks()).isEqualTo(first.clock().completedTicks());
            assertThat(second.clock().elapsedMinutes()).isEqualTo(first.clock().elapsedMinutes());
        });
    }

    @Test
    void ticksAdvanceTimeOnlyWhileTheLifecycleIsRunning() {
        forAll(samples -> new StepRun(minutesPerTick(samples), samples.listOf(30, () -> samples.oneOf(STEPS))),
                run -> {
                    RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
                    SimulationClock clock = TickExecutorFixture.clockAt(run.minutesPerTick(), 0);
                    EngineLifecycle lifecycle = new EngineLifecycle();
                    TickExecutor executor = new TickExecutor(clock, lifecycle,
                            TickExecutorFixture.frozenScheduleOf(environment));
                    long expectedTicks = 0;

                    for (Step step : run.steps()) {
                        EngineStatus before = lifecycle.status();
                        boolean tickRuns = step == Step.TICK && before == EngineStatus.RUNNING;

                        Throwable failure = catchThrowable(() -> step.applyTo(lifecycle, executor));

                        if (tickRuns) {
                            expectedTicks++;
                            assertThat(failure).isNull();
                            assertThat(lifecycle.status()).isEqualTo(EngineStatus.RUNNING);
                        } else if (step == Step.TICK) {
                            assertThat(failure).isInstanceOf(IllegalStateException.class)
                                    .hasMessageStartingWith(NOT_RUNNING);
                            assertThat(lifecycle.status()).isEqualTo(before);
                        }
                        assertThat(clock.completedTicks()).isEqualTo(expectedTicks);
                        assertThat(environment.receivedContexts()).hasSize(Math.toIntExact(expectedTicks));
                    }

                    assertThat(environment.receivedContexts())
                            .containsExactlyElementsOf(expectedContexts(run.minutesPerTick(), 0, expectedTicks));
                });
    }

    private static int minutesPerTick(PropertyCheck samples) {
        return samples.intBetween(1, Integer.MAX_VALUE);
    }

    private static FailingRun failingRun(PropertyCheck samples) {
        int systemCount = samples.intBetween(1, IDENTIFIERS.size());
        Throwable failure = samples.nextBoolean()
                ? new IllegalStateException("system failure")
                : new AssertionError("system error");

        return new FailingRun(minutesPerTick(samples), samples.longBetween(0, 500), systemCount,
                samples.intBetween(0, systemCount - 1), failure);
    }

    private static void executeTicks(TickExecutorFixture engine, long ticks) {
        for (long tick = 0; tick < ticks; tick++) {
            engine.executor().executeTick();
        }
    }

    private static List<SimulationContext> expectedContexts(int minutesPerTick, long startTicks, long ticks) {
        List<SimulationContext> contexts = new ArrayList<>();

        for (long tick = startTicks; tick < startTicks + ticks; tick++) {
            long elapsedMinutes = tick * minutesPerTick;
            contexts.add(new SimulationContext(tick, elapsedMinutes, minutesPerTick,
                    SimulationCalendar.fromElapsedMinutes(elapsedMinutes)));
        }

        return contexts;
    }

    private static List<RecordingSimulationSystem> recordingSystems(List<String> identifiers) {
        List<RecordingSimulationSystem> systems = new ArrayList<>();

        for (String identifier : identifiers) {
            systems.add(new RecordingSimulationSystem(identifier));
        }

        return systems;
    }

    private static List<SimulationSystem> concatenated(List<RecordingSimulationSystem> before,
                                                       RecordingSimulationSystem failing,
                                                       List<RecordingSimulationSystem> after) {
        List<SimulationSystem> systems = new ArrayList<>(before);
        systems.add(failing);
        systems.addAll(after);

        return systems;
    }

    private static List<String> repeated(List<String> identifiers, int times) {
        List<String> repeated = new ArrayList<>();

        for (int time = 0; time < times; time++) {
            repeated.addAll(identifiers);
        }

        return repeated;
    }

    private enum Step {
        START((lifecycle, executor) -> LifecycleOperation.START.applyTo(lifecycle)),
        PAUSE((lifecycle, executor) -> LifecycleOperation.PAUSE.applyTo(lifecycle)),
        RESUME((lifecycle, executor) -> LifecycleOperation.RESUME.applyTo(lifecycle)),
        STOP((lifecycle, executor) -> LifecycleOperation.STOP.applyTo(lifecycle)),
        FAIL((lifecycle, executor) -> LifecycleOperation.FAIL.applyTo(lifecycle)),
        TICK((lifecycle, executor) -> executor.executeTick());

        private final BiConsumer<EngineLifecycle, TickExecutor> action;

        Step(BiConsumer<EngineLifecycle, TickExecutor> action) {
            this.action = action;
        }

        void applyTo(EngineLifecycle lifecycle, TickExecutor executor) {
            this.action.accept(lifecycle, executor);
        }
    }

    private record Run(int minutesPerTick, long startTicks, int systemCount, int ticks) {
    }

    private record FailingRun(int minutesPerTick, long startTicks, int systemCount, int failingPosition,
                              Throwable failure) {
    }

    private record FailureAfterTicks(int successfulTicks, FailingRun failingRun) {
    }

    private record PacedRuns(Run run, int firstTicksPerSecond, int secondTicksPerSecond) {
    }

    private record StepRun(int minutesPerTick, List<Step> steps) {
    }

}
