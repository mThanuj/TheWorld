package com.theworld.simulation.time;

import com.theworld.validation.RejectedArgumentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static com.theworld.testing.Rejections.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;

class SimulationCalendarTest {

    @ParameterizedTest(name = "{0} elapsed minutes -> year {1}, month {2}, day {3}, {4}:{5}")
    @CsvSource({
            "0,         1,    1,  1,  0,  0",
            "1,         1,    1,  1,  0,  1",
            "59,        1,    1,  1,  0, 59",
            "60,        1,    1,  1,  1,  0",
            "1439,      1,    1,  1, 23, 59",
            "1440,      1,    1,  2,  0,  0",
            "43199,     1,    1, 30, 23, 59",
            "43200,     1,    2,  1,  0,  0",
            "518399,    1,   12, 30, 23, 59",
            "518400,    2,    1,  1,  0,  0",
            "561669,    2,    2,  1,  1,  9",
            "51840000,  101,  1,  1,  0,  0"
    })
    void convertsElapsedMinutesToDateTime(long elapsedMinutes, long year, int month, int day, int hour, int minute) {
        assertThat(SimulationCalendar.fromElapsedMinutes(elapsedMinutes))
                .isEqualTo(new SimulationDateTime(year, month, day, hour, minute));
    }

    @ParameterizedTest
    @ValueSource(longs = {-1L, -60L, -1440L, -43200L, -518400L, Long.MIN_VALUE})
    void rejectsNegativeElapsedMinutes(long elapsedMinutes) {
        assertRejected(RejectedArgumentException.class, SimulationCalendarRejection.NEGATIVE_ELAPSED_MINUTES,
                () -> SimulationCalendar.fromElapsedMinutes(elapsedMinutes));
    }

    @Test
    void convertsMaximumElapsedMinutesWithoutOverflow() {
        assertThat(SimulationCalendar.fromElapsedMinutes(Long.MAX_VALUE))
                .isEqualTo(new SimulationDateTime(17_791_998_527_884L, 6, 9, 18, 7));
    }

}
