package com.theworld.simulation.time;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class SimulationTimeComponentTest {

    @ParameterizedTest(name = "{1} ticks of {0} minutes -> year {2}, month {3}, day {4}, {5}:{6}")
    @CsvSource({
            "1,      59, 1, 1, 1, 0, 59",
            "15,      4, 1, 1, 1, 1,  0",
            "10,    144, 1, 1, 2, 0,  0",
            "10,   4320, 1, 2, 1, 0,  0",
            "60,    720, 1, 2, 1, 0,  0",
            "1440,  360, 2, 1, 1, 0,  0"
    })
    void clockTicksMapToCalendarDateTimes(int minutesPerTick, long ticks,
                                          long year, int month, int day, int hour, int minute) {
        SimulationClock clock = SimulationClocks.advancedBy(minutesPerTick, 1, ticks);

        assertThat(SimulationCalendar.fromElapsedMinutes(clock.elapsedMinutes()))
                .isEqualTo(new SimulationDateTime(year, month, day, hour, minute));
    }

    @ParameterizedTest(name = "{0} ticks per second")
    @ValueSource(ints = {1, 2, 10, 100})
    void tickRateDoesNotChangeTheSimulatedDateTime(int ticksPerSecond) {
        SimulationClock baseline = SimulationClocks.advancedBy(10, 1, 144);
        SimulationClock clock = SimulationClocks.advancedBy(10, ticksPerSecond, 144);

        assertThat(SimulationCalendar.fromElapsedMinutes(clock.elapsedMinutes()))
                .isEqualTo(SimulationCalendar.fromElapsedMinutes(baseline.elapsedMinutes()))
                .isEqualTo(new SimulationDateTime(1, 1, 2, 0, 0));
    }

}
