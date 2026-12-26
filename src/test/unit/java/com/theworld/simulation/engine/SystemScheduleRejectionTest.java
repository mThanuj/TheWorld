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

class SystemScheduleRejectionTest {

    static Stream<Arguments> reasons() {
        return Stream.of(
                Arguments.of(SystemScheduleRejection.FROZEN, STATE, "System schedule is frozen"),
                Arguments.of(SystemScheduleRejection.MISSING_SYSTEM, ARGUMENT, "System must not be null"),
                Arguments.of(SystemScheduleRejection.MISSING_IDENTIFIER, ARGUMENT, "System identifier must not be null"),
                Arguments.of(SystemScheduleRejection.BLANK_IDENTIFIER, ARGUMENT, "System identifier must not be blank"),
                Arguments.of(SystemScheduleRejection.INVALID_IDENTIFIER, ARGUMENT, "Invalid system identifier"),
                Arguments.of(SystemScheduleRejection.DUPLICATE_IDENTIFIER, ARGUMENT, "Duplicate system identifier")
        );
    }

    @Test
    void declaresExactlyTheCataloguedReasons() {
        assertThat(SystemScheduleRejection.values()).containsExactlyInAnyOrderElementsOf(
                reasons().map(row -> (SystemScheduleRejection) row.get()[0]).toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reasons")
    void hasItsKindAndMessage(SystemScheduleRejection reason, RejectionKind kind, String message) {
        assertThat(reason.kind()).isEqualTo(kind);
        assertThat(reason.message()).isEqualTo(message);
    }

}
