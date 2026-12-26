package com.theworld.simulation.engine;

import com.theworld.validation.RejectionKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.theworld.validation.RejectionKind.ARGUMENT;
import static org.assertj.core.api.Assertions.assertThat;

class SimulationContextRejectionTest {

    static Stream<Arguments> reasons() {
        return Stream.of(
                Arguments.of(SimulationContextRejection.NEGATIVE_COMPLETED_TICKS, ARGUMENT, "completedTicks must not be negative"),
                Arguments.of(SimulationContextRejection.NEGATIVE_ELAPSED_MINUTES, ARGUMENT, "elapsedMinutes must not be negative"),
                Arguments.of(SimulationContextRejection.MINUTES_PER_TICK_NOT_POSITIVE, ARGUMENT, "minutesPerTick must be positive"),
                Arguments.of(SimulationContextRejection.MISSING_DATE_TIME, ARGUMENT, "simulationDateTime must not be null"),
                Arguments.of(SimulationContextRejection.ELAPSED_MINUTES_MISMATCH, ARGUMENT, "elapsedMinutes must equal completedTicks * minutesPerTick"),
                Arguments.of(SimulationContextRejection.DATE_TIME_MISMATCH, ARGUMENT, "simulationDateTime must be")
        );
    }

    @Test
    void declaresExactlyTheCataloguedReasons() {
        assertThat(SimulationContextRejection.values()).containsExactlyInAnyOrderElementsOf(
                reasons().map(row -> (SimulationContextRejection) row.get()[0]).toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reasons")
    void hasItsKindAndMessage(SimulationContextRejection reason, RejectionKind kind, String message) {
        assertThat(reason.kind()).isEqualTo(kind);
        assertThat(reason.message()).isEqualTo(message);
    }

}
