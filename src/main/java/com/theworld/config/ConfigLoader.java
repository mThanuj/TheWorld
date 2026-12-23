package com.theworld.config;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;

public class ConfigLoader {

    private final ObjectMapper objectMapper;

    private static final String DEFAULT_SIMULATION_CONFIG = "config/simulation.json";

    public ConfigLoader() {
        this.objectMapper = JsonMapper.builder()
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
                .build();
    }

    public SimulationConfig loadSimulationConfig() throws IOException {
        return this.loadSimulationConfig(DEFAULT_SIMULATION_CONFIG);
    }

    public SimulationConfig loadSimulationConfig(String resourcePath) throws IOException {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("Configuration resource not found: " + resourcePath);
            }

            SimulationConfig config = this.objectMapper.readValue(is, SimulationConfig.class);
            if (config == null) {
                // A top-level JSON null deserializes to null without invoking the record constructor.
                throw new IllegalArgumentException("Configuration resource contains no configuration object: " + resourcePath);
            }

            return config;
        }
    }

}
