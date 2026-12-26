package com.theworld.config;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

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
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new SimulationConfig(minutesPerTick, 1))
                .withMessage("minutesPerTick must be positive");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void rejectsNonPositiveTicksPerSecond(int ticksPerSecond) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new SimulationConfig(10, ticksPerSecond))
                .withMessage("ticksPerSecond must be positive");
    }

}
