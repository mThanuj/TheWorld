package com.theworld;

import com.theworld.config.ConfigLoader;
import com.theworld.config.SimulationConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JacksonException;

import java.io.IOException;

public class Main {
    private static final Logger LOG = LoggerFactory.getLogger(Main.class);

    static void main() throws IOException {
        ConfigLoader configLoader = new ConfigLoader();
        SimulationConfig simulationConfig;

        try {
            simulationConfig = configLoader.loadSimulationConfig();
        } catch (JacksonException illegalArgumentException) {
            LOG.error("Simulation config error: {}", illegalArgumentException.getMessage());
            System.exit(1);
        }

        LOG.info("Simulation config loaded.");
        LOG.info("Application started successfully");
    }
}
