package com.theworld.simulation.time;

import com.theworld.validation.RejectionKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.theworld.validation.RejectionKind.ARGUMENT;
import static org.assertj.core.api.Assertions.assertThat;

class SimulationClockRejectionTest {

    static Stream<Arguments> reasons() {
        return Stream.of(
                Arguments.of(SimulationClockRejection.MISSING_CONFIG, ARGUMENT, "Simulation config must not be null"),
                Arguments.of(SimulationClockRejection.NEGATIVE_COMPLETED_TICKS, ARGUMENT, "completedTicks must not be negative")
        );
    }

    @Test
    void declaresExactlyTheCataloguedReasons() {
        assertThat(SimulationClockRejection.values()).containsExactlyInAnyOrderElementsOf(
                reasons().map(row -> (SimulationClockRejection) row.get()[0]).toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reasons")
    void hasItsKindAndMessage(SimulationClockRejection reason, RejectionKind kind, String message) {
        assertThat(reason.kind()).isEqualTo(kind);
        assertThat(reason.message()).isEqualTo(message);
    }

}
