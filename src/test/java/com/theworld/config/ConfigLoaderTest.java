package com.theworld.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.ValueInstantiationException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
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
            "config/negative-minutes-per-tick.json, minutesPerTick must be positive",
            "config/zero-ticks-per-second.json, ticksPerSecond must be positive"
    })
    void rejectsInvalidValues(String resourcePath, String expectedMessage) {
        // Jackson wraps exceptions thrown by the record constructor; the validation failure is the cause.
        ValueInstantiationException e = assertThrows(
                ValueInstantiationException.class,
                () -> this.configLoader.loadSimulationConfig(resourcePath)
        );

        IllegalArgumentException cause = assertInstanceOf(IllegalArgumentException.class, e.getCause());
        assertEquals(expectedMessage, cause.getMessage());
    }

    @Test
    void rejectsMissingFile() {
        assertThrows(IllegalArgumentException.class,
                () -> configLoader.loadSimulationConfig("config/does-not-exist.json"));
    }

    @Test
    void rejectsTopLevelNull() {
        // Jackson maps a top-level JSON null to a null reference without invoking the record constructor.
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> configLoader.loadSimulationConfig("config/null.json"));
        assertEquals("Configuration resource contains no configuration object: config/null.json", e.getMessage());
    }

    @Test
    void rejectsMalformedJson() {
        assertThrows(JacksonException.class,
                () -> configLoader.loadSimulationConfig("config/malformed.json"));
    }
}
