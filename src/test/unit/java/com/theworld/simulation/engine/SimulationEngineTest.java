package com.theworld.simulation.engine;

import com.theworld.config.SimulationConfig;
import com.theworld.simulation.pacing.MonotonicTimeSource;
import com.theworld.simulation.pacing.TickPacerRejection;
import com.theworld.simulation.time.SimulationClockRejection;
import com.theworld.validation.RejectedArgumentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static com.theworld.testing.Rejections.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class SimulationEngineTest {

    private static final SimulationConfig DEFAULT_CONFIG = new SimulationConfig(10, 1);

    static Stream<Arguments> validConfigurations() {
        return Stream.of(
                Arguments.of("default configuration", new SimulationConfig(10, 1)),
                Arguments.of("smallest values", new SimulationConfig(1, 1)),
                Arguments.of("one day per tick", new SimulationConfig(1_440, 1)),
                Arguments.of("one billion ticks per second", new SimulationConfig(10, 1_000_000_000)),
                Arguments.of("largest values", new SimulationConfig(Integer.MAX_VALUE, Integer.MAX_VALUE))
        );
    }

    @Test
    void rejectsAMissingConfiguration() {
        assertRejected(RejectedArgumentException.class, SimulationClockRejection.MISSING_CONFIG,
                () -> new SimulationEngine(null, () -> 0L));
    }

    @Test
    void rejectsAMissingTimeSource() {
        assertRejected(RejectedArgumentException.class, TickPacerRejection.MISSING_TIME_SOURCE,
                () -> new SimulationEngine(DEFAULT_CONFIG, null));
    }

    @Test
    void rejectingAMissingConfigurationDoesNotReadTheTimeSource() {
        AtomicInteger reads = new AtomicInteger();
        MonotonicTimeSource source = countingReads(reads);

        assertRejected(RejectedArgumentException.class, SimulationClockRejection.MISSING_CONFIG,
                () -> new SimulationEngine(null, source));

        assertThat(reads).hasValue(0);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validConfigurations")
    void startsReadyWithAValidConfiguration(String scenario, SimulationConfig config) {
        SimulationEngine engine = new SimulationEngine(config, () -> 0L);

        EngineStatus status = engine.status();

        assertThat(status).isEqualTo(EngineStatus.READY);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validConfigurations")
    void doesNotReadTheTimeSourceWhenConstructed(String scenario, SimulationConfig config) {
        AtomicInteger reads = new AtomicInteger();
        MonotonicTimeSource source = countingReads(reads);

        new SimulationEngine(config, source);

        assertThat(reads).hasValue(0);
    }

    @Test
    void repeatedStatusReadsReturnTheSameStatus() {
        SimulationEngine engine = new SimulationEngine(DEFAULT_CONFIG, () -> 0L);

        List<EngineStatus> statuses = List.of(engine.status(), engine.status(), engine.status());

        assertThat(statuses).containsExactly(EngineStatus.READY, EngineStatus.READY, EngineStatus.READY);
    }

    @Test
    void readingTheStatusLeavesRegistrationOpen() {
        SimulationEngine engine = new SimulationEngine(DEFAULT_CONFIG, () -> 0L);
        engine.status();
        engine.status();

        assertThatCode(() -> engine.registerSystem(new RecordingSimulationSystem("environment")))
                .doesNotThrowAnyException();

        assertThat(engine.status()).isEqualTo(EngineStatus.READY);
    }

    private static MonotonicTimeSource countingReads(AtomicInteger reads) {
        return () -> {
            reads.incrementAndGet();
            return 0L;
        };
    }

}
