package com.theworld.simulation.time;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SimulationDateTimeTest {

    @ParameterizedTest(name = "accepts {0}")
    @CsvSource({
            "initial date,        1,  1,  1, 0, 0",
            "maximum month,       1, 12,  1, 0, 0",
            "day 30 of month 2,   1,  2, 30, 0, 0"
    })
    void acceptsValidDateTime(String scenario, long year, int month, int day, int hour, int minute) {
        SimulationDateTime dateTime = new SimulationDateTime(year, month, day, hour, minute);

        assertAll(
                () -> assertEquals(year, dateTime.year()),
                () -> assertEquals(month, dateTime.month()),
                () -> assertEquals(day, dateTime.day()),
                () -> assertEquals(hour, dateTime.hour()),
                () -> assertEquals(minute, dateTime.minute())
        );
    }

    @ParameterizedTest(name = "rejects {0}")
    @CsvSource({
            "year 0,         0,  1,  1,  0,  0",
            "negative year, -1,  1,  1,  0,  0",
            "month 0,        1,  0,  1,  0,  0",
            "month 13,       1, 13,  1,  0,  0",
            "day 0,          1,  1,  0,  0,  0",
            "day 31,         1,  1, 31,  0,  0",
            "hour -1,        1,  1,  1, -1,  0",
            "hour 24,        1,  1,  1, 24,  0",
            "minute -1,      1,  1,  1,  0, -1",
            "minute 60,      1,  1,  1,  0, 60"
    })
    void rejectsOutOfRangeComponent(String scenario, long year, int month, int day, int hour, int minute) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SimulationDateTime(year, month, day, hour, minute)
        );
    }

    @Test
    void equalDateTimeValuesAreEqualRecords() {
        SimulationDateTime first = new SimulationDateTime(2, 2, 1, 1, 9);
        SimulationDateTime second = new SimulationDateTime(2, 2, 1, 1, 9);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

}
