package com.theworld.simulation.time;

import com.theworld.validation.RejectedArgumentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.theworld.testing.Rejections.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;

class SimulationDateTimeTest {

    @ParameterizedTest(name = "accepts {0}")
    @CsvSource({
            "initial date,               1,                   1,  1,  0,  0",
            "maximum month,              1,                   12, 1,  0,  0",
            "day 30 of month 2,          1,                   2,  30, 0,  0",
            "last minute of a day,       1,                   1,  1,  23, 59",
            "largest representable date, 9223372036854775807, 12, 30, 23, 59"
    })
    void acceptsValidDateTime(String scenario, long year, int month, int day, int hour, int minute) {
        SimulationDateTime dateTime = new SimulationDateTime(year, month, day, hour, minute);

        assertThat(dateTime.year()).isEqualTo(year);
        assertThat(dateTime.month()).isEqualTo(month);
        assertThat(dateTime.day()).isEqualTo(day);
        assertThat(dateTime.hour()).isEqualTo(hour);
        assertThat(dateTime.minute()).isEqualTo(minute);
    }

    @ParameterizedTest(name = "rejects {0}")
    @CsvSource({
            "year 0,         0,  1,  1,  0,  0, YEAR_NOT_POSITIVE",
            "negative year, -1,  1,  1,  0,  0, YEAR_NOT_POSITIVE",
            "month 0,        1,  0,  1,  0,  0, MONTH_OUT_OF_RANGE",
            "month 13,       1, 13,  1,  0,  0, MONTH_OUT_OF_RANGE",
            "day 0,          1,  1,  0,  0,  0, DAY_OUT_OF_RANGE",
            "day 31,         1,  1, 31,  0,  0, DAY_OUT_OF_RANGE",
            "hour -1,        1,  1,  1, -1,  0, HOUR_OUT_OF_RANGE",
            "hour 24,        1,  1,  1, 24,  0, HOUR_OUT_OF_RANGE",
            "minute -1,      1,  1,  1,  0, -1, MINUTE_OUT_OF_RANGE",
            "minute 60,      1,  1,  1,  0, 60, MINUTE_OUT_OF_RANGE"
    })
    void rejectsOutOfRangeComponent(String scenario, long year, int month, int day, int hour, int minute,
                                    SimulationDateTimeRejection expectedReason) {
        assertRejected(RejectedArgumentException.class, expectedReason,
                () -> new SimulationDateTime(year, month, day, hour, minute));
    }

    @Test
    void equalComponentsMakeEqualValues() {
        SimulationDateTime first = new SimulationDateTime(2, 2, 1, 1, 9);
        SimulationDateTime second = new SimulationDateTime(2, 2, 1, 1, 9);

        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }

}
