package com.theworld.simulation.engine;

import com.theworld.simulation.time.SimulationDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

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
            "negative completed ticks,                 -1,                  0,    10,  1, 1, 1, 0,  0, completedTicks must not be negative",
            "negative elapsed minutes,                 0,                   -10,  10,  1, 1, 1, 0,  0, elapsedMinutes must not be negative",
            "zero minutes per tick,                    0,                   0,    0,   1, 1, 1, 0,  0, minutesPerTick must be positive",
            "negative minutes per tick,                0,                   0,    -10, 1, 1, 1, 0,  0, minutesPerTick must be positive",
            "elapsed minutes behind completed ticks,   2,                   10,   10,  1, 1, 1, 0, 10, elapsedMinutes must equal completedTicks * minutesPerTick",
            "elapsed minutes ahead of completed ticks, 1,                   20,   10,  1, 1, 1, 0, 20, elapsedMinutes must equal completedTicks * minutesPerTick",
            "elapsed minutes not a whole tick,         1,                   10,   15,  1, 1, 1, 0, 10, elapsedMinutes must equal completedTicks * minutesPerTick",
            "tick product overflows to zero,           4611686018427387904, 0,    4,   1, 1, 1, 0,  0, elapsedMinutes must equal completedTicks * minutesPerTick",
            "date-time behind elapsed minutes,         1,                   10,   10,  1, 1, 1, 0,  0, simulationDateTime must be",
            "date-time ahead of elapsed minutes,       1,                   10,   10,  1, 1, 1, 0, 20, simulationDateTime must be",
            "date-time on the wrong day,               144,                 1440, 10,  1, 1, 1, 0,  0, simulationDateTime must be"
    })
    void rejectsInvalidContextNamingTheBrokenRule(String scenario, long completedTicks, long elapsedMinutes,
                                                  int minutesPerTick, long year, int month, int day, int hour,
                                                  int minute, String expectedRule) {
        SimulationDateTime dateTime = new SimulationDateTime(year, month, day, hour, minute);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new SimulationContext(completedTicks, elapsedMinutes, minutesPerTick, dateTime))
                .withMessageStartingWith(expectedRule);
    }

    @Test
    void rejectsNullDateTime() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new SimulationContext(0, 0, 10, null))
                .withMessageStartingWith("simulationDateTime must not be null");
    }

}
