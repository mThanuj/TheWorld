package com.theworld.simulation.pacing;

import static org.assertj.core.api.Assertions.assertThat;

final class FaultyMonotonicTimeSource implements MonotonicTimeSource {

    private final ManualMonotonicTimeSource readings;
    private Throwable nextReadFailure;

    FaultyMonotonicTimeSource(long initialNanos) {
        this.readings = new ManualMonotonicTimeSource(initialNanos);
    }

    void failNextReadWith(Throwable failure) {
        assertThat(failure).as("failure").isInstanceOfAny(RuntimeException.class, Error.class);
        assertThat(this.nextReadFailure).as("pending read failure").isNull();
        this.nextReadFailure = failure;
    }

    void advanceNanos(long nanos) {
        this.readings.advanceNanos(nanos);
    }

    @Override
    public long nanoTime() {
        Throwable failure = this.nextReadFailure;
        this.nextReadFailure = null;

        if (failure instanceof Error error) {
            throw error;
        }

        if (failure instanceof RuntimeException exception) {
            throw exception;
        }

        return this.readings.nanoTime();
    }

}
