package com.theworld.config;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;

public class ConfigLoader {

    private final ObjectMapper objectMapper;

    private static final String DEFAULT_SIMULATION_CONFIG = "config/simulation.json";

    ConfigLoader() {
        this.objectMapper = JsonMapper.builder()
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                .build();
    }

    SimulationConfig loadSimulationConfig() throws IOException {
        return this.loadSimulationConfig(DEFAULT_SIMULATION_CONFIG);
    }

    SimulationConfig loadSimulationConfig(String resourcePath) throws IOException {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new IllegalArgumentException("File not found in resources!");
            }

            SimulationConfig simulationConfig = this.objectMapper.readValue(is, SimulationConfig.class);

            validateSimulationConfig(simulationConfig);

            return simulationConfig;
        }
    }

    private void validateSimulationConfig(SimulationConfig simulationConfig) {
        if (simulationConfig.minutesPerTick() < 0) {
            throw new IllegalArgumentException("Tick duration is negative");
        }

        if (simulationConfig.ticksPerSecond() == 0) {
            throw new IllegalArgumentException("Ticks per second is 0");
        }
    }

}
