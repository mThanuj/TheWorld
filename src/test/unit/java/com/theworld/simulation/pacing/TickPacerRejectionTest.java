package com.theworld.simulation.pacing;

import com.theworld.validation.RejectionKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.theworld.validation.RejectionKind.ARGUMENT;
import static com.theworld.validation.RejectionKind.STATE;
import static org.assertj.core.api.Assertions.assertThat;

class TickPacerRejectionTest {

    static Stream<Arguments> reasons() {
        return Stream.of(
                Arguments.of(TickPacerRejection.TICKS_PER_SECOND_NOT_POSITIVE, ARGUMENT, "Ticks per second must be positive"),
                Arguments.of(TickPacerRejection.MISSING_TIME_SOURCE, ARGUMENT, "Monotonic time source must not be null"),
                Arguments.of(TickPacerRejection.TICK_IN_PROGRESS, STATE, "Tick already in progress"),
                Arguments.of(TickPacerRejection.TICK_NOT_DUE, STATE, "Next tick is not due"),
                Arguments.of(TickPacerRejection.NO_TICK_IN_PROGRESS, STATE, "No tick in progress")
        );
    }

    @Test
    void declaresExactlyTheCataloguedReasons() {
        assertThat(TickPacerRejection.values()).containsExactlyInAnyOrderElementsOf(
                reasons().map(row -> (TickPacerRejection) row.get()[0]).toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reasons")
    void hasItsKindAndMessage(TickPacerRejection reason, RejectionKind kind, String message) {
        assertThat(reason.kind()).isEqualTo(kind);
        assertThat(reason.message()).isEqualTo(message);
    }

}
