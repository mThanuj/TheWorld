package com.theworld.simulation.engine;

import com.theworld.simulation.time.SimulationDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SimulationContextTest {

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "initial context,               0,      0,      10,   1,  1,  1,  0,  0",
            "single tick,                   1,      10,     10,   1,  1,  1,  0, 10",
            "one day of ten-minute ticks,   144,    1440,   10,   1,  1,  2,  0,  0",
            "one month of ten-minute ticks, 4320,   43200,  10,   1,  2,  1,  0,  0",
            "one year of day-long ticks,    360,    518400, 1440, 2,  1,  1,  0,  0",
            "minute ticks across a year,    561669, 561669, 1,    2,  2,  1,  1,  9"
    })
    void acceptsConsistentContext(String scenario, long completedTicks, long elapsedMinutes, int minutesPerTick,
                                  long year, int month, int day, int hour, int minute) {
        SimulationDateTime dateTime = new SimulationDateTime(year, month, day, hour, minute);

        SimulationContext context = new SimulationContext(completedTicks, elapsedMinutes, minutesPerTick, dateTime);

        assertAll(
                () -> assertEquals(completedTicks, context.completedTicks()),
                () -> assertEquals(elapsedMinutes, context.elapsedMinutes()),
                () -> assertEquals(minutesPerTick, context.minutesPerTick()),
                () -> assertEquals(dateTime, context.simulationDateTime())
        );
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "negative completed ticks,                -1,                  0,   10, 1, 1, 1, 0,  0",
            "negative elapsed minutes,                0,                   -10, 10, 1, 1, 1, 0,  0",
            "zero minutes per tick,                   0,                   0,   0,  1, 1, 1, 0,  0",
            "negative minutes per tick,               0,                   0,   -10, 1, 1, 1, 0,  0",
            "elapsed minutes behind completed ticks,  2,                   10,  10, 1, 1, 1, 0, 10",
            "elapsed minutes ahead of completed ticks, 1,                  20,  10, 1, 1, 1, 0, 20",
            "elapsed minutes not a whole tick,        1,                   10,  15, 1, 1, 1, 0, 10",
            "date-time behind elapsed minutes,        1,                   10,  10, 1, 1, 1, 0,  0",
            "date-time ahead of elapsed minutes,      1,                   10,  10, 1, 1, 1, 0, 20",
            "date-time on the wrong day,              144,                 1440, 10, 1, 1, 1, 0,  0",
            "tick product overflows to zero,          4611686018427387904, 0,   4,  1, 1, 1, 0,  0"
    })
    void rejectsInvalidContext(String scenario, long completedTicks, long elapsedMinutes, int minutesPerTick,
                               long year, int month, int day, int hour, int minute) {
        SimulationDateTime dateTime = new SimulationDateTime(year, month, day, hour, minute);

        assertThrows(
                IllegalArgumentException.class,
                () -> new SimulationContext(completedTicks, elapsedMinutes, minutesPerTick, dateTime)
        );
    }

    @Test
    void rejectsNullDateTime() {
        assertThrows(IllegalArgumentException.class, () -> new SimulationContext(0, 0, 10, null));
    }

}
