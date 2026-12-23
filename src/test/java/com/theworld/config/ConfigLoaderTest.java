package com.theworld.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.MismatchedInputException;
import tools.jackson.databind.exc.UnrecognizedPropertyException;
import tools.jackson.databind.exc.ValueInstantiationException;

import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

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
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> configLoader.loadSimulationConfig("config/null.json"));
        assertEquals("Configuration resource contains no configuration object: config/null.json", e.getMessage());
    }

    @Test
    void rejectsMalformedJson() {
        assertThrows(JacksonException.class,
                () -> configLoader.loadSimulationConfig("config/malformed.json"));
    }

    static Stream<Arguments> invalidBindings() {
        return Stream.of(
                Arguments.of("config/missing-ticks-per-second.json", MismatchedInputException.class,
                        List.of("ticksPerSecond"), null),
                Arguments.of("config/unknown-property.json", UnrecognizedPropertyException.class,
                        List.of("tickRate"), null),
                Arguments.of("config/null-minutes-per-tick.json", MismatchedInputException.class,
                        List.of("minutesPerTick"), null),
                Arguments.of("config/string-minutes-per-tick.json", InvalidFormatException.class,
                        List.of("minutesPerTick"), "ten"),
                Arguments.of("config/fractional-minutes-per-tick.json", InvalidFormatException.class,
                        List.of("minutesPerTick"), 10.5),
                Arguments.of("config/trailing-content.json", MismatchedInputException.class,
                        List.of(), null)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidBindings")
    void rejectsInvalidBindings(String resourcePath, Class<? extends JacksonException> expectedType,
                                List<String> expectedPath, Object expectedRejectedValue) {
        JacksonException e = assertThrowsExactly(expectedType,
                () -> configLoader.loadSimulationConfig(resourcePath));
        List<String> actualPath = e.getPath().stream().map(JacksonException.Reference::getPropertyName).toList();
        Object actualRejectedValue = e instanceof InvalidFormatException invalidFormat ? invalidFormat.getValue() : null;
        assertAll(
                () -> assertEquals(expectedPath, actualPath),
                () -> assertEquals(expectedRejectedValue, actualRejectedValue)
        );
    }
}
