package com.theworld.simulation.time;

import com.theworld.validation.RejectionKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.theworld.validation.RejectionKind.ARGUMENT;
import static org.assertj.core.api.Assertions.assertThat;

class SimulationCalendarRejectionTest {

    static Stream<Arguments> reasons() {
        return Stream.of(
                Arguments.of(SimulationCalendarRejection.NEGATIVE_ELAPSED_MINUTES, ARGUMENT, "Elapsed minutes must be non-negative")
        );
    }

    @Test
    void declaresExactlyTheCataloguedReasons() {
        assertThat(SimulationCalendarRejection.values()).containsExactlyInAnyOrderElementsOf(
                reasons().map(row -> (SimulationCalendarRejection) row.get()[0]).toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reasons")
    void hasItsKindAndMessage(SimulationCalendarRejection reason, RejectionKind kind, String message) {
        assertThat(reason.kind()).isEqualTo(kind);
        assertThat(reason.message()).isEqualTo(message);
    }

}
