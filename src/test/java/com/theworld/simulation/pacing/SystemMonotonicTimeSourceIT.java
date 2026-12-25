package com.theworld.simulation.pacing;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SystemMonotonicTimeSourceIT {

    @Test
    void readsTheSameMonotonicClockAsSystemNanoTime() {
        MonotonicTimeSource source = new SystemMonotonicTimeSource();

        long before = System.nanoTime();
        long reading = source.nanoTime();
        long after = System.nanoTime();

        assertThat(reading - before).isNotNegative();
        assertThat(after - reading).isNotNegative();
    }

}
