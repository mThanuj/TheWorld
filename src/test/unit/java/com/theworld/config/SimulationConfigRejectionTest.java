package com.theworld.config;

import com.theworld.validation.RejectionKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.theworld.validation.RejectionKind.ARGUMENT;
import static org.assertj.core.api.Assertions.assertThat;

class SimulationConfigRejectionTest {

    static Stream<Arguments> reasons() {
        return Stream.of(
                Arguments.of(SimulationConfigRejection.MINUTES_PER_TICK_NOT_POSITIVE, ARGUMENT, "minutesPerTick must be positive"),
                Arguments.of(SimulationConfigRejection.TICKS_PER_SECOND_NOT_POSITIVE, ARGUMENT, "ticksPerSecond must be positive")
        );
    }

    @Test
    void declaresExactlyTheCataloguedReasons() {
        assertThat(SimulationConfigRejection.values()).containsExactlyInAnyOrderElementsOf(
                reasons().map(row -> (SimulationConfigRejection) row.get()[0]).toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reasons")
    void hasItsKindAndMessage(SimulationConfigRejection reason, RejectionKind kind, String message) {
        assertThat(reason.kind()).isEqualTo(kind);
        assertThat(reason.message()).isEqualTo(message);
    }

}
