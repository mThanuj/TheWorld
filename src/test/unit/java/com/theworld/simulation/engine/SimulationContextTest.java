package com.theworld.simulation.engine;

import com.theworld.simulation.time.SimulationDateTime;
import com.theworld.validation.RejectedArgumentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.theworld.testing.Rejections.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;

class SimulationContextTest {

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

        assertThat(context.completedTicks()).isEqualTo(completedTicks);
        assertThat(context.elapsedMinutes()).isEqualTo(elapsedMinutes);
        assertThat(context.minutesPerTick()).isEqualTo(minutesPerTick);
        assertThat(context.simulationDateTime()).isEqualTo(dateTime);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "negative completed ticks,                 -1,                  0,    10,  1, 1, 1, 0,  0, NEGATIVE_COMPLETED_TICKS",
            "negative elapsed minutes,                 0,                   -10,  10,  1, 1, 1, 0,  0, NEGATIVE_ELAPSED_MINUTES",
            "zero minutes per tick,                    0,                   0,    0,   1, 1, 1, 0,  0, MINUTES_PER_TICK_NOT_POSITIVE",
            "negative minutes per tick,                0,                   0,    -10, 1, 1, 1, 0,  0, MINUTES_PER_TICK_NOT_POSITIVE",
            "elapsed minutes behind completed ticks,   2,                   10,   10,  1, 1, 1, 0, 10, ELAPSED_MINUTES_MISMATCH",
            "elapsed minutes ahead of completed ticks, 1,                   20,   10,  1, 1, 1, 0, 20, ELAPSED_MINUTES_MISMATCH",
            "elapsed minutes not a whole tick,         1,                   10,   15,  1, 1, 1, 0, 10, ELAPSED_MINUTES_MISMATCH",
            "tick product overflows to zero,           4611686018427387904, 0,    4,   1, 1, 1, 0,  0, ELAPSED_MINUTES_MISMATCH",
            "date-time behind elapsed minutes,         1,                   10,   10,  1, 1, 1, 0,  0, DATE_TIME_MISMATCH",
            "date-time ahead of elapsed minutes,       1,                   10,   10,  1, 1, 1, 0, 20, DATE_TIME_MISMATCH",
            "date-time on the wrong day,               144,                 1440, 10,  1, 1, 1, 0,  0, DATE_TIME_MISMATCH"
    })
    void rejectsInvalidContextNamingTheBrokenRule(String scenario, long completedTicks, long elapsedMinutes,
                                                  int minutesPerTick, long year, int month, int day, int hour,
                                                  int minute, SimulationContextRejection expectedReason) {
        SimulationDateTime dateTime = new SimulationDateTime(year, month, day, hour, minute);

        assertRejected(RejectedArgumentException.class, expectedReason,
                () -> new SimulationContext(completedTicks, elapsedMinutes, minutesPerTick, dateTime));
    }

    @Test
    void rejectsNullDateTime() {
        assertRejected(RejectedArgumentException.class, SimulationContextRejection.MISSING_DATE_TIME,
                () -> new SimulationContext(0, 0, 10, null));
    }

}
