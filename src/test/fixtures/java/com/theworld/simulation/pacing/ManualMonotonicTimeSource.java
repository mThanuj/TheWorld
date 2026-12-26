package com.theworld.simulation.pacing;

import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;

final class ManualMonotonicTimeSource implements MonotonicTimeSource {

    private final AtomicLong reading;

    ManualMonotonicTimeSource(long initialNanos) {
        this.reading = new AtomicLong(initialNanos);
    }

    @Override
    public long nanoTime() {
        return this.reading.get();
    }

    void advanceNanos(long nanos) {
        assertThat(nanos).as("nanoseconds to advance").isNotNegative();
        this.reading.addAndGet(nanos);
    }

}
