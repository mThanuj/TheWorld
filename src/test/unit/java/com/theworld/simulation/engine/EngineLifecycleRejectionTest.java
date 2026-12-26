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

class EngineLifecycleRejectionTest {

    static Stream<Arguments> reasons() {
        return Stream.of(
                Arguments.of(EngineLifecycleRejection.CANNOT_START, STATE, "Cannot start from"),
                Arguments.of(EngineLifecycleRejection.CANNOT_PAUSE, STATE, "Cannot pause from"),
                Arguments.of(EngineLifecycleRejection.CANNOT_RESUME, STATE, "Cannot resume from"),
                Arguments.of(EngineLifecycleRejection.INVALID_TRANSITION, STATE, "Cannot transition from"),
                Arguments.of(EngineLifecycleRejection.MISSING_TARGET_STATUS, ARGUMENT, "Target engine status cannot be null")
        );
    }

    @Test
    void declaresExactlyTheCataloguedReasons() {
        assertThat(EngineLifecycleRejection.values()).containsExactlyInAnyOrderElementsOf(
                reasons().map(row -> (EngineLifecycleRejection) row.get()[0]).toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reasons")
    void hasItsKindAndMessage(EngineLifecycleRejection reason, RejectionKind kind, String message) {
        assertThat(reason.kind()).isEqualTo(kind);
        assertThat(reason.message()).isEqualTo(message);
    }

}
