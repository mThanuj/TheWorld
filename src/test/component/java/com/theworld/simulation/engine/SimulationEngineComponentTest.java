package com.theworld.simulation.engine;

import com.theworld.config.SimulationConfig;
import com.theworld.simulation.pacing.MonotonicTimeSource;
import com.theworld.validation.RejectedArgumentException;
import com.theworld.validation.RejectedStateException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static com.theworld.simulation.engine.EngineLifecycleRejection.CANNOT_START;
import static com.theworld.simulation.engine.SystemScheduleRejection.BLANK_IDENTIFIER;
import static com.theworld.simulation.engine.SystemScheduleRejection.DUPLICATE_IDENTIFIER;
import static com.theworld.simulation.engine.SystemScheduleRejection.FROZEN;
import static com.theworld.simulation.engine.SystemScheduleRejection.INVALID_IDENTIFIER;
import static com.theworld.simulation.engine.SystemScheduleRejection.MISSING_IDENTIFIER;
import static com.theworld.simulation.engine.SystemScheduleRejection.MISSING_SYSTEM;
import static com.theworld.testing.Rejections.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;

class SimulationEngineComponentTest {

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "environment",
            "human-needs",
            "resource-regeneration",
            "system2",
            "resource-2",
            "a",
            "a1-2b-c3"
    })
    void registeringASystemTakesItsIdentifier(String identifier) {
        SimulationEngine engine = newEngine();

        engine.registerSystem(new RecordingSimulationSystem(identifier));

        assertIdentifierIsTaken(engine, identifier);
    }

    @Test
    void registersSystemsWhoseIdentifiersShareAPrefix() {
        SimulationEngine engine = newEngine();

        engine.registerSystem(new RecordingSimulationSystem("resource"));
        engine.registerSystem(new RecordingSimulationSystem("resource-2"));
        engine.registerSystem(new RecordingSimulationSystem("resource-regeneration"));

        assertIdentifierIsTaken(engine, "resource");
        assertIdentifierIsTaken(engine, "resource-2");
        assertIdentifierIsTaken(engine, "resource-regeneration");
    }

    @Test
    void registrationKeepsTheEngineReady() {
        SimulationEngine engine = newEngine();

        engine.registerSystem(new RecordingSimulationSystem("resource-regeneration"));
        engine.registerSystem(new RecordingSimulationSystem("environment"));
        engine.registerSystem(new RecordingSimulationSystem("human-needs"));

        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    @Test
    void registrationDoesNotExecuteTheSystems() {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        RecordingSimulationSystem failing = new RecordingSimulationSystem("human-needs",
                SystemFailures.throwing(new AssertionError("executed during registration")));
        SimulationEngine engine = newEngine();

        engine.registerSystem(environment);
        engine.registerSystem(failing);

        assertThat(environment.receivedContexts()).isEmpty();
        assertThat(failing.receivedContexts()).isEmpty();
    }

    @Test
    void rejectsANullSystemAndStaysReady() {
        SimulationEngine engine = newEngine();

        assertRejected(RejectedArgumentException.class, MISSING_SYSTEM, () -> engine.registerSystem(null));

        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    @Test
    void rejectsASystemWithANullIdentifierAndStaysReady() {
        SimulationEngine engine = newEngine();

        assertRejected(RejectedArgumentException.class, MISSING_IDENTIFIER,
                () -> engine.registerSystem(new RecordingSimulationSystem(null)));

        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    static Stream<Arguments> invalidIdentifiers() {
        return Stream.of(
                Arguments.of("empty", "", BLANK_IDENTIFIER),
                Arguments.of("whitespace only", " \t ", BLANK_IDENTIFIER),
                Arguments.of("surrounding space", " environment ", INVALID_IDENTIFIER),
                Arguments.of("embedded space", "human needs", INVALID_IDENTIFIER),
                Arguments.of("uppercase letter", "humanNeeds", INVALID_IDENTIFIER),
                Arguments.of("underscore separator", "human_needs", INVALID_IDENTIFIER),
                Arguments.of("leading hyphen", "-environment", INVALID_IDENTIFIER),
                Arguments.of("trailing hyphen", "environment-", INVALID_IDENTIFIER),
                Arguments.of("consecutive hyphens", "human--needs", INVALID_IDENTIFIER),
                Arguments.of("leading digit", "2system", INVALID_IDENTIFIER),
                Arguments.of("punctuation", "human.needs", INVALID_IDENTIFIER),
                Arguments.of("non-ascii letter", "caf\u00e9", INVALID_IDENTIFIER)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidIdentifiers")
    void rejectsAnInvalidIdentifierNamingTheBrokenRule(String scenario, String identifier, SystemScheduleRejection expectedReason) {
        SimulationEngine engine = newEngine();

        assertRejected(RejectedArgumentException.class, expectedReason,
                () -> engine.registerSystem(new RecordingSimulationSystem(identifier)));

        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    @Test
    void rejectsRegisteringTheSameSystemTwice() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationEngine engine = newEngine();
        engine.registerSystem(environment);

        assertRejected(RejectedArgumentException.class, DUPLICATE_IDENTIFIER, () -> engine.registerSystem(environment));

        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    @Test
    void rejectsADifferentSystemWithARegisteredIdentifier() {
        SimulationEngine engine = newEngine();
        engine.registerSystem(new RecordingSimulationSystem("environment"));
        engine.registerSystem(new RecordingSimulationSystem("human-needs"));

        assertRejected(RejectedArgumentException.class, DUPLICATE_IDENTIFIER,
                () -> engine.registerSystem(new RecordingSimulationSystem("environment")));

        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    static Stream<Arguments> rejectedRegistrations() {
        return Stream.of(
                Arguments.of("null system", null, MISSING_SYSTEM),
                Arguments.of("null identifier", new RecordingSimulationSystem(null), MISSING_IDENTIFIER),
                Arguments.of("blank identifier", new RecordingSimulationSystem(" "), BLANK_IDENTIFIER),
                Arguments.of("invalid identifier", new RecordingSimulationSystem("Human-Needs"), INVALID_IDENTIFIER),
                Arguments.of("duplicate identifier", new RecordingSimulationSystem("environment"),
                        DUPLICATE_IDENTIFIER)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rejectedRegistrations")
    void aRejectedRegistrationKeepsEarlierRegistrationsAndAllowsLaterOnes(String scenario,
                                                                         SimulationSystem rejected,
                                                                         SystemScheduleRejection expectedReason) {
        SimulationEngine engine = newEngine();
        engine.registerSystem(new RecordingSimulationSystem("environment"));
        assertRejected(RejectedArgumentException.class, expectedReason, () -> engine.registerSystem(rejected));

        engine.registerSystem(new RecordingSimulationSystem("human-needs"));

        assertIdentifierIsTaken(engine, "environment");
        assertIdentifierIsTaken(engine, "human-needs");
        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    @Test
    void separateEnginesAcceptTheSameIdentifier() {
        MonotonicTimeSource sharedSource = () -> 0L;
        SimulationEngine first = new SimulationEngine(new SimulationConfig(10, 1), sharedSource);
        SimulationEngine second = new SimulationEngine(new SimulationConfig(1_440, 60), sharedSource);
        first.registerSystem(new RecordingSimulationSystem("environment"));

        second.registerSystem(new RecordingSimulationSystem("environment"));

        assertIdentifierIsTaken(first, "environment");
        assertIdentifierIsTaken(second, "environment");
    }

    @Test
    void aRejectedRegistrationInOneEngineDoesNotAffectAnother() {
        SimulationEngine first = newEngine();
        SimulationEngine second = newEngine();
        first.registerSystem(new RecordingSimulationSystem("environment"));
        second.registerSystem(new RecordingSimulationSystem("human-needs"));
        assertRejected(RejectedArgumentException.class, DUPLICATE_IDENTIFIER,
                () -> first.registerSystem(new RecordingSimulationSystem("environment")));

        second.registerSystem(new RecordingSimulationSystem("environment"));

        assertIdentifierIsTaken(second, "environment");
        assertIdentifierIsTaken(second, "human-needs");
        assertThat(first.status()).isEqualTo(EngineStatus.READY);
        assertThat(second.status()).isEqualTo(EngineStatus.READY);
    }

    @Test
    void startingAReadyEngineWithoutSystemsMakesItRunning() {
        SimulationEngine engine = newEngine();

        engine.start();

        assertThat(engine.status()).isEqualTo(EngineStatus.RUNNING);
    }

    @Test
    void startingAReadyEngineWithRegisteredSystemsMakesItRunning() {
        SimulationEngine engine = newEngine();
        engine.registerSystem(new RecordingSimulationSystem("environment"));
        engine.registerSystem(new RecordingSimulationSystem("human-needs"));
        engine.registerSystem(new RecordingSimulationSystem("resource-regeneration"));

        engine.start();

        assertThat(engine.status()).isEqualTo(EngineStatus.RUNNING);
    }

    @Test
    void startupDoesNotExecuteTheRegisteredSystems() {
        RecordingSimulationSystem environment = new RecordingSimulationSystem("environment");
        RecordingSimulationSystem failing = new RecordingSimulationSystem("human-needs",
                SystemFailures.throwing(new AssertionError("executed during startup")));
        SimulationEngine engine = newEngine();
        engine.registerSystem(environment);
        engine.registerSystem(failing);

        engine.start();

        assertThat(environment.receivedContexts()).isEmpty();
        assertThat(failing.receivedContexts()).isEmpty();
    }

    @Test
    void startupDoesNotReadTheTimeSource() {
        AtomicInteger reads = new AtomicInteger();
        SimulationEngine engine = new SimulationEngine(new SimulationConfig(10, 1), countingReads(reads));
        engine.registerSystem(new RecordingSimulationSystem("environment"));

        engine.start();

        assertThat(reads).hasValue(0);
    }

    @Test
    void startsAfterARejectedRegistration() {
        SimulationEngine engine = newEngine();
        assertRejected(RejectedArgumentException.class, MISSING_SYSTEM, () -> engine.registerSystem(null));

        engine.start();

        assertThat(engine.status()).isEqualTo(EngineStatus.RUNNING);
    }

    @Test
    void rejectsStartingARunningEngineAndStaysRunning() {
        SimulationEngine engine = newEngine();
        engine.start();

        assertRejected(RejectedStateException.class, CANNOT_START, engine::start);

        assertThat(engine.status()).isEqualTo(EngineStatus.RUNNING);
    }

    @Test
    void aRejectedStartKeepsRegistrationClosed() {
        SimulationEngine engine = newEngine();
        engine.start();
        assertRejected(RejectedStateException.class, CANNOT_START, engine::start);

        assertRejected(RejectedStateException.class, FROZEN,
                () -> engine.registerSystem(new RecordingSimulationSystem("environment")));

        assertThat(engine.status()).isEqualTo(EngineStatus.RUNNING);
    }

    static Stream<Arguments> registrationsAfterStartup() {
        return Stream.of(
                Arguments.of("valid unregistered system", new RecordingSimulationSystem("human-needs")),
                Arguments.of("system with a registered identifier", new RecordingSimulationSystem("environment")),
                Arguments.of("null system", null),
                Arguments.of("null identifier", new RecordingSimulationSystem(null)),
                Arguments.of("blank identifier", new RecordingSimulationSystem(" ")),
                Arguments.of("invalid identifier", new RecordingSimulationSystem("Human-Needs"))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("registrationsAfterStartup")
    void rejectsEveryRegistrationAfterStartupAsFrozenAndStaysRunning(String scenario, SimulationSystem system) {
        SimulationEngine engine = newEngine();
        engine.registerSystem(new RecordingSimulationSystem("environment"));
        engine.start();

        assertRejected(RejectedStateException.class, FROZEN, () -> engine.registerSystem(system));

        assertThat(engine.status()).isEqualTo(EngineStatus.RUNNING);
    }

    @Test
    void startingOneEngineLeavesAnotherReady() {
        SimulationEngine first = newEngine();
        SimulationEngine second = newEngine();

        first.start();

        assertThat(second.status()).isEqualTo(EngineStatus.READY);
    }

    @Test
    void startingOneEngineLeavesRegistrationWithAnotherOpen() {
        SimulationEngine first = newEngine();
        SimulationEngine second = newEngine();
        first.start();

        second.registerSystem(new RecordingSimulationSystem("environment"));

        assertIdentifierIsTaken(second, "environment");
    }

    @Test
    void separateEnginesStartIndependently() {
        SimulationEngine first = newEngine();
        SimulationEngine second = newEngine();
        first.start();

        second.start();

        assertThat(first.status()).isEqualTo(EngineStatus.RUNNING);
        assertThat(second.status()).isEqualTo(EngineStatus.RUNNING);
    }

    private static SimulationEngine newEngine() {
        return new SimulationEngine(new SimulationConfig(10, 1), () -> 0L);
    }

    private static MonotonicTimeSource countingReads(AtomicInteger reads) {
        return () -> {
            reads.incrementAndGet();
            return 0L;
        };
    }

    private static void assertIdentifierIsTaken(SimulationEngine engine, String identifier) {
        assertRejected(RejectedArgumentException.class, DUPLICATE_IDENTIFIER,
                () -> engine.registerSystem(new RecordingSimulationSystem(identifier)));
    }

}
