package com.theworld.config;

import com.theworld.validation.RejectedArgumentException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static com.theworld.testing.Rejections.assertRejected;
import static org.assertj.core.api.Assertions.assertThat;

class SimulationConfigTest {

    @ParameterizedTest(name = "accepts {0}")
    @CsvSource({
            "smallest values, 1,          1",
            "typical values,  15,         2",
            "largest values,  2147483647, 2147483647"
    })
    void acceptsPositiveValues(String scenario, int minutesPerTick, int ticksPerSecond) {
        SimulationConfig config = new SimulationConfig(minutesPerTick, ticksPerSecond);

        assertThat(config.minutesPerTick()).isEqualTo(minutesPerTick);
        assertThat(config.ticksPerSecond()).isEqualTo(ticksPerSecond);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void rejectsNonPositiveMinutesPerTick(int minutesPerTick) {
        assertRejected(RejectedArgumentException.class, SimulationConfigRejection.MINUTES_PER_TICK_NOT_POSITIVE,
                () -> new SimulationConfig(minutesPerTick, 1));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void rejectsNonPositiveTicksPerSecond(int ticksPerSecond) {
        assertRejected(RejectedArgumentException.class, SimulationConfigRejection.TICKS_PER_SECOND_NOT_POSITIVE,
                () -> new SimulationConfig(10, ticksPerSecond));
    }

}
