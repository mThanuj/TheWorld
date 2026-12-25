package com.theworld.simulation.time;

import com.theworld.config.SimulationConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SimulationCalendarTest {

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
        SimulationDateTime expected = new SimulationDateTime(year, month, day, hour, minute);

        assertEquals(expected, SimulationCalendar.fromElapsedMinutes(elapsedMinutes));
    }

    @ParameterizedTest
    @ValueSource(longs = {-1L, -60L, -1440L, -43200L, -518400L, Long.MIN_VALUE})
    void rejectsNegativeElapsedMinutes(long elapsedMinutes) {
        assertThrows(
                IllegalArgumentException.class,
                () -> SimulationCalendar.fromElapsedMinutes(elapsedMinutes)
        );
    }

    @Test
    void convertsMaximumElapsedMinutesWithoutOverflow() {
        SimulationDateTime expected = new SimulationDateTime(17_791_998_527_884L, 6, 9, 18, 7);

        assertEquals(expected, SimulationCalendar.fromElapsedMinutes(Long.MAX_VALUE));
    }

    @ParameterizedTest(name = "{1} ticks of {0} minutes -> year {2}, month {3}, day {4}, {5}:{6}")
    @CsvSource({
            "1,      59,  1,  1,  1,  0, 59",
            "15,      4,  1,  1,  1,  1,  0",
            "10,    144,  1,  1,  2,  0,  0",
            "60,    720,  1,  2,  1,  0,  0",
            "1440,  360,  2,  1,  1,  0,  0"
    })
    void convertsClockElapsedMinutesToDateTime(int minutesPerTick, int ticks, long year, int month, int day, int hour, int minute) {
        SimulationClock clock = new SimulationClock(new SimulationConfig(minutesPerTick, 1));

        for (int i = 0; i < ticks; i++) {
            clock.advance();
        }

        SimulationDateTime expected = new SimulationDateTime(year, month, day, hour, minute);

        assertEquals(expected, SimulationCalendar.fromElapsedMinutes(clock.elapsedMinutes()));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 10, 100})
    void dateTimeIsIndependentOfExecutionSpeed(int ticksPerSecond) {
        SimulationClock baseline = new SimulationClock(new SimulationConfig(10, 1));
        SimulationClock clock = new SimulationClock(new SimulationConfig(10, ticksPerSecond));

        for (int i = 0; i < 144; i++) {
            baseline.advance();
            clock.advance();
        }

        SimulationDateTime baselineDateTime = SimulationCalendar.fromElapsedMinutes(baseline.elapsedMinutes());
        SimulationDateTime dateTime = SimulationCalendar.fromElapsedMinutes(clock.elapsedMinutes());

        assertEquals(baselineDateTime, dateTime);
        assertEquals(new SimulationDateTime(1, 1, 2, 0, 0), dateTime);
    }

}
