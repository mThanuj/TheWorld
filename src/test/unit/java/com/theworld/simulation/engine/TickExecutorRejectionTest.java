package com.theworld.simulation.engine;

import com.theworld.validation.RejectionKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.theworld.validation.RejectionKind.ARGUMENT;
import static com.theworld.validation.RejectionKind.STATE;
import static org.assertj.core.api.Assertions.assertThat;

class TickExecutorRejectionTest {

    static Stream<Arguments> reasons() {
        return Stream.of(
                Arguments.of(TickExecutorRejection.NOT_RUNNING, STATE, "Cannot execute tick from"),
                Arguments.of(TickExecutorRejection.SCHEDULE_NOT_FROZEN, STATE, "System schedule must be frozen"),
                Arguments.of(TickExecutorRejection.MISSING_CLOCK, ARGUMENT, "Simulation clock must not be null"),
                Arguments.of(TickExecutorRejection.MISSING_LIFECYCLE, ARGUMENT, "Engine lifecycle must not be null"),
                Arguments.of(TickExecutorRejection.MISSING_SCHEDULE, ARGUMENT, "System schedule must not be null")
        );
    }

    @Test
    void declaresExactlyTheCataloguedReasons() {
        assertThat(TickExecutorRejection.values()).containsExactlyInAnyOrderElementsOf(
                reasons().map(row -> (TickExecutorRejection) row.get()[0]).toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reasons")
    void hasItsKindAndMessage(TickExecutorRejection reason, RejectionKind kind, String message) {
        assertThat(reason.kind()).isEqualTo(kind);
        assertThat(reason.message()).isEqualTo(message);
    }

}
