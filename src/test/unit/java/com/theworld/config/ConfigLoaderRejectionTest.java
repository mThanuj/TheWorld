package com.theworld.config;

import com.theworld.validation.RejectionKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.theworld.validation.RejectionKind.ARGUMENT;
import static org.assertj.core.api.Assertions.assertThat;

class ConfigLoaderRejectionTest {

    static Stream<Arguments> reasons() {
        return Stream.of(
                Arguments.of(ConfigLoaderRejection.RESOURCE_NOT_FOUND, ARGUMENT, "Configuration resource not found"),
                Arguments.of(ConfigLoaderRejection.NO_CONFIGURATION_OBJECT, ARGUMENT, "Configuration resource contains no configuration object")
        );
    }

    @Test
    void declaresExactlyTheCataloguedReasons() {
        assertThat(ConfigLoaderRejection.values()).containsExactlyInAnyOrderElementsOf(
                reasons().map(row -> (ConfigLoaderRejection) row.get()[0]).toList());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("reasons")
    void hasItsKindAndMessage(ConfigLoaderRejection reason, RejectionKind kind, String message) {
        assertThat(reason.kind()).isEqualTo(kind);
        assertThat(reason.message()).isEqualTo(message);
    }

}
