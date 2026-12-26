package com.theworld.simulation.engine;

import com.theworld.config.SimulationConfig;
import com.theworld.simulation.pacing.MonotonicTimeSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class SimulationEngineComponentTest {

    private static final String NULL_SYSTEM = "System must not be null";
    private static final String NULL_IDENTIFIER = "System identifier must not be null";
    private static final String BLANK_IDENTIFIER = "System identifier must not be blank";
    private static final String INVALID_IDENTIFIER = "Invalid system identifier";
    private static final String DUPLICATE_IDENTIFIER = "Duplicate system identifier";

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

        assertThatIllegalArgumentException()
                .isThrownBy(() -> engine.registerSystem(null))
                .withMessageStartingWith(NULL_SYSTEM);

        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    @Test
    void rejectsASystemWithANullIdentifierAndStaysReady() {
        SimulationEngine engine = newEngine();

        assertThatIllegalArgumentException()
                .isThrownBy(() -> engine.registerSystem(new RecordingSimulationSystem(null)))
                .withMessageStartingWith(NULL_IDENTIFIER);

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
    void rejectsAnInvalidIdentifierNamingTheBrokenRule(String scenario, String identifier, String expectedRule) {
        SimulationEngine engine = newEngine();

        assertThatIllegalArgumentException()
                .isThrownBy(() -> engine.registerSystem(new RecordingSimulationSystem(identifier)))
                .withMessageStartingWith(expectedRule);

        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    @Test
    void rejectsRegisteringTheSameSystemTwice() {
        SimulationSystem environment = new RecordingSimulationSystem("environment");
        SimulationEngine engine = newEngine();
        engine.registerSystem(environment);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> engine.registerSystem(environment))
                .withMessageStartingWith(DUPLICATE_IDENTIFIER);

        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    @Test
    void rejectsADifferentSystemWithARegisteredIdentifier() {
        SimulationEngine engine = newEngine();
        engine.registerSystem(new RecordingSimulationSystem("environment"));
        engine.registerSystem(new RecordingSimulationSystem("human-needs"));

        assertThatIllegalArgumentException()
                .isThrownBy(() -> engine.registerSystem(new RecordingSimulationSystem("environment")))
                .withMessageStartingWith(DUPLICATE_IDENTIFIER);

        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    static Stream<Arguments> rejectedRegistrations() {
        return Stream.of(
                Arguments.of("null system", null, NULL_SYSTEM),
                Arguments.of("null identifier", new RecordingSimulationSystem(null), NULL_IDENTIFIER),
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
                                                                         String expectedRule) {
        SimulationEngine engine = newEngine();
        engine.registerSystem(new RecordingSimulationSystem("environment"));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> engine.registerSystem(rejected))
                .withMessageStartingWith(expectedRule);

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
        assertThatIllegalArgumentException()
                .isThrownBy(() -> first.registerSystem(new RecordingSimulationSystem("environment")))
                .withMessageStartingWith(DUPLICATE_IDENTIFIER);

        second.registerSystem(new RecordingSimulationSystem("environment"));

        assertIdentifierIsTaken(second, "environment");
        assertIdentifierIsTaken(second, "human-needs");
        assertThat(first.status()).isEqualTo(EngineStatus.READY);
        assertThat(second.status()).isEqualTo(EngineStatus.READY);
    }

    private static SimulationEngine newEngine() {
        return new SimulationEngine(new SimulationConfig(10, 1), () -> 0L);
    }

    private static void assertIdentifierIsTaken(SimulationEngine engine, String identifier) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> engine.registerSystem(new RecordingSimulationSystem(identifier)))
                .withMessageStartingWith(DUPLICATE_IDENTIFIER);
    }

}
