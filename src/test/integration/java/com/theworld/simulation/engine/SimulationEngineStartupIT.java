package com.theworld.simulation.engine;

import com.theworld.config.SimulationConfig;
import com.theworld.validation.RejectedArgumentException;
import com.theworld.validation.RejectedStateException;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static com.theworld.simulation.engine.EngineLifecycleRejection.CANNOT_START;
import static com.theworld.simulation.engine.SystemScheduleRejection.FROZEN;
import static com.theworld.simulation.engine.SystemScheduleRejection.MISSING_SYSTEM;
import static com.theworld.testing.Rejections.assertRejected;
import static com.theworld.testing.Rejections.assertRejection;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.catchThrowable;

class SimulationEngineStartupIT {

    private static final long BOUND_SECONDS = 10;
    private static final int ROUNDS = 200;
    private static final Set<Thread.State> WAITING_STATES =
            Set.of(Thread.State.BLOCKED, Thread.State.WAITING, Thread.State.TIMED_WAITING);

    private final ExecutorService firstCaller = callerThread("first-caller");
    private final ExecutorService secondCaller = callerThread("second-caller");
    private final ExecutorService observer = callerThread("observer");
    private final ThreadGroup callerGroup = new ThreadGroup("engine-startup-caller");
    private final ExecutorService groupedCaller = Executors.newSingleThreadExecutor(
            Thread.ofPlatform().group(this.callerGroup).name("grouped-caller").daemon().factory());

    @AfterEach
    void stopTheTestThreads() throws InterruptedException {
        List<ExecutorService> executors = List.of(this.firstCaller, this.secondCaller, this.observer, this.groupedCaller);
        executors.forEach(ExecutorService::shutdownNow);

        for (ExecutorService executor : executors) {
            assertThat(executor.awaitTermination(BOUND_SECONDS, TimeUnit.SECONDS)).as("test thread stopped").isTrue();
        }
    }

    @Test
    void concurrentStartsHaveExactlyOneSuccess() throws Exception {
        for (int round = 0; round < ROUNDS; round++) {
            SimulationEngine engine = newEngine();
            StartingGate gate = new StartingGate();
            Future<Throwable> first = gate.enter(this.firstCaller, () -> catchThrowable(engine::start));
            Future<Throwable> second = gate.enter(this.secondCaller, () -> catchThrowable(engine::start));

            gate.open();

            List<Throwable> outcomes = Arrays.asList(outcomeOf(first), outcomeOf(second));
            assertThat(outcomes).as("successful starts in round %d", round).filteredOn(Objects::isNull).hasSize(1);
            assertThat(outcomes).as("rejected starts in round %d", round).filteredOn(Objects::nonNull)
                    .singleElement()
                    .satisfies(rejection -> assertRejection(rejection, RejectedStateException.class, CANNOT_START));
            assertThat(statusOf(engine)).as("status in round %d", round).isEqualTo(EngineStatus.RUNNING);
        }
    }

    @Test
    void registrationsRacingStartupEitherCompleteBeforeItOrAreRejectedAsFrozen() throws Exception {
        for (int round = 0; round < ROUNDS; round++) {
            SimulationEngine engine = newEngine();
            StartingGate gate = new StartingGate();
            Future<List<Throwable>> registering = gate.enter(this.firstCaller,
                    () -> registerEach(engine, "environment", "human-needs", "resource-regeneration"));
            Future<Throwable> starting = gate.enter(this.secondCaller, () -> catchThrowable(engine::start));

            gate.open();

            List<Throwable> registrations = outcomeOf(registering);
            assertThat(outcomeOf(starting)).as("startup in round %d", round).isNull();
            assertThat(registrations).as("registrations before startup come first in round %d", round)
                    .map(Objects::isNull)
                    .isSortedAccordingTo(Comparator.reverseOrder());
            assertThat(registrations).as("registrations after startup in round %d", round)
                    .filteredOn(Objects::nonNull)
                    .allSatisfy(rejection -> assertRejection(rejection, RejectedStateException.class, FROZEN));
            assertThat(statusOf(engine)).as("status in round %d", round).isEqualTo(EngineStatus.RUNNING);
        }
    }

    @Test
    void startupWaitsForARegistrationInProgress() throws Exception {
        SimulationEngine engine = newEngine();
        IdentifierGatedSystem system = new IdentifierGatedSystem("environment");
        Future<Throwable> registering = this.firstCaller.submit(() -> catchThrowable(() -> engine.registerSystem(system)));
        system.awaitIdentifierRequested();
        AtomicReference<Thread> startingThread = new AtomicReference<>();
        Future<Throwable> starting = this.secondCaller.submit(() -> {
            startingThread.set(Thread.currentThread());
            return catchThrowable(engine::start);
        });
        awaitUntil("startup finished or waiting", () -> starting.isDone() || isWaiting(startingThread.get()));
        boolean startedDuringRegistration = starting.isDone();

        system.releaseIdentifier();

        assertThat(startedDuringRegistration).as("startup finished during a registration").isFalse();
        assertThat(outcomeOf(registering)).as("registration").isNull();
        assertThat(outcomeOf(starting)).as("startup").isNull();
        assertThat(statusOf(engine)).isEqualTo(EngineStatus.RUNNING);
    }

    static Stream<Arguments> operations() {
        return Stream.of(
                operation("status read", SimulationEngine::status),
                operation("registration", engine -> engine.registerSystem(new RecordingSimulationSystem("environment"))),
                operation("rejected registration", engine ->
                        assertRejected(RejectedArgumentException.class, MISSING_SYSTEM, () -> engine.registerSystem(null))),
                operation("start", SimulationEngine::start),
                operation("rejected start", engine -> {
                    engine.start();
                    assertRejected(RejectedStateException.class, CANNOT_START, engine::start);
                }),
                operation("registration rejected as frozen", engine -> {
                    engine.start();
                    assertRejected(RejectedStateException.class, FROZEN,
                            () -> engine.registerSystem(new RecordingSimulationSystem("environment")));
                })
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("operations")
    void anOperationOnOneThreadLetsLaterCallersOnAnotherProceed(String scenario, Consumer<SimulationEngine> operation)
            throws Exception {
        SimulationEngine engine = newEngine();
        outcomeOf(this.firstCaller.submit(() -> operation.accept(engine)));

        Future<EngineStatus> laterCaller = this.secondCaller.submit(() -> {
            engine.status();
            catchThrowable(() -> engine.registerSystem(new RecordingSimulationSystem("human-needs")));
            catchThrowable(engine::start);
            return engine.status();
        });

        assertThat(outcomeOf(laterCaller)).isEqualTo(EngineStatus.RUNNING);
    }

    @Test
    void startupLeavesNoOtherThreadRunning() throws Exception {
        SimulationEngine engine = newEngine();
        engine.registerSystem(new RecordingSimulationSystem("environment"));

        Future<Integer> liveThreads = this.groupedCaller.submit(() -> {
            engine.start();
            return this.callerGroup.activeCount();
        });

        assertThat(outcomeOf(liveThreads)).as("live threads in the caller's group, the caller included").isEqualTo(1);
    }

    private static SimulationEngine newEngine() {
        return new SimulationEngine(new SimulationConfig(10, 1), () -> 0L);
    }

    private static Arguments operation(String scenario, Consumer<SimulationEngine> operation) {
        return Arguments.of(scenario, operation);
    }

    private static ExecutorService callerThread(String name) {
        return Executors.newSingleThreadExecutor(Thread.ofPlatform().name(name).daemon().factory());
    }

    private static List<Throwable> registerEach(SimulationEngine engine, String... identifiers) {
        List<Throwable> outcomes = new ArrayList<>();
        for (String identifier : identifiers) {
            outcomes.add(catchThrowable(() -> engine.registerSystem(new RecordingSimulationSystem(identifier))));
        }
        return outcomes;
    }

    private static <T> T outcomeOf(Future<T> future) throws Exception {
        return future.get(BOUND_SECONDS, TimeUnit.SECONDS);
    }

    private EngineStatus statusOf(SimulationEngine engine) throws Exception {
        return outcomeOf(this.observer.submit(engine::status));
    }

    private static boolean isWaiting(Thread thread) {
        return thread != null && WAITING_STATES.contains(thread.getState());
    }

    private void awaitUntil(String condition, BooleanSupplier satisfied) {
        Future<?> watching = this.observer.submit(() -> {
            while (!satisfied.getAsBoolean() && !Thread.currentThread().isInterrupted()) {
                Thread.yield();
            }
        });

        assertThatCode(() -> outcomeOf(watching)).as(condition).doesNotThrowAnyException();
    }

    private static void awaitSignal(CountDownLatch signal, String description) {
        try {
            assertThat(signal.await(BOUND_SECONDS, TimeUnit.SECONDS)).as(description).isTrue();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new AssertionError("interrupted while waiting for " + description, interrupted);
        }
    }

    private static final class StartingGate {

        private final CountDownLatch ready = new CountDownLatch(2);
        private final CountDownLatch open = new CountDownLatch(1);

        <T> Future<T> enter(ExecutorService caller, Callable<T> call) {
            return caller.submit(() -> {
                this.ready.countDown();
                awaitSignal(this.open, "gate opened");
                return call.call();
            });
        }

        void open() {
            awaitSignal(this.ready, "both callers at the gate");
            this.open.countDown();
        }

    }

    private static final class IdentifierGatedSystem implements SimulationSystem {

        private final String id;
        private final CountDownLatch requested = new CountDownLatch(1);
        private final CountDownLatch released = new CountDownLatch(1);

        IdentifierGatedSystem(String id) {
            this.id = id;
        }

        @Override
        public String id() {
            this.requested.countDown();
            awaitSignal(this.released, "identifier released");
            return this.id;
        }

        @Override
        public void execute(SimulationContext context) {
            throw new AssertionError("executed during registration or startup");
        }

        void awaitIdentifierRequested() {
            awaitSignal(this.requested, "identifier requested");
        }

        void releaseIdentifier() {
            this.released.countDown();
        }

    }

}
