package com.theworld.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import tools.jackson.core.JacksonException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ConfigLoaderTest {

    ConfigLoader configLoader = new ConfigLoader();

    @Test
    void loadsDefaultConfig() throws IOException {
        assertEquals(new SimulationConfig(10, 1), this.configLoader.loadSimulationConfig());
    }

    @Test
    void loadsGivenConfig() throws IOException {
        assertEquals(new SimulationConfig(15, 2), this.configLoader.loadSimulationConfig("config/valid.json"));
    }

    @ParameterizedTest
    @CsvSource({
            "config/negative-minutes-per-tick.json, Tick duration is negative",
            "config/zero-ticks-per-second.json, Ticks per second is 0"
    })
    void rejectsInvalidValues(String resourcePath, String expectedMessage) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> this.configLoader.loadSimulationConfig(resourcePath));

        assertEquals(expectedMessage, e.getMessage());
    }

    @Test
    void rejectsMissingFile() {
        assertThrows(IllegalArgumentException.class,
                () -> configLoader.loadSimulationConfig("config/does-not-exist.json"));
    }

    @Test
    void rejectsMalformedJson() {
        assertThrows(JacksonException.class,
                () -> configLoader.loadSimulationConfig("config/malformed.json"));
    }
}
