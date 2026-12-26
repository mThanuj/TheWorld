package com.theworld.simulation.time;

import com.theworld.validation.RejectionKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.theworld.validation.RejectionKind.ARGUMENT;
import static org.assertj.core.api.Assertions.assertThat;

class SimulationDateTimeRejectionTest {

    static Stream<Arguments> reasons() {
        return Stream.of(
                Arguments.of(SimulationDateTimeRejection.YEAR_NOT_POSITIVE, ARGUMENT, "Year must be greater than 0"),
                Arguments.of(SimulationDateTimeRejection.MONTH_OUT_OF_RANGE, ARGUMENT, "Months should be between 1 and 12"),
                Arguments.of(SimulationDateTimeRejection.DAY_OUT_OF_RANGE, ARGUMENT, "Days should be between 1 and 30"),
                Arguments.of(SimulationDateTimeRejection.HOUR_OUT_OF_RANGE, ARGUMENT, "Hour should be between 0 and 23"),
                Arguments.of(SimulationDateTimeRejection.MINUTE_OUT_OF_RANGE, ARGUMENT, "Minute should be between 0 and 59")
        );
    }

    @Test
    void declaresExactlyTheCataloguedReasons() {
        assertThat(SimulationDateTimeRejection.values()).containsExactlyInAnyOrderElementsOf(
                reasons().map(row -> (SimulationDateTimeRejection) row.get()[0]).toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reasons")
    void hasItsKindAndMessage(SimulationDateTimeRejection reason, RejectionKind kind, String message) {
        assertThat(reason.kind()).isEqualTo(kind);
        assertThat(reason.message()).isEqualTo(message);
    }

}
