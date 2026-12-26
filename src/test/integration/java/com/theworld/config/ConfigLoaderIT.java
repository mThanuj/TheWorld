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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowable;

class ConfigLoaderIT {

    private final ConfigLoader configLoader = new ConfigLoader();

    @Test
    void loadsTheBundledDefaultConfiguration() throws IOException {
        assertThat(configLoader.loadSimulationConfig()).isEqualTo(new SimulationConfig(10, 1));
    }

    @Test
    void loadsTheGivenConfiguration() throws IOException {
        assertThat(configLoader.loadSimulationConfig("config/valid.json")).isEqualTo(new SimulationConfig(15, 2));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "config/negative-minutes-per-tick.json, minutesPerTick must be positive",
            "config/zero-ticks-per-second.json,     ticksPerSecond must be positive"
    })
    void rejectsOutOfRangeValuesWithTheValidationMessage(String resourcePath, String expectedMessage) {
        assertThatThrownBy(() -> configLoader.loadSimulationConfig(resourcePath))
                .isInstanceOf(ValueInstantiationException.class)
                .cause()
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    void rejectsAMissingResource() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> configLoader.loadSimulationConfig("config/does-not-exist.json"))
                .withMessage("Configuration resource not found: config/does-not-exist.json");
    }

    @Test
    void rejectsATopLevelNull() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> configLoader.loadSimulationConfig("config/null.json"))
                .withMessage("Configuration resource contains no configuration object: config/null.json");
    }

    @Test
    void rejectsMalformedJson() {
        assertThatThrownBy(() -> configLoader.loadSimulationConfig("config/malformed.json"))
                .isInstanceOf(JacksonException.class);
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

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidBindings")
    void rejectsInvalidBindingsNamingTheOffendingProperty(String resourcePath,
                                                          Class<? extends JacksonException> expectedType,
                                                          List<String> expectedPath,
                                                          Object expectedRejectedValue) {
        Throwable thrown = catchThrowable(() -> configLoader.loadSimulationConfig(resourcePath));

        assertThat(thrown).isExactlyInstanceOf(expectedType);
        JacksonException failure = expectedType.cast(thrown);
        assertThat(failure.getPath())
                .extracting(JacksonException.Reference::getPropertyName)
                .containsExactlyElementsOf(expectedPath);
        assertThat(failure instanceof InvalidFormatException invalidFormat ? invalidFormat.getValue() : null)
                .isEqualTo(expectedRejectedValue);
    }

}
