package com.theworld.simulation.engine;

import com.theworld.config.SimulationConfig;
import com.theworld.simulation.pacing.MonotonicTimeSource;
import com.theworld.testing.PropertyCheck;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static com.theworld.testing.PropertyCheck.forAll;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class SimulationEnginePropertyTest {

    private static final String NULL_SYSTEM = "System must not be null";
    private static final String NULL_IDENTIFIER = "System identifier must not be null";
    private static final String BLANK_IDENTIFIER = "System identifier must not be blank";
    private static final String INVALID_IDENTIFIER = "Invalid system identifier";
    private static final String DUPLICATE_IDENTIFIER = "Duplicate system identifier";

    private static final String FIRST_CHARACTERS = "abc";
    private static final String LATER_CHARACTERS = "ab1";
    private static final String SEGMENT_CHARACTERS = "a1";
    private static final String DIGITS = "0123456789";
    private static final String IDENTIFIER_OUTSIDE_THE_POOL = "unpooled-system";
    private static final List<String> WHITESPACE = List.of(" ", "\t", "\n");
    private static final List<Kind> REJECTED_KINDS = List.of(
            Kind.NULL_SYSTEM,
            Kind.NULL_IDENTIFIER,
            Kind.BLANK,
            Kind.UPPERCASE_LETTER,
            Kind.UNDERSCORE,
            Kind.WHITESPACE_INSIDE_OR_AROUND,
            Kind.LEADING_HYPHEN,
            Kind.TRAILING_HYPHEN,
            Kind.CONSECUTIVE_HYPHENS,
            Kind.LEADING_DIGIT
    );

    @Test
    void everyValidConfigurationGivesAReadyEngineWithoutReadingTheTimeSource() {
        forAll(SimulationEnginePropertyTest::configuration, config -> {
            AtomicInteger reads = new AtomicInteger();
            MonotonicTimeSource source = countingReads(reads);

            SimulationEngine engine = new SimulationEngine(config, source);

            assertThat(engine.status()).isEqualTo(EngineStatus.READY);
            assertThat(reads).hasValue(0);
        });
    }

    @Test
    void everyRegistrationFollowsTheScheduleRulesWithoutRunningASystem() {
        forAll(samples -> new RegistrationRun(configuration(samples), samples.listOf(30, () -> candidate(samples))),
                run -> {
                    SimulationEngine engine = new SimulationEngine(run.config(), () -> 0L);
                    Set<String> registered = new LinkedHashSet<>();
                    List<RecordingSimulationSystem> created = new ArrayList<>();

                    for (Candidate candidate : run.candidates()) {
                        registerAndCheck(engine, registered, created, candidate);
                    }

                    for (String identifier : registered) {
                        assertThatIllegalArgumentException()
                                .isThrownBy(() -> engine.registerSystem(new RecordingSimulationSystem(identifier)))
                                .withMessageStartingWith(DUPLICATE_IDENTIFIER);
                    }
                    assertThatCode(() -> engine.registerSystem(
                            new RecordingSimulationSystem(IDENTIFIER_OUTSIDE_THE_POOL))).doesNotThrowAnyException();
                    assertThat(engine.status()).isEqualTo(EngineStatus.READY);
                    assertThat(created).allSatisfy(system -> assertThat(system.receivedContexts()).isEmpty());
                });
    }

    @Test
    void separateEnginesKeepIndependentRegistrations() {
        forAll(SimulationEnginePropertyTest::isolationRun, run -> {
            MonotonicTimeSource sharedSource = () -> 0L;
            List<SimulationEngine> engines = new ArrayList<>();
            List<Set<String>> registeredByEngine = new ArrayList<>();
            List<RecordingSimulationSystem> created = new ArrayList<>();
            for (SimulationConfig config : run.configs()) {
                engines.add(new SimulationEngine(config, sharedSource));
                registeredByEngine.add(new LinkedHashSet<>());
            }

            for (EngineRegistration registration : run.registrations()) {
                registerAndCheck(engines.get(registration.engine()), registeredByEngine.get(registration.engine()),
                        created, registration.candidate());
            }

            Set<String> registeredAnywhere = new LinkedHashSet<>();
            registeredByEngine.forEach(registeredAnywhere::addAll);
            for (int index = 0; index < engines.size(); index++) {
                SimulationEngine engine = engines.get(index);
                Set<String> registered = registeredByEngine.get(index);

                for (String identifier : registeredAnywhere) {
                    if (registered.contains(identifier)) {
                        assertThatIllegalArgumentException()
                                .isThrownBy(() -> engine.registerSystem(new RecordingSimulationSystem(identifier)))
                                .withMessageStartingWith(DUPLICATE_IDENTIFIER);
                    } else {
                        assertThatCode(() -> engine.registerSystem(new RecordingSimulationSystem(identifier)))
                                .doesNotThrowAnyException();
                    }
                }

                assertThat(engine.status()).isEqualTo(EngineStatus.READY);
            }
            assertThat(created).allSatisfy(system -> assertThat(system.receivedContexts()).isEmpty());
        });
    }

    private static void registerAndCheck(SimulationEngine engine, Set<String> registered,
                                         List<RecordingSimulationSystem> created, Candidate candidate) {
        SimulationSystem system = systemFor(candidate, created);
        Optional<String> expectedRejection = expectedRejection(candidate, registered);

        if (expectedRejection.isPresent()) {
            assertThatIllegalArgumentException()
                    .isThrownBy(() -> engine.registerSystem(system))
                    .withMessageStartingWith(expectedRejection.get());
        } else {
            assertThatCode(() -> engine.registerSystem(system)).doesNotThrowAnyException();
            registered.add(candidate.identifier());
        }

        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    private static SimulationSystem systemFor(Candidate candidate, List<RecordingSimulationSystem> created) {
        if (candidate.kind() == Kind.NULL_SYSTEM) {
            return null;
        }

        RecordingSimulationSystem system = new RecordingSimulationSystem(candidate.identifier());
        created.add(system);

        return system;
    }

    private static Optional<String> expectedRejection(Candidate candidate, Set<String> registered) {
        return switch (candidate.kind()) {
            case POOLED -> registered.contains(candidate.identifier())
                    ? Optional.of(DUPLICATE_IDENTIFIER)
                    : Optional.empty();
            case NULL_SYSTEM -> Optional.of(NULL_SYSTEM);
            case NULL_IDENTIFIER -> Optional.of(NULL_IDENTIFIER);
            case BLANK -> Optional.of(BLANK_IDENTIFIER);
            case UPPERCASE_LETTER, UNDERSCORE, WHITESPACE_INSIDE_OR_AROUND, LEADING_HYPHEN, TRAILING_HYPHEN,
                 CONSECUTIVE_HYPHENS, LEADING_DIGIT -> Optional.of(INVALID_IDENTIFIER);
        };
    }

    private static SimulationConfig configuration(PropertyCheck samples) {
        return new SimulationConfig(samples.intBetween(1, Integer.MAX_VALUE), samples.intBetween(1, Integer.MAX_VALUE));
    }

    private static IsolationRun isolationRun(PropertyCheck samples) {
        int engineCount = samples.intBetween(2, 4);
        List<SimulationConfig> configs = new ArrayList<>(engineCount);

        for (int index = 0; index < engineCount; index++) {
            configs.add(configuration(samples));
        }

        List<EngineRegistration> registrations = samples.listOf(40,
                () -> new EngineRegistration(samples.intBetween(0, engineCount - 1), candidate(samples)));

        return new IsolationRun(List.copyOf(configs), registrations);
    }

    private static Candidate candidate(PropertyCheck samples) {
        if (samples.nextBoolean()) {
            return new Candidate(Kind.POOLED, pooledIdentifier(samples));
        }

        Kind kind = samples.oneOf(REJECTED_KINDS);

        return new Candidate(kind, rejectedIdentifier(samples, kind));
    }

    private static String pooledIdentifier(PropertyCheck samples) {
        StringBuilder identifier = new StringBuilder();
        identifier.append(characterFrom(samples, FIRST_CHARACTERS));

        if (samples.nextBoolean()) {
            identifier.append(characterFrom(samples, LATER_CHARACTERS));
        }

        if (samples.nextBoolean()) {
            identifier.append('-').append(characterFrom(samples, SEGMENT_CHARACTERS));
        }

        return identifier.toString();
    }

    private static String rejectedIdentifier(PropertyCheck samples, Kind kind) {
        String valid = pooledIdentifier(samples);

        return switch (kind) {
            case POOLED -> valid;
            case NULL_SYSTEM, NULL_IDENTIFIER -> null;
            case BLANK -> String.join("", samples.listOf(3, () -> samples.oneOf(WHITESPACE)));
            case UPPERCASE_LETTER -> Character.toUpperCase(valid.charAt(0)) + valid.substring(1);
            case UNDERSCORE -> insertAnywhere(samples, valid, "_");
            case WHITESPACE_INSIDE_OR_AROUND -> insertAnywhere(samples, valid, samples.oneOf(WHITESPACE));
            case LEADING_HYPHEN -> "-" + valid;
            case TRAILING_HYPHEN -> valid + "-";
            case CONSECUTIVE_HYPHENS -> insertAnywhere(samples, valid, "--");
            case LEADING_DIGIT -> characterFrom(samples, DIGITS) + valid;
        };
    }

    private static String insertAnywhere(PropertyCheck samples, String identifier, String insertion) {
        int position = samples.intBetween(0, identifier.length());

        return identifier.substring(0, position) + insertion + identifier.substring(position);
    }

    private static char characterFrom(PropertyCheck samples, String alphabet) {
        return alphabet.charAt(samples.intBetween(0, alphabet.length() - 1));
    }

    private static MonotonicTimeSource countingReads(AtomicInteger reads) {
        return () -> {
            reads.incrementAndGet();
            return 0L;
        };
    }

    private enum Kind {
        POOLED,
        NULL_SYSTEM,
        NULL_IDENTIFIER,
        BLANK,
        UPPERCASE_LETTER,
        UNDERSCORE,
        WHITESPACE_INSIDE_OR_AROUND,
        LEADING_HYPHEN,
        TRAILING_HYPHEN,
        CONSECUTIVE_HYPHENS,
        LEADING_DIGIT
    }

    private record Candidate(Kind kind, String identifier) {
    }

    private record RegistrationRun(SimulationConfig config, List<Candidate> candidates) {
    }

    private record EngineRegistration(int engine, Candidate candidate) {
    }

    private record IsolationRun(List<SimulationConfig> configs, List<EngineRegistration> registrations) {
    }

}
