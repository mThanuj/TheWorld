package com.theworld.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SimulationConfigTest {

    @Test
    void acceptsPositiveValues() {
        SimulationConfig config = new SimulationConfig(15, 2);

        assertEquals(15, config.minutesPerTick());
        assertEquals(2, config.ticksPerSecond());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveMinutesPerTick(int minutesPerTick) {
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> new SimulationConfig(minutesPerTick, 1)
        );

        assertEquals("minutesPerTick must be positive", e.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveTicksPerSecond(int ticksPerSecond) {
        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> new SimulationConfig(10, ticksPerSecond)
        );

        assertEquals("ticksPerSecond must be positive", e.getMessage());
    }
}
