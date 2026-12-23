package com.theworld.simulation.time;

import com.theworld.config.ConfigLoader;
import com.theworld.config.SimulationConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SimulationClockTest {

    ConfigLoader configLoader;
    SimulationConfig simulationConfig;
    SimulationClock simulationClock;

    public SimulationClockTest() throws IOException {
        this.configLoader = new ConfigLoader();
        this.simulationConfig = this.configLoader.loadSimulationConfig();
    }

    @BeforeEach
    void setupEach() {
        this.simulationClock = new SimulationClock(this.simulationConfig);
    }

    @Test
    void startsAtTickWith0() {
        assertEquals(0L, this.simulationClock.completedTicks());
    }

    @Test
    void startWithZeroElapsedMinutes() {
        assertEquals(0L, this.simulationClock.elapsedMinutes());
    }

    @Test
    void retainsConfiguredMinutesPerTick() {
        assertEquals(this.simulationConfig.minutesPerTick(), this.simulationClock.minutesPerTick());
    }

    @Test
    void advancedOneTick() {
        long start = this.simulationClock.completedTicks();

        this.simulationClock.advance();

        long end = this.simulationClock.completedTicks();

        assertEquals(1L, end - start);
    }

    @ParameterizedTest
    @ValueSource(longs = {10L, 20L, 30L, 40L, 50L})
    void advancedMultipleTicks(long n) {
        long start = this.simulationClock.completedTicks();

        for (int i = 0; i < n; i++) {
            this.simulationClock.advance();
        }

        long end = this.simulationClock.completedTicks();

        assertEquals(n, end - start);
    }


    @ParameterizedTest
    @ValueSource(longs = {10L, 20L, 30L, 40L, 50L})
    void calculatesElapsedMinutes(long n) {
        for (int i = 0; i < n; i++) {
            this.simulationClock.advance();
        }

        long required = n * this.simulationClock.minutesPerTick();

        assertEquals(required, this.simulationClock.elapsedMinutes());
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 10, 15, 30, 60, 1440})
    void supportsDifferentTickDurations(int minutesPerTick) {
        SimulationClock clock = new SimulationClock(new SimulationConfig(minutesPerTick, 1));

        for (int i = 0; i < 144; i++) {
            clock.advance();
        }

        assertEquals(minutesPerTick, clock.minutesPerTick());
        assertEquals(144L, clock.completedTicks());
        assertEquals(144L * minutesPerTick, clock.elapsedMinutes());
    }

    @Test
    void rejectsNullConfiguration() {
        assertThrows(NullPointerException.class, () -> new SimulationClock(null));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 10, 100})
    void isIndependentOfExecutionSpeed(int ticksPerSecond) {
        SimulationClock baseline = new SimulationClock(new SimulationConfig(10, 1));
        SimulationClock clock = new SimulationClock(new SimulationConfig(10, ticksPerSecond));

        for (int i = 0; i < 144; i++) {
            baseline.advance();
            clock.advance();
        }

        assertEquals(baseline.elapsedMinutes(), clock.elapsedMinutes());
        assertEquals(1440L, clock.elapsedMinutes());
    }

}
